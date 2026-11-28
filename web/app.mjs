import {
  PLATFORMS,
  GOAL_TYPES,
  COMMUNITY_MISSIONS,
  PAID_BOOST_PACKAGES,
  VIRAL_PRESETS,
  createInitialStudioState,
  createCampaignInState,
  boostCampaignInState,
  toggleCampaignPauseInState,
  deleteCampaignInState,
  completeMissionInState,
  orderPaidPackageInState,
  addChannelInState,
  boostChannelInState,
  deleteChannelInState,
  redeemReferralInState,
  completeHumanVerificationInState,
  submitSupportTicketInState,
  deleteSupportTicketInState,
  computeStudioTotals,
  computeEngagementGrowthSeries
} from './store.mjs';

const STORAGE_KEY = 'nomo_plus_studio_state_v1';

function loadState() {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (raw) {
      const parsed = JSON.parse(raw);
      return { ...createInitialStudioState(), ...parsed };
    }
  } catch {
    // ignore storage errors
  }
  return createInitialStudioState();
}

let state = loadState();
let activeTab = 'DASHBOARD';
let selectedPlatformFilter = null;
let chartTimeframe = '7D';
let selectedAuthPlatform = 'YOUTUBE';
let selectedTaskFilter = null;
let showSecurityAccordion = false;
let banner = null;
let watchTimer = null;
let activeWatchMissionId = null;
let watchSecondsLeft = 0;
let apkInfo = { apkReady: true, apkSizeBytes: 0 };

// Support ?autostart=1 to jump directly to main dashboard
const params = new URLSearchParams(window.location.search);
if (params.get('autostart') === '1' && !state.user) {
  state.user = {
    name: 'صانع محتوى نمو بلس',
    email: 'creator@nomoplus.app',
    provider: 'direct'
  };
}

function saveState() {
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
  } catch {
    // ignore quota errors
  }
}

function showBanner(message, isError = false) {
  banner = { message, isError };
  render();
}

function escapeHtml(str) {
  return String(str ?? '')
    .replaceAll('&', '&amp;')
    .replaceAll('<', '&lt;')
    .replaceAll('>', '&gt;')
    .replaceAll('"', '&quot;')
    .replaceAll("'", '&#39;');
}

function formatNum(n) {
  return Number(n || 0).toLocaleString('en-US');
}

function applyTheme() {
  document.documentElement.setAttribute('data-theme', state.isDarkTheme ? 'dark' : 'light');
}

function toggleTheme() {
  state = { ...state, isDarkTheme: !state.isDarkTheme };
  saveState();
  applyTheme();
  render();
}

function signInUser(name, email, provider) {
  state = {
    ...state,
    user: { name, email, provider }
  };
  saveState();
  banner = null;
  render();
}

function signOutUser() {
  if (watchTimer) {
    clearInterval(watchTimer);
    watchTimer = null;
    activeWatchMissionId = null;
  }
  state = { ...state, user: null };
  saveState();
  banner = null;
  render();
}

function startMission(missionId) {
  const mission = COMMUNITY_MISSIONS.find((m) => m.id === missionId);
  if (!mission) return;
  if (state.completedMissionIds.includes(missionId)) {
    showBanner('لقد أكملت هذه المهمة مسبقاً.', true);
    return;
  }

  if (mission.taskType === 'WATCH_VIDEO' && mission.watchSeconds > 0) {
    if (watchTimer) clearInterval(watchTimer);
    activeWatchMissionId = missionId;
    watchSecondsLeft = mission.watchSeconds;
    render();
    watchTimer = setInterval(() => {
      watchSecondsLeft -= 1;
      if (watchSecondsLeft <= 0) {
        clearInterval(watchTimer);
        watchTimer = null;
        activeWatchMissionId = null;
        const res = completeMissionInState(state, missionId);
        if (res.ok) {
          state = res.state;
          saveState();
          showBanner(`تم الدفع مقابل المشاهدة! كسبت +${res.rewardPoints} نقطة (رصيدك: ${formatNum(res.newBalance)} نقطة)`);
        } else {
          showBanner(res.error, true);
        }
      } else {
        render();
      }
    }, 1000);
    return;
  }

  const res = completeMissionInState(state, missionId);
  if (res.ok) {
    state = res.state;
    saveState();
    showBanner(`تم تنفيذ المهمة! كسبت +${res.rewardPoints} نقطة (رصيدك: ${formatNum(res.newBalance)} نقطة)`);
  } else {
    showBanner(res.error, true);
  }
}

