import test from 'node:test';
import assert from 'node:assert/strict';
import {
  createInitialStudioState,
  createCampaignInState,
  boostCampaignInState,
  toggleCampaignPauseInState,
  completeMissionInState,
  orderPaidPackageInState,
  addChannelInState,
  boostChannelInState,
  redeemReferralInState,
  completeHumanVerificationInState,
  submitSupportTicketInState,
  computeStudioTotals,
  computeEngagementGrowthSeries
} from './store.mjs';

test('campaign creation validates inputs and prepends to campaign list', () => {
  const initial = createInitialStudioState();
  const invalid = createCampaignInState(initial, { title: 'a', targetUrl: 'x' });
  assert.equal(invalid.ok, false);

  const created = createCampaignInState(initial, {
    platform: 'YOUTUBE',
    goalType: 'VIEWS',
    title: 'حملة مشاهدات يوتيوب جديدة',
    targetUrl: 'https://youtube.com/watch?v=abc123',
    targetCount: 2000
  });
  assert.equal(created.ok, true);
  assert.equal(created.state.campaigns.length, initial.campaigns.length + 1);
  assert.equal(created.state.campaigns[0].title, 'حملة مشاهدات يوتيوب جديدة');

  const boosted = boostCampaignInState(created.state, created.campaign.id, 5);
  assert.equal(boosted.ok, true);
  assert.equal(boosted.state.campaigns[0].currentCount, 5);

  const paused = toggleCampaignPauseInState(boosted.state, created.campaign.id);
  assert.equal(paused.ok, true);
  assert.equal(paused.state.campaigns[0].status, 'PAUSED');
});

test('completing a mission awards points once and prevents duplicate farming', () => {
  const initial = createInitialStudioState();
  const res1 = completeMissionInState(initial, 'm_yt_like_3');
  assert.equal(res1.ok, true);
  assert.equal(res1.newBalance, initial.wallet.pointsBalance + 135);
  assert.equal(res1.state.wallet.likesGivenCount, initial.wallet.likesGivenCount + 1);

  const res2 = completeMissionInState(res1.state, 'm_yt_like_3');
  assert.equal(res2.ok, false);
});

test('ordering a VIP boost package deducts points and creates a protected campaign', () => {
  const initial = createInitialStudioState();
  const res = orderPaidPackageInState(initial, 'pkg_yt_subs', 'https://youtube.com/@mychannel');
  assert.equal(res.ok, true);
  assert.equal(res.remainingBalance, initial.wallet.pointsBalance - 450);
  assert.equal(res.state.campaigns.length, initial.campaigns.length + 1);
});

test('channels, referrals, human verification, and support tickets update state cleanly', () => {
  const initial = createInitialStudioState();

  const chRes = addChannelInState(initial, {
    platform: 'TIKTOK',
    channelName: 'قناة إبداع',
    handleOrUrl: '@ibdaa',
    followersCount: 500,
    totalViewsCount: 12000,
    targetFollowers: 5000
  });
  assert.equal(chRes.ok, true);
  const boostedCh = boostChannelInState(chRes.state, chRes.channel.id);
  assert.equal(boostedCh.state.channels[0].followersCount, 595);

  const selfRef = redeemReferralInState(boostedCh.state, 'NOMO777PRO');
  assert.equal(selfRef.ok, false);

  const friendRef = redeemReferralInState(boostedCh.state, 'FRIEND2026');
  assert.equal(friendRef.ok, true);
  assert.equal(friendRef.newBalance, boostedCh.state.wallet.pointsBalance + 300);

  const verified = completeHumanVerificationInState(friendRef.state);
  assert.equal(verified.newBalance, friendRef.newBalance + 120);

  const ticket = submitSupportTicketInState(verified.state, {
    category: 'حماية حسابات المشتركين',
    subject: 'استفسار حول التوصيل التدريجي',
    message: 'أرغب بالتأكد من تفعيل درع الحماية على قناتي.'
  });
  assert.equal(ticket.ok, true);
  assert.equal(ticket.state.supportTickets.length, 1);

  const totals = computeStudioTotals(ticket.state);
  assert.ok(totals.totalViews > 0);
  assert.ok(totals.totalFollowers > 0);
});

test('computeEngagementGrowthSeries produces growing series across timeframes and reflects live boosts', () => {
  const initial = createInitialStudioState();

  const series7d = computeEngagementGrowthSeries(initial, '7D', null);
  assert.equal(series7d.timeframe, '7D');
  assert.equal(series7d.points.length, 7);
  assert.ok(series7d.summary.totalViews > 0);
  assert.ok(series7d.summary.totalEngagement > 0);
  assert.ok(series7d.summary.totalFollowers > 0);
  assert.ok(series7d.summary.viewsDeltaPct > 0);
  assert.ok(series7d.points[6].views > series7d.points[0].views);

  const series30d = computeEngagementGrowthSeries(initial, '30D', null);
  assert.equal(series30d.timeframe, '30D');
  assert.equal(series30d.points.length, 6);
  assert.ok(series30d.summary.totalViews > series7d.summary.totalViews);

  const series90d = computeEngagementGrowthSeries(initial, '90D', null);
  assert.equal(series90d.timeframe, '90D');
  assert.equal(series90d.points.length, 6);
  assert.ok(series90d.summary.totalViews > series30d.summary.totalViews);

  const ytOnly = computeEngagementGrowthSeries(initial, '7D', 'YOUTUBE');
  assert.ok(ytOnly.summary.totalViews <= series7d.summary.totalViews);

  // Boosting a channel or completing a mission increases latest engagement
  const boosted = boostChannelInState(initial, initial.channels[0].id);
  const afterBoost = computeEngagementGrowthSeries(boosted.state, '7D', null);
  assert.ok(afterBoost.summary.totalViews > series7d.summary.totalViews);
  assert.ok(afterBoost.summary.totalFollowers > series7d.summary.totalFollowers);
});

