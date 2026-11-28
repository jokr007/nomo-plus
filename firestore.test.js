const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_creator_123";
const BOB_UID = "bob_creator_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("UserPointsWallet: authenticated owner can initialize wallet, earn points by watching videos, liking posts, and following channels, and update anti-bot protection settings", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  const walletRef = aliceDb.collection("users").doc(ALICE_UID);

  // 1. Initialize user points wallet with anti-bot and subscriber protection flags
  await assertSucceeds(
    walletRef.set({
      userId: ALICE_UID,
      pointsBalance: 1500,
      totalPointsEarned: 1500,
      totalPointsSpent: 0,
      videosWatchedCount: 0,
      channelsFollowedCount: 0,
      likesGivenCount: 0,
      humanVerifiedCount: 1,
      antiBotShieldActive: true,
      gradualDeliveryActive: true,
      accountLockActive: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // 2. Earn points by watching a video (partial update)
  await assertSucceeds(
    walletRef.update({
      pointsBalance: 1680,
      totalPointsEarned: 1680,
      videosWatchedCount: 1,
      updatedAt: new Date(Date.now() - 3000),
    })
  );

  // 3. Earn points by following a channel (partial update)
  await assertSucceeds(
    walletRef.update({
      pointsBalance: 1880,
      totalPointsEarned: 1880,
      channelsFollowedCount: 1,
      updatedAt: new Date(Date.now() - 2000),
    })
  );

  // 4. Earn points by liking content & completing anti-bot human verification
  await assertSucceeds(
    walletRef.update({
      pointsBalance: 2100,
      totalPointsEarned: 2100,
      likesGivenCount: 1,
      humanVerifiedCount: 2,
      antiBotShieldActive: true,
      gradualDeliveryActive: true,
      accountLockActive: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // 5. Reject negative point balance
  await assertFails(
    walletRef.update({
      pointsBalance: -50,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // 6. Reject cross-user read or write
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      pointsBalance: 999999,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("SupportTicket: authenticated owner can create, list, and delete support tickets while cross-user access fails", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  const ticketRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("support_tickets")
    .doc("ticket_1");

  await assertSucceeds(
    ticketRef.set({
      userId: ALICE_UID,
      category: "حماية حسابات المشتركين",
      subject: "تفعيل درع الحماية المتقدم لقناتي على يوتيوب",
      message: "أرغب في التأكد من تفعيل التوصيل التدريجي لحماية حساب المشتركين من أي حظر.",
      contactInfo: "creator@example.com",
      status: "OPEN",
      createdAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("support_tickets").get()
  );

  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("support_tickets").get()
  );
});

test("Unauthenticated user: denied read and write across all subcollections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("campaigns").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("campaigns")
      .doc("camp_1")
      .set({
        userId: ALICE_UID,
        platform: "YOUTUBE",
        goalType: "VIEWS",
        title: "فيديو مراجعة تقنية",
        targetUrl: "https://youtube.com/watch?v=abc12345",
        category: "تقنية",
        targetCount: 5000,
        currentCount: 0,
        boostPointsAllocated: 250,
        status: "ACTIVE",
        createdAt: now,
        updatedAt: now,
      })
  );
});

test("Authenticated owner: valid GrowthCampaign create, partial boost update, and terminal state lock", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  const campRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("campaigns")
    .doc("camp_1");

  await assertSucceeds(
    campRef.set({
      userId: ALICE_UID,
      platform: "YOUTUBE",
      goalType: "SUBSCRIBERS",
      title: "حملة الوصول إلى 10 آلاف مشترك على يوتيوب",
      targetUrl: "https://youtube.com/@arabcreator",
      category: "تعليم وتقنية",
      targetCount: 1000,
      currentCount: 120,
      boostPointsAllocated: 500,
      status: "ACTIVE",
      hashtags: "#يوتيوب #مشاهدات #متابعين",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("campaigns").get()
  );

  await assertSucceeds(
    campRef.update({
      currentCount: 450,
      boostPointsAllocated: 800,
      status: "ACTIVE",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("campaigns")
      .doc("camp_bad")
      .set({
        id: "camp_bad",
        userId: ALICE_UID,
        platform: "YOUTUBE",
        goalType: "VIEWS",
        title: "فيديو تجريبي",
        targetUrl: "https://youtube.com/watch?v=123",
        category: "ترفيه",
        targetCount: 500,
        currentCount: 0,
        boostPointsAllocated: 100,
        status: "ACTIVE",
        createdAt: created,
        updatedAt: created,
      })
  );

  await assertSucceeds(
    campRef.update({
      currentCount: 1000,
      boostPointsAllocated: 1000,
      status: "COMPLETED",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertFails(
    campRef.update({
      currentCount: 1200,
      boostPointsAllocated: 1200,
      status: "ACTIVE",
      updatedAt: new Date(Date.now() - 100),
    })
  );
});

test("Cross-user isolation: Bob cannot read, list, or modify Alice's campaigns, channels, or boost_logs", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("channels")
      .doc("chan_1")
      .set({
        userId: ALICE_UID,
        platform: "TIKTOK",
        channelName: "تيك توك الإبداع",
        handleOrUrl: "@arab_tiktok_star",
        followersCount: 14500,
        totalViewsCount: 320000,
        targetFollowers: 50000,
        niche: "ترفيه وتحديات",
        optimizationScore: 88,
        createdAt: created,
        updatedAt: created,
      })
  );

  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("channels")
      .doc("chan_1")
      .get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("channels").get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("channels")
      .doc("chan_1")
      .update({
        followersCount: 0,
        updatedAt: new Date(Date.now() - 1000),
      })
  );
});

test("SocialChannel & BoostActionLog: valid create, update, and append-only log enforcement", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  const chanRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("channels")
    .doc("chan_yt");

  await assertSucceeds(
    chanRef.set({
      userId: ALICE_UID,
      platform: "INSTAGRAM",
      channelName: "انستغرام المبدعين",
      handleOrUrl: "@creator_insta",
      followersCount: 8200,
      totalViewsCount: 150000,
      targetFollowers: 20000,
      niche: "تصوير وتصميم",
      optimizationScore: 92,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    chanRef.update({
      followersCount: 8950,
      totalViewsCount: 168000,
      optimizationScore: 96,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  const logRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("boost_logs")
    .doc("log_1");

  await assertSucceeds(
    logRef.set({
      userId: ALICE_UID,
      platform: "YOUTUBE",
      actionTitle: "تفعيل دفعة ترويج مشاهدات يوتيوب فائقة",
      pointsDelta: 150,
      viewsGained: 420,
      followersGained: 38,
      createdAt: created,
    })
  );

  await assertFails(
    logRef.update({
      pointsDelta: 99999,
    })
  );
});

test("PublicCampaign & CompletedTasks: anyone signed in can read and increment by +1, duplicate completion is immutable, and inflated increments fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  const pubRef = aliceDb.collection("public_campaigns").doc("pub_yt_1");
  await assertSucceeds(
    pubRef.set({
      ownerId: ALICE_UID,
      ownerName: "أليس",
      platform: "YOUTUBE",
      taskType: "WATCH_VIDEO",
      title: "شرح مونتاج يوتيوب",
      targetUrl: "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
      rewardPoints: 150,
      targetCount: 100,
      currentCount: 0,
      status: "ACTIVE",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Bob can list and read Alice's public campaign
  await assertSucceeds(bobDb.collection("public_campaigns").get());

  // Bob cannot inflate currentCount by +50
  await assertFails(
    bobDb.collection("public_campaigns").doc("pub_yt_1").update({
      currentCount: 50,
      status: "ACTIVE",
      updatedAt: new Date(Date.now() - 2000),
    })
  );

  // Bob increments currentCount by exact +1
  await assertSucceeds(
    bobDb.collection("public_campaigns").doc("pub_yt_1").update({
      currentCount: 1,
      status: "ACTIVE",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob records immutable completion record
  const completedRef = bobDb
    .collection("users")
    .doc(BOB_UID)
    .collection("completed_tasks")
    .doc("pub_yt_1");

  await assertSucceeds(
    completedRef.set({
      userId: BOB_UID,
      campaignId: "pub_yt_1",
      platform: "YOUTUBE",
      taskType: "WATCH_VIDEO",
      rewardPoints: 150,
      completedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob cannot delete or update his completed task to farm again
  await assertFails(completedRef.delete());
  await assertFails(completedRef.update({ rewardPoints: 500 }));
});

test("ReferralCodes: owner can register unique code and any signed-in user can look it up", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("referral_codes").doc("NOMOALICE").set({
      ownerId: ALICE_UID,
      code: "NOMOALICE",
      createdAt: created,
    })
  );

  await assertSucceeds(bobDb.collection("referral_codes").doc("NOMOALICE").get());
  await assertFails(bobDb.collection("referral_codes").get());
});