function renderAuthScreen() {
  const platform = PLATFORMS[selectedAuthPlatform];
  const platformChips = Object.values(PLATFORMS)
    .map((p) => {
      const isSelected = p.id === selectedAuthPlatform;
      return `
        <button
          type="button"
          class="platform-chip ${isSelected ? 'active' : ''}"
          data-auth-platform="${p.id}"
          style="border-color: ${isSelected ? p.brandColor : ''}; background: ${isSelected ? p.brandColor + '26' : ''}"
        >
          <span class="dot" style="background: ${p.brandColor}"></span>
          <span>${escapeHtml(p.arabicName)}</span>
        </button>
      `;
    })
    .join('');

  return `
    <main class="auth-container" data-testid="auth-screen">
      <div class="top-bar">
        <span class="badge">🛡️ بوابة الدخول الرسمية الموثقة</span>
        <button
          type="button"
          class="icon-btn"
          id="btn-toggle-theme"
          aria-label="تبديل المظهر الفاتح والداكن"
          title="تبديل المظهر"
        >
          ${state.isDarkTheme ? '☀️' : '🌙'}
        </button>
      </div>

      <section class="hero-card" aria-label="شعار استوديو نمو بلس">
        <img
          class="hero-bg"
          src="/assets/drawable/img_brand_shield_logo_1795893558380.jpg"
          alt="شعار استوديو نمو بلس لتزويد المشاهدات والمتابعين"
        />
        <div class="hero-overlay">
          <span class="live-pill">✓ حماية OAuth 2.0 نشطة</span>
          <div class="hero-brand-row">
            <img
              class="hero-logo"
              src="/assets/drawable/img_pro_shield_icon_1795893558743.jpg"
              alt="أيقونة درع نمو بلس"
            />
            <div>
              <h2 class="hero-brand-title">نمو بلس • درع النمو وحماية المشتركين</h2>
              <p class="hero-brand-sub">الدفع مقابل الاشتراك واللايك والمشاهدة مع حماية من البوتات</p>
            </div>
          </div>
        </div>
      </section>

      <div class="auth-heading">
        <h1>استوديو نمو بلس لصناع المحتوى</h1>
        <p>ضاعف مشاهداتك ومتابعيك على يوتيوب وتيك توك وإنستغرام وجميع منصات التواصل عبر حملات الترويج المتبادل وتحسين الخوارزميات</p>
      </div>

      <section class="metrics-grid" aria-label="مؤشرات الأمان والثقة">
        <div class="metric-box">
          <div class="metric-val" style="color: var(--primary)">100%</div>
          <div class="metric-lbl">بدون كلمة مرور القناة</div>
        </div>
        <div class="metric-box">
          <div class="metric-val" style="color: var(--secondary)">6 منصات</div>
          <div class="metric-lbl">دعم متكامل للنمو</div>
        </div>
        <div class="metric-box">
          <div class="metric-val" style="color: var(--tertiary)">فوري</div>
          <div class="metric-lbl">تزويد وتوثيق سحابي</div>
        </div>
      </section>

      <section class="card login-card" data-testid="auth-login-card">
        <div style="text-align: center">
          <h2 style="margin: 0 0 4px; font-size: 1.08rem; font-weight: 800">تسجيل الدخول السريع عبر حساب Google</h2>
          <p class="muted" style="margin: 0; font-size: 0.85rem">يتم ربط محفظة نقاطك وحملاتك تلقائياً بحساب Google الخاص بك عبر Firebase Auth</p>
        </div>

        <button type="button" class="btn btn-primary" id="btn-google-signin">
          <span class="google-g">G</span>
          <span>تسجيل الدخول عبر Google</span>
        </button>

        <button type="button" class="btn btn-secondary" id="btn-direct-launch">
          <span>✨ الدخول المباشر لاستوديو نمو بلس (تشغيل فوري)</span>
        </button>

        <button
          type="button"
          class="btn btn-ghost btn-sm"
          id="btn-toggle-security"
          aria-expanded="${showSecurityAccordion}"
        >
          <span>🔒 كيف يحمي نمو بلس حسابك وقناتك؟ ${showSecurityAccordion ? '▲' : '▼'}</span>
        </button>

        ${
          showSecurityAccordion
            ? `
          <div style="background: var(--surface-high); border-radius: 14px; padding: 12px 14px; font-size: 0.83rem; color: var(--text-muted); line-height: 1.7">
            <div>• مصادقة رسمية عبر Google Credential Manager و Firebase Auth بدون مشاركة كلمة المرور.</div>
            <div>• إضافة القنوات تتم عبر الرابط العام (@handle) فقط دون أي صلاحيات تحكم بقناتك.</div>
            <div>• مزامنة وحفظ فوري لرصيد نقاطك وحملاتك وتذاكر الدعم الفني.</div>
          </div>
        `
            : ''
        }
      </section>

      <section style="display: flex; flex-direction: column; gap: 10px">
        <div style="text-align: center; font-size: 0.86rem; font-weight: 700" class="muted">
          اختر منصتك المفضلة لاستعراض مزايا الترويج:
        </div>
        <div class="platform-row">${platformChips}</div>
        <div
          class="card"
          style="padding: 12px 14px; border-color: ${platform.brandColor}66; background: ${platform.brandColor}1a; font-size: 0.86rem"
        >
          🛡️ حملات <strong>${escapeHtml(platform.arabicName)} (${escapeHtml(platform.badgeLabel)})</strong>: تزويد مشاهدات، لايكات، ومتابعين حقيقيين مع فلترة ذكية ضد البوتات.
        </div>
      </section>

      <dialog id="google-auth-dialog">
        <div class="modal-header">
          <h3>اختر حساب Google للمتابعة</h3>
          <button type="button" class="icon-btn" id="close-google-dialog" aria-label="إغلاق">✕</button>
        </div>
        <form id="google-auth-form">
          <div class="form-group">
            <label for="google-name-input">اسم صانع المحتوى</label>
            <input id="google-name-input" class="form-control" required value="صانع محتوى نمو بلس" />
          </div>
          <div class="form-group">
            <label for="google-email-input">البريد الإلكتروني لحساب Google</label>
            <input id="google-email-input" type="email" class="form-control" required value="creator@gmail.com" />
          </div>
          <button type="submit" class="btn btn-primary" style="width: 100%">متابعة وتسجيل الدخول</button>
        </form>
      </dialog>
    </main>
  `;
}

function renderDashboardTab() {
  const totals = computeStudioTotals(state);
  const filteredCampaigns = selectedPlatformFilter
    ? state.campaigns.filter((c) => c.platform === selectedPlatformFilter)
    : state.campaigns;

  const filterChips = [
    `<button type="button" class="platform-chip ${!selectedPlatformFilter ? 'active' : ''}" data-filter-platform="" style="${!selectedPlatformFilter ? 'border-color: var(--primary); background: var(--primary-soft)' : ''}">الكل (${state.campaigns.length})</button>`,
    ...Object.values(PLATFORMS).map((p) => {
      const active = selectedPlatformFilter === p.id;
      return `
        <button
          type="button"
          class="platform-chip ${active ? 'active' : ''}"
          data-filter-platform="${p.id}"
          style="${active ? `border-color: ${p.brandColor}; background: ${p.brandColor}26` : ''}"
        >
          <span class="dot" style="background: ${p.brandColor}"></span>
          <span>${escapeHtml(p.arabicName)}</span>
        </button>
      `;
    })
  ].join('');

  const campaignCards =
    filteredCampaigns.length === 0
      ? `<div class="card" style="text-align:center; padding: 28px"><p class="muted">لا توجد حملات لهذه المنصة حالياً. اضغط "حملة تزويد جديدة" للبدء!</p></div>`
      : filteredCampaigns
          .map((c) => {
            const p = PLATFORMS[c.platform] || PLATFORMS.YOUTUBE;
            const g = GOAL_TYPES[c.goalType] || GOAL_TYPES.VIEWS;
            const pct = Math.min(100, Math.round((c.currentCount / Math.max(1, c.targetCount)) * 100));
            const statusLabel =
              c.status === 'COMPLETED'
                ? 'مكتملة بنجاح'
                : c.status === 'PAUSED'
                  ? 'متوقفة مؤقتاً'
                  : 'نشطة ومحمية';
            return `
              <article class="card" data-testid="campaign-card">
                <div style="display:flex; justify-content:space-between; align-items:center; gap:8px; margin-bottom:10px">
                  <span class="badge" style="background:${p.brandColor}22; color:${p.brandColor}; border-color:${p.brandColor}55">${escapeHtml(p.arabicName)} • ${escapeHtml(g.arabicTitle)}</span>
                  <span style="font-size:0.78rem; font-weight:700; color:${c.status === 'ACTIVE' ? 'var(--success)' : 'var(--tertiary)'}">${statusLabel}</span>
                </div>
                <h3 style="margin:0 0 6px; font-size:1rem; font-weight:800">${escapeHtml(c.title)}</h3>
                <div class="muted" style="font-size:0.8rem; word-break:break-all; margin-bottom:10px">${escapeHtml(c.targetUrl)}</div>

                <div style="display:flex; justify-content:space-between; font-size:0.84rem; font-weight:700; margin-bottom:6px">
                  <span>${formatNum(c.currentCount)} / ${formatNum(c.targetCount)} ${escapeHtml(g.unitLabel)}</span>
                  <span style="color:${p.brandColor}">${pct}%</span>
                </div>
                <div class="progress-track">
                  <div class="progress-fill" style="width:${pct}%; background:${p.brandColor}"></div>
                </div>
                <div class="muted" style="font-size:0.78rem; margin-top:8px">${escapeHtml(c.hashtags || '')}</div>

                <div class="card-actions">
                  ${
                    c.status !== 'COMPLETED'
                      ? `
                    <button type="button" class="btn btn-primary btn-sm" data-boost-campaign="${escapeHtml(c.id)}">🚀 +1 تزويد فوري</button>
                    <button type="button" class="btn btn-secondary btn-sm" data-toggle-campaign="${escapeHtml(c.id)}">${c.status === 'PAUSED' ? '▶ استئناف' : '⏸ إيقاف مؤقت'}</button>
                  `
                      : ''
                  }
                  <button type="button" class="btn btn-danger btn-sm" data-delete-campaign="${escapeHtml(c.id)}" aria-label="حذف حملة ${escapeHtml(c.title)}">🗑 حذف</button>
                </div>
              </article>
            `;
          })
          .join('');

  return `
    <section class="kpi-grid" aria-label="إحصائيات النمو">
      <div class="card" style="padding:14px">
        <div class="muted" style="font-size:0.8rem">رصيد النقاط السحابي</div>
        <div style="font-size:1.45rem; font-weight:800; color:var(--tertiary)" data-testid="kpi-points">${formatNum(state.wallet.pointsBalance)}</div>
      </div>
      <div class="card" style="padding:14px">
        <div class="muted" style="font-size:0.8rem">إجمالي المشاهدات المحققة</div>
        <div style="font-size:1.45rem; font-weight:800; color:var(--secondary)">${formatNum(totals.totalViews)}</div>
      </div>
      <div class="card" style="padding:14px">
        <div class="muted" style="font-size:0.8rem">إجمالي المتابعين</div>
        <div style="font-size:1.45rem; font-weight:800; color:var(--primary)">${formatNum(totals.totalFollowers)}</div>
      </div>
      <div class="card" style="padding:14px">
        <div class="muted" style="font-size:0.8rem">الحملات النشطة</div>
        <div style="font-size:1.45rem; font-weight:800; color:var(--success)">${totals.activeCampaignsCount}</div>
      </div>
    </section>

    <section class="card" data-testid="performance-overview-card">
      <div id="performance-chart-root"></div>
    </section>

    <div class="section-head">
      <h2>حملات الترويج والتزويد</h2>
      <button type="button" class="btn btn-primary" id="btn-open-campaign-modal">+ حملة تزويد جديدة</button>
    </div>

    <div class="platform-row" style="justify-content:flex-start">${filterChips}</div>

    <div class="cards-grid" data-testid="campaigns-list">${campaignCards}</div>
  `;
}

function renderExchangeTab() {
  const missions = selectedTaskFilter
    ? COMMUNITY_MISSIONS.filter((m) => m.taskType === selectedTaskFilter)
    : COMMUNITY_MISSIONS;

  const taskFilterButtons = [
    { id: '', label: 'الكل' },
    { id: 'WATCH_VIDEO', label: 'الدفع مقابل المشاهدة' },
    { id: 'FOLLOW_CHANNEL', label: 'الدفع مقابل الاشتراك' },
    { id: 'LIKE_CONTENT', label: 'الدفع مقابل اللايك' }
  ]
    .map((f) => {
      const active = (selectedTaskFilter || '') === f.id;
      return `<button type="button" class="platform-chip ${active ? 'active' : ''}" data-task-filter="${f.id}" style="${active ? 'border-color: var(--primary); background: var(--primary-soft)' : ''}">${f.label}</button>`;
    })
    .join('');

  const missionCards = missions
    .map((m) => {
      const p = PLATFORMS[m.platform] || PLATFORMS.YOUTUBE;
      const done = state.completedMissionIds.includes(m.id);
      const watching = activeWatchMissionId === m.id;
      return `
        <article class="card">
          <div style="display:flex; justify-content:space-between; align-items:center; gap:8px; margin-bottom:8px">
            <span class="badge" style="background:${p.brandColor}22; color:${p.brandColor}; border-color:${p.brandColor}55">${escapeHtml(p.arabicName)}</span>
            <span style="font-weight:800; color:var(--tertiary)">+${m.rewardPoints} نقطة</span>
          </div>
          <h3 style="margin:0 0 6px; font-size:0.98rem">${escapeHtml(m.creatorName)}</h3>
          <p class="muted" style="margin:0 0 12px; font-size:0.84rem; line-height:1.5">${escapeHtml(m.contentTitle)}</p>
          <button
            type="button"
            class="btn ${done ? 'btn-secondary' : 'btn-primary'}"
            style="width:100%"
            data-run-mission="${m.id}"
            ${done || watching ? 'disabled' : ''}
          >
            ${
              done
                ? '✓ تم استلام المكافأة'
                : watching
                  ? `⏳ جاري المشاهدة (${watchSecondsLeft} ثوانٍ)...`
                  : escapeHtml(m.actionLabel)
            }
          </button>
        </article>
      `;
    })
    .join('');

  const packageCards = PAID_BOOST_PACKAGES.map((pkg) => {
    const p = PLATFORMS[pkg.platform] || PLATFORMS.YOUTUBE;
    return `
      <article class="card">
        <div style="display:flex; justify-content:space-between; align-items:center; gap:8px; margin-bottom:8px">
          <span class="badge" style="background:${p.brandColor}22; color:${p.brandColor}; border-color:${p.brandColor}55">${escapeHtml(p.arabicName)} VIP</span>
          <span style="font-weight:800; color:var(--primary)">${pkg.pointsCost} نقطة</span>
        </div>
        <h3 style="margin:0 0 6px; font-size:0.98rem">${escapeHtml(pkg.title)}</h3>
        <p class="muted" style="margin:0 0 8px; font-size:0.84rem">${escapeHtml(pkg.subtitle)}</p>
        <div style="font-size:0.78rem; color:var(--success); font-weight:700; margin-bottom:12px">🛡️ ${escapeHtml(pkg.guarantee)}</div>
        <button type="button" class="btn btn-primary" style="width:100%" data-order-package="${pkg.id}">
          تفعيل الباقة مقابل ${pkg.pointsCost} نقطة
        </button>
      </article>
    `;
  }).join('');

  return `
    <div class="section-head">
      <h2>مهام الدفع والكسب الفوري</h2>
      <div class="platform-row">${taskFilterButtons}</div>
    </div>

    <div class="cards-grid">${missionCards}</div>

    <div class="section-head" style="margin-top:10px">
      <h2>باقات التزويد الفوري VIP (استبدال النقاط)</h2>
    </div>

    <div class="cards-grid">${packageCards}</div>

    <section class="card" style="margin-top:8px">
      <h3 style="margin:0 0 8px">🎁 نظام دعوة الأصدقاء (+300 نقطة مجانية)</h3>
      <p class="muted" style="margin:0 0 12px; font-size:0.88rem">
        كود الدعوة الخاص بك: <strong style="color:var(--secondary)">${escapeHtml(state.wallet.referralCode)}</strong>
        — شاركه مع أصدقائك أو أدخل كود صديقك أدناه للحصول على 300 نقطة فورية.
      </p>
      <form id="referral-form" style="display:flex; gap:10px; flex-wrap:wrap">
        <label for="referral-code-input" style="position:absolute; width:1px; height:1px; overflow:hidden">كود الدعوة</label>
        <input
          id="referral-code-input"
          class="form-control"
          style="flex:1; min-width:220px"
          placeholder="أدخل كود دعوة صديق (مثال: FRIEND2026)"
          ${state.wallet.referredByCode ? 'disabled' : ''}
        />
        <button type="submit" class="btn btn-primary" ${state.wallet.referredByCode ? 'disabled' : ''}>
          ${state.wallet.referredByCode ? `تم التفعيل (${escapeHtml(state.wallet.referredByCode)})` : 'تفعيل الكود (+300 نقطة)'}
        </button>
      </form>
    </section>
  `;
}

function renderChannelsTab() {
  const channelCards =
    state.channels.length === 0
      ? `<div class="card" style="text-align:center; padding:28px"><p class="muted">لم تقم بإضافة أي قناة أو حساب بعد.</p></div>`
      : state.channels
          .map((ch) => {
            const p = PLATFORMS[ch.platform] || PLATFORMS.YOUTUBE;
            const pct = Math.min(100, Math.round((ch.followersCount / Math.max(1, ch.targetFollowers)) * 100));
            return `
              <article class="card" data-testid="channel-card">
                <div style="display:flex; justify-content:space-between; align-items:center; gap:8px; margin-bottom:8px">
                  <span class="badge" style="background:${p.brandColor}22; color:${p.brandColor}; border-color:${p.brandColor}55">${escapeHtml(p.arabicName)}</span>
                  <span style="font-size:0.8rem; font-weight:700; color:var(--success)">جودة التحسين ${ch.optimizationScore}%</span>
                </div>
                <h3 style="margin:0 0 4px; font-size:1rem">${escapeHtml(ch.channelName)}</h3>
                <div class="muted" style="font-size:0.8rem; margin-bottom:10px">${escapeHtml(ch.handleOrUrl)}</div>
                <div style="display:flex; justify-content:space-between; font-size:0.84rem; font-weight:700; margin-bottom:6px">
                  <span>المتابعون: ${formatNum(ch.followersCount)} / ${formatNum(ch.targetFollowers)}</span>
                  <span>المشاهدات: ${formatNum(ch.totalViewsCount)}</span>
                </div>
                <div class="progress-track">
                  <div class="progress-fill" style="width:${pct}%; background:${p.brandColor}"></div>
                </div>
                <div class="card-actions">
                  <button type="button" class="btn btn-primary btn-sm" data-boost-channel="${escapeHtml(ch.id)}">⚡ تزويد فوري (+95 متابع)</button>
                  <button type="button" class="btn btn-danger btn-sm" data-delete-channel="${escapeHtml(ch.id)}" aria-label="حذف قناة ${escapeHtml(ch.channelName)}">🗑 حذف</button>
                </div>
              </article>
            `;
          })
          .join('');

  return `
    <div class="section-head">
      <h2>قنواتي وحساباتي المرتبطة</h2>
      <button type="button" class="btn btn-primary" id="btn-open-channel-modal">+ إضافة قناة أو حساب</button>
    </div>
    <div class="cards-grid" data-testid="channels-list">${channelCards}</div>
  `;
}

function renderOptimizerTab() {
  const presetCards = VIRAL_PRESETS.map((preset) => {
    const p = PLATFORMS[preset.platform] || PLATFORMS.YOUTUBE;
    const tags = preset.viralHashtags
      .map((t) => `<span class="tag">${escapeHtml(t)}</span>`)
      .join('');
    const tips = preset.tips.map((tip) => `<li>${escapeHtml(tip)}</li>`).join('');
    return `
      <article class="card">
        <div style="display:flex; justify-content:space-between; align-items:center; gap:8px; margin-bottom:8px">
          <span class="badge" style="background:${p.brandColor}22; color:${p.brandColor}; border-color:${p.brandColor}55">${escapeHtml(p.arabicName)}</span>
          <span style="font-size:0.8rem; font-weight:700; color:var(--success)">${escapeHtml(preset.expectedLift)}</span>
        </div>
        <h3 style="margin:0 0 6px; font-size:1rem">${escapeHtml(preset.nicheTitle)}</h3>
        <div class="muted" style="font-size:0.82rem; margin-bottom:6px">⏰ أفضل وقت للنشر: <strong>${escapeHtml(preset.bestPostingTime)}</strong></div>
        <div style="background:var(--surface-high); padding:10px 12px; border-radius:12px; font-size:0.84rem; margin-bottom:8px">
          <strong>عنوان مقترح:</strong> ${escapeHtml(preset.titleHookTemplate)}
        </div>
        <ul class="muted" style="margin:0 0 10px; padding-right:18px; font-size:0.82rem; line-height:1.6">${tips}</ul>
        <div class="tag-list">${tags}</div>
        <div class="card-actions">
          <button type="button" class="btn btn-secondary btn-sm" data-copy-hashtags="${escapeHtml(preset.viralHashtags.join(' '))}">📋 نسخ الهاشتاجات</button>
        </div>
      </article>
    `;
  }).join('');

  return `
    <div class="section-head">
      <h2>محسّن النمو وخوارزميات الترند</h2>
    </div>
    <div class="cards-grid">${presetCards}</div>
  `;
}

function renderSecurityTab() {
  const w = state.wallet;
  const apkSizeMb = apkInfo.apkSizeBytes ? (apkInfo.apkSizeBytes / (1024 * 1024)).toFixed(1) : '26.7';

  const ticketItems =
    state.supportTickets.length === 0
      ? `<p class="muted" style="margin:8px 0 0; font-size:0.86rem">لا توجد تذاكر دعم مفتوحة حالياً.</p>`
      : state.supportTickets
          .map(
            (t) => `
          <div style="background:var(--surface-high); border:1px solid var(--border); border-radius:14px; padding:12px 14px; margin-top:10px; display:flex; justify-content:space-between; align-items:flex-start; gap:10px">
            <div>
              <div style="font-weight:800; font-size:0.94rem">${escapeHtml(t.subject)} <span class="badge" style="margin-right:6px">${escapeHtml(t.category)}</span></div>
              <p class="muted" style="margin:4px 0; font-size:0.84rem">${escapeHtml(t.message)}</p>
              <div class="muted" style="font-size:0.76rem">الحالة: مفتوحة • ${escapeHtml(t.createdAt)}</div>
            </div>
            <button type="button" class="btn btn-danger btn-sm" data-delete-ticket="${escapeHtml(t.id)}" aria-label="حذف تذكرة ${escapeHtml(t.subject)}">حذف</button>
          </div>
        `
          )
          .join('');

  return `
    <div class="cards-grid">
      <section class="card">
        <h2 style="margin:0 0 12px; font-size:1.1rem">🛡️ درع الحماية من البوتات وحماية الحسابات</h2>
        <div style="display:flex; flex-direction:column; gap:10px">
          <label class="toggle-row">
            <div>
              <div style="font-weight:700">درع الحماية من البوتات (Anti-Bot Shield)</div>
              <div class="muted" style="font-size:0.78rem">فلترة تلقائية للحسابات الوهمية والنقرات الآلية</div>
            </div>
            <input type="checkbox" data-shield-toggle="antiBotShieldActive" ${w.antiBotShieldActive ? 'checked' : ''} />
          </label>
          <label class="toggle-row">
            <div>
              <div style="font-weight:700">التوصيل التدريجي الآمن (Gradual Delivery)</div>
              <div class="muted" style="font-size:0.78rem">توزيع طبيعي للمشاهدات والاشتراكات لحماية القناة</div>
            </div>
            <input type="checkbox" data-shield-toggle="gradualDeliveryActive" ${w.gradualDeliveryActive ? 'checked' : ''} />
          </label>
          <label class="toggle-row">
            <div>
              <div style="font-weight:700">قفل أمان الحساب بدون كلمة مرور</div>
              <div class="muted" style="font-size:0.78rem">العمل عبر الرابط العام (@handle) فقط</div>
            </div>
            <input type="checkbox" data-shield-toggle="accountLockActive" ${w.accountLockActive ? 'checked' : ''} />
          </label>
        </div>

        <button type="button" class="btn btn-primary" style="width:100%; margin-top:14px" id="btn-human-verify">
          ✓ إتمام التحقق البشري الفوري (+120 نقطة مكافأة)
        </button>
      </section>

      <section class="card">
        <h2 style="margin:0 0 8px; font-size:1.1rem">📱 تحميل تطبيق الأندرويد (APK)</h2>
        <p class="muted" style="margin:0 0 14px; font-size:0.86rem; line-height:1.6">
          تم تجميع وبناء نسخة تطبيق <strong>نمو بلس</strong> الأصلية للأندرويد (Jetpack Compose + Firebase) بنجاح ويمكنك تحميل ملف APK مباشرة وتثبيته على هاتفك.
        </p>
        <a
          href="/download/nomo-plus-debug.apk"
          download="nomo-plus-debug.apk"
          class="btn btn-primary"
          style="width:100%"
          data-testid="apk-download-link"
        >
          ⬇ تحميل تطبيق نمو بلس للأندرويد (${apkSizeMb} MB)
        </a>
      </section>
    </div>

    <section class="card">
      <h2 style="margin:0 0 12px; font-size:1.1rem">🎧 تذاكر الدعم الفني المباشر</h2>
      <form id="support-ticket-form">
        <div class="form-group">
          <label for="ticket-category">القسم</label>
          <select id="ticket-category" class="form-control">
            <option value="حماية حسابات المشتركين">حماية حسابات المشتركين</option>
            <option value="الدفع وباقات الاشتراك واللايك والمشاهدة">الدفع وباقات الاشتراك واللايك والمشاهدة</option>
            <option value="الحماية من البوتات والاختراق">الحماية من البوتات والاختراق</option>
            <option value="مشكلة تقنية أو استفسار عام">مشكلة تقنية أو استفسار عام</option>
          </select>
        </div>
        <div class="form-group">
          <label for="ticket-subject">عنوان التذكرة</label>
          <input id="ticket-subject" class="form-control" required placeholder="مثال: استفسار حول حملة يوتيوب" />
        </div>
        <div class="form-group">
          <label for="ticket-message">تفاصيل الطلب</label>
          <textarea id="ticket-message" class="form-control" rows="3" required placeholder="اكتب تفاصيل استفسارك هنا..."></textarea>
        </div>
        <button type="submit" class="btn btn-primary">إرسال تذكرة الدعم</button>
      </form>
      <div data-testid="tickets-list" style="margin-top:14px">${ticketItems}</div>
    </section>
  `;
}

function renderStudioScreen() {
  const tabs = [
    { id: 'DASHBOARD', label: '🚀 الحملات' },
    { id: 'EXCHANGE', label: '⚡ الدفع والكسب' },
    { id: 'CHANNELS', label: '👥 قنواتي' },
    { id: 'OPTIMIZER', label: '✨ الترند' },
    { id: 'SECURITY', label: '🛡️ الأمان والدعم' }
  ];

  const tabContent =
    activeTab === 'EXCHANGE'
      ? renderExchangeTab()
      : activeTab === 'CHANNELS'
        ? renderChannelsTab()
        : activeTab === 'OPTIMIZER'
          ? renderOptimizerTab()
          : activeTab === 'SECURITY'
            ? renderSecurityTab()
            : renderDashboardTab();

  return `
    <header class="studio-header">
      <div class="studio-header-inner">
        <div class="studio-brand">
          <img src="/assets/drawable/img_pro_shield_icon_1795893558743.jpg" alt="نمو بلس" />
          <div>
            <div style="font-weight:800; font-size:1rem">نمو بلس</div>
            <div class="muted" style="font-size:0.76rem">${escapeHtml(state.user?.name || 'استوديو صناع المحتوى')}</div>
          </div>
        </div>
        <div class="header-actions">
          <span class="points-badge" data-testid="header-points">⭐ ${formatNum(state.wallet.pointsBalance)} نقطة</span>
          <button type="button" class="icon-btn" id="btn-toggle-theme" aria-label="تبديل المظهر">${state.isDarkTheme ? '☀️' : '🌙'}</button>
          <button type="button" class="btn btn-secondary btn-sm" id="btn-sign-out">تسجيل الخروج</button>
        </div>
      </div>
    </header>

    <nav class="studio-nav" aria-label="أقسام استوديو نمو بلس">
      ${tabs
        .map(
          (t) => `
        <button
          type="button"
          class="tab-btn ${activeTab === t.id ? 'active' : ''}"
          data-tab="${t.id}"
          aria-pressed="${activeTab === t.id}"
        >
          ${t.label}
        </button>
      `
        )
        .join('')}
    </nav>

    <main class="studio-main" data-testid="studio-dashboard">
      ${
        banner
          ? `
        <div class="banner-toast ${banner.isError ? 'error' : ''}" role="status">
          <span>${escapeHtml(banner.message)}</span>
          <button type="button" class="icon-btn" id="btn-close-banner" style="width:30px; height:30px" aria-label="إغلاق الإشعار">✕</button>
        </div>
      `
          : ''
      }
      ${tabContent}
    </main>

    <dialog id="campaign-dialog">
      <div class="modal-header">
        <h3>إطلاق حملة تزويد جديدة</h3>
        <button type="button" class="icon-btn" id="close-campaign-dialog" aria-label="إغلاق">✕</button>
      </div>
      <form id="create-campaign-form">
        <div class="form-group">
          <label for="camp-platform">المنصة</label>
          <select id="camp-platform" class="form-control">
            ${Object.values(PLATFORMS)
              .map((p) => `<option value="${p.id}">${escapeHtml(p.arabicName)} (${escapeHtml(p.badgeLabel)})</option>`)
              .join('')}
          </select>
        </div>
        <div class="form-group">
          <label for="camp-goal">نوع التزويد</label>
          <select id="camp-goal" class="form-control">
            ${Object.values(GOAL_TYPES)
              .map((g) => `<option value="${g.id}">${escapeHtml(g.arabicTitle)}</option>`)
              .join('')}
          </select>
        </div>
        <div class="form-group">
          <label for="camp-title">عنوان الحملة</label>
          <input id="camp-title" class="form-control" required placeholder="مثال: تزويد مشاهدات فيديو مراجعة الهاتف الجديد" />
        </div>
        <div class="form-group">
          <label for="camp-url">رابط الفيديو أو القناة</label>
          <input id="camp-url" class="form-control" required placeholder="https://youtube.com/watch?v=..." />
        </div>
        <div class="form-group">
          <label for="camp-target">العدد المستهدف</label>
          <input id="camp-target" type="number" min="10" max="1000000" value="1000" class="form-control" required />
        </div>
        <button type="submit" class="btn btn-primary" style="width:100%">إطلاق الحملة الآن</button>
      </form>
    </dialog>

    <dialog id="channel-dialog">
      <div class="modal-header">
        <h3>إضافة قناة أو حساب تواصل</h3>
        <button type="button" class="icon-btn" id="close-channel-dialog" aria-label="إغلاق">✕</button>
      </div>
      <form id="add-channel-form">
        <div class="form-group">
          <label for="ch-platform">المنصة</label>
          <select id="ch-platform" class="form-control">
            ${Object.values(PLATFORMS)
              .map((p) => `<option value="${p.id}">${escapeHtml(p.arabicName)}</option>`)
              .join('')}
          </select>
        </div>
        <div class="form-group">
          <label for="ch-name">اسم القناة أو الحساب</label>
          <input id="ch-name" class="form-control" required placeholder="مثال: قناتي التقنية" />
        </div>
        <div class="form-group">
          <label for="ch-handle">المعرف (@handle) أو الرابط</label>
          <input id="ch-handle" class="form-control" required placeholder="@my_channel" />
        </div>
        <div class="form-group">
          <label for="ch-followers">عدد المتابعين الحالي</label>
          <input id="ch-followers" type="number" min="0" value="1200" class="form-control" />
        </div>
        <div class="form-group">
          <label for="ch-target">الهدف القادم للمتابعين</label>
          <input id="ch-target" type="number" min="10" value="10000" class="form-control" />
        </div>
        <button type="submit" class="btn btn-primary" style="width:100%">ربط الحساب الآن</button>
      </form>
    </dialog>
  `;
}

function bindEvents() {
  document.getElementById('btn-toggle-theme')?.addEventListener('click', toggleTheme);

  if (!state.user) {
    document.getElementById('btn-google-signin')?.addEventListener('click', () => {
      document.getElementById('google-auth-dialog')?.showModal();
    });
    document.getElementById('close-google-dialog')?.addEventListener('click', () => {
      document.getElementById('google-auth-dialog')?.close();
    });
    document.getElementById('google-auth-form')?.addEventListener('submit', (e) => {
      e.preventDefault();
      const name = document.getElementById('google-name-input').value.trim() || 'صانع محتوى نمو بلس';
      const email = document.getElementById('google-email-input').value.trim() || 'creator@gmail.com';
      document.getElementById('google-auth-dialog')?.close();
      signInUser(name, email, 'google');
    });
    document.getElementById('btn-direct-launch')?.addEventListener('click', () => {
      signInUser('صانع محتوى نمو بلس', 'studio@nomoplus.app', 'direct');
    });
    document.getElementById('btn-toggle-security')?.addEventListener('click', () => {
      showSecurityAccordion = !showSecurityAccordion;
      render();
    });
    document.querySelectorAll('[data-auth-platform]').forEach((btn) => {
      btn.addEventListener('click', () => {
        selectedAuthPlatform = btn.getAttribute('data-auth-platform');
        render();
      });
    });
    return;
  }

  document.getElementById('btn-sign-out')?.addEventListener('click', signOutUser);
  document.getElementById('btn-close-banner')?.addEventListener('click', () => {
    banner = null;
    render();
  });

  document.querySelectorAll('[data-tab]').forEach((btn) => {
    btn.addEventListener('click', () => {
      activeTab = btn.getAttribute('data-tab');
      render();
    });
  });

  // Dashboard campaign handlers
  document.querySelectorAll('[data-filter-platform]').forEach((btn) => {
    btn.addEventListener('click', () => {
      const val = btn.getAttribute('data-filter-platform');
      selectedPlatformFilter = val || null;
      render();
    });
  });

  document.getElementById('btn-open-campaign-modal')?.addEventListener('click', () => {
    document.getElementById('campaign-dialog')?.showModal();
  });
  document.getElementById('close-campaign-dialog')?.addEventListener('click', () => {
    document.getElementById('campaign-dialog')?.close();
  });
  document.getElementById('create-campaign-form')?.addEventListener('submit', (e) => {
    e.preventDefault();
    const res = createCampaignInState(state, {
      platform: document.getElementById('camp-platform').value,
      goalType: document.getElementById('camp-goal').value,
      title: document.getElementById('camp-title').value,
      targetUrl: document.getElementById('camp-url').value,
      targetCount: Number(document.getElementById('camp-target').value)
    });
    if (res.ok) {
      state = res.state;
      saveState();
      document.getElementById('campaign-dialog')?.close();
      showBanner(`تم إطلاق حملة "${res.campaign.title}" بنجاح!`);
    } else {
      showBanner(res.error, true);
    }
  });

  document.querySelectorAll('[data-boost-campaign]').forEach((btn) => {
    btn.addEventListener('click', () => {
      const id = btn.getAttribute('data-boost-campaign');
      const res = boostCampaignInState(state, id, 1);
      if (res.ok) {
        state = res.state;
        saveState();
        showBanner('تم دفع +1 تفاعل حقيقي للحملة بنجاح!');
      } else {
        showBanner(res.error, true);
      }
    });
  });

  document.querySelectorAll('[data-toggle-campaign]').forEach((btn) => {
    btn.addEventListener('click', () => {
      const id = btn.getAttribute('data-toggle-campaign');
      const res = toggleCampaignPauseInState(state, id);
      if (res.ok) {
        state = res.state;
        saveState();
        showBanner('تم تحديث حالة الحملة بنجاح.');
      } else {
        showBanner(res.error, true);
      }
    });
  });

  document.querySelectorAll('[data-delete-campaign]').forEach((btn) => {
    btn.addEventListener('click', () => {
      const id = btn.getAttribute('data-delete-campaign');
      state = deleteCampaignInState(state, id).state;
      saveState();
      showBanner('تم حذف الحملة.');
    });
  });

  // Exchange tab handlers
  document.querySelectorAll('[data-task-filter]').forEach((btn) => {
    btn.addEventListener('click', () => {
      const val = btn.getAttribute('data-task-filter');
      selectedTaskFilter = val || null;
      render();
    });
  });

  document.querySelectorAll('[data-run-mission]').forEach((btn) => {
    btn.addEventListener('click', () => {
      startMission(btn.getAttribute('data-run-mission'));
    });
  });

  document.querySelectorAll('[data-order-package]').forEach((btn) => {
    btn.addEventListener('click', () => {
      const res = orderPaidPackageInState(state, btn.getAttribute('data-order-package'), '');
      if (res.ok) {
        state = res.state;
        saveState();
        showBanner(`تم تفعيل الباقة المحمية وإضافتها لحملاتك! (الرصيد المتبقي: ${formatNum(res.remainingBalance)} نقطة)`);
      } else {
        showBanner(res.error, true);
      }
    });
  });

  document.getElementById('referral-form')?.addEventListener('submit', (e) => {
    e.preventDefault();
    const code = document.getElementById('referral-code-input').value;
    const res = redeemReferralInState(state, code);
    if (res.ok) {
      state = res.state;
      saveState();
      showBanner(`تم تفعيل كود الدعوة! حصلت على +300 نقطة (رصيدك: ${formatNum(res.newBalance)} نقطة)`);
    } else {
      showBanner(res.error, true);
    }
  });

  // Channels tab handlers
  document.getElementById('btn-open-channel-modal')?.addEventListener('click', () => {
    document.getElementById('channel-dialog')?.showModal();
  });
  document.getElementById('close-channel-dialog')?.addEventListener('click', () => {
    document.getElementById('channel-dialog')?.close();
  });
  document.getElementById('add-channel-form')?.addEventListener('submit', (e) => {
    e.preventDefault();
    const res = addChannelInState(state, {
      platform: document.getElementById('ch-platform').value,
      channelName: document.getElementById('ch-name').value,
      handleOrUrl: document.getElementById('ch-handle').value,
      followersCount: Number(document.getElementById('ch-followers').value),
      targetFollowers: Number(document.getElementById('ch-target').value)
    });
    if (res.ok) {
      state = res.state;
      saveState();
      document.getElementById('channel-dialog')?.close();
      showBanner(`تم ربط حساب "${res.channel.channelName}" بنجاح!`);
    } else {
      showBanner(res.error, true);
    }
  });

  document.querySelectorAll('[data-boost-channel]').forEach((btn) => {
    btn.addEventListener('click', () => {
      const res = boostChannelInState(state, btn.getAttribute('data-boost-channel'));
      if (res.ok) {
        state = res.state;
        saveState();
        showBanner('تم تزويد القناة: +95 متابع و +1,250 مشاهدة!');
      }
    });
  });

  document.querySelectorAll('[data-delete-channel]').forEach((btn) => {
    btn.addEventListener('click', () => {
      state = deleteChannelInState(state, btn.getAttribute('data-delete-channel')).state;
      saveState();
      showBanner('تم إزالة القناة من القائمة.');
    });
  });

  // Optimizer tab handlers
  document.querySelectorAll('[data-copy-hashtags]').forEach((btn) => {
    btn.addEventListener('click', () => {
      const tags = btn.getAttribute('data-copy-hashtags') || '';
      navigator.clipboard?.writeText(tags).catch(() => {});
      showBanner('تم نسخ هاشتاجات الترند إلى الحافظة!');
    });
  });

  // Security & support handlers
  document.querySelectorAll('[data-shield-toggle]').forEach((input) => {
    input.addEventListener('change', () => {
      const key = input.getAttribute('data-shield-toggle');
      state = {
        ...state,
        wallet: {
          ...state.wallet,
          [key]: input.checked
        }
      };
      saveState();
      showBanner('تم حفظ إعدادات درع حماية حسابات المشتركين!');
    });
  });

  document.getElementById('btn-human-verify')?.addEventListener('click', () => {
    const res = completeHumanVerificationInState(state);
    state = res.state;
    saveState();
    showBanner(`تم التحقق البشري وتأمين حسابك! حصلت على +120 نقطة (الرصيد: ${formatNum(res.newBalance)} نقطة)`);
  });

  document.getElementById('support-ticket-form')?.addEventListener('submit', (e) => {
    e.preventDefault();
    const res = submitSupportTicketInState(state, {
      category: document.getElementById('ticket-category').value,
      subject: document.getElementById('ticket-subject').value,
      message: document.getElementById('ticket-message').value
    });
    if (res.ok) {
      state = res.state;
      saveState();
      showBanner('تم إرسال تذكرة الدعم الفني بنجاح!');
    } else {
      showBanner(res.error, true);
    }
  });

  document.querySelectorAll('[data-delete-ticket]').forEach((btn) => {
    btn.addEventListener('click', () => {
      state = deleteSupportTicketInState(state, btn.getAttribute('data-delete-ticket')).state;
      saveState();
      showBanner('تم حذف تذكرة الدعم.');
    });
  });
}

function mountDashboardPerformanceChart() {
  if (!state.user || activeTab !== 'DASHBOARD') return;
  const chartContainer = document.getElementById('performance-chart-root');
  if (!chartContainer || !window.NomoChartWidget) return;

  const seriesData = computeEngagementGrowthSeries(state, chartTimeframe, selectedPlatformFilter);
  const platformLabel = selectedPlatformFilter
    ? PLATFORMS[selectedPlatformFilter]?.arabicName || 'جميع المنصات'
    : 'جميع المنصات';

  window.NomoChartWidget.mountPerformanceChart(chartContainer, {
    seriesData,
    timeframe: chartTimeframe,
    onTimeframeChange: (nextTf) => {
      chartTimeframe = nextTf;
      mountDashboardPerformanceChart();
    },
    platformLabel,
    isDark: state.isDarkTheme
  });
}

function render() {
  applyTheme();
  const prevChartContainer = document.getElementById('performance-chart-root');
  if (prevChartContainer && window.NomoChartWidget) {
    window.NomoChartWidget.unmountPerformanceChart(prevChartContainer);
  }
  const root = document.getElementById('root');
  root.innerHTML = state.user ? renderStudioScreen() : renderAuthScreen();
  bindEvents();
  mountDashboardPerformanceChart();
}

fetch('/api/health')
  .then((r) => r.json())
  .then((data) => {
    apkInfo = data;
    if (activeTab === 'SECURITY') render();
  })
  .catch(() => {});

render();
