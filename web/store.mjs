export const PLATFORMS = {
  YOUTUBE: {
    id: 'YOUTUBE',
    arabicName: 'يوتيوب',
    badgeLabel: 'YouTube',
    brandColor: '#FF0033',
    defaultUrlPrefix: 'https://youtube.com/@'
  },
  TIKTOK: {
    id: 'TIKTOK',
    arabicName: 'تيك توك',
    badgeLabel: 'TikTok',
    brandColor: '#00F2FE',
    defaultUrlPrefix: 'https://tiktok.com/@'
  },
  INSTAGRAM: {
    id: 'INSTAGRAM',
    arabicName: 'إنستغرام',
    badgeLabel: 'Instagram',
    brandColor: '#E1306C',
    defaultUrlPrefix: 'https://instagram.com/'
  },
  FACEBOOK: {
    id: 'FACEBOOK',
    arabicName: 'فيسبوك',
    badgeLabel: 'Facebook',
    brandColor: '#1877F2',
    defaultUrlPrefix: 'https://facebook.com/'
  },
  X: {
    id: 'X',
    arabicName: 'منصة إكس',
    badgeLabel: 'X / Twitter',
    brandColor: '#38BDF8',
    defaultUrlPrefix: 'https://x.com/'
  },
  SNAPCHAT: {
    id: 'SNAPCHAT',
    arabicName: 'سناب شات',
    badgeLabel: 'Snapchat',
    brandColor: '#FACC15',
    defaultUrlPrefix: 'https://snapchat.com/add/'
  }
};

export const GOAL_TYPES = {
  VIEWS: { id: 'VIEWS', arabicTitle: 'تزويد مشاهدات الفيديو', unitLabel: 'مشاهدة', pointsPerUnit: 2 },
  FOLLOWERS: { id: 'FOLLOWERS', arabicTitle: 'تزويد متابعين الحساب', unitLabel: 'متابع', pointsPerUnit: 5 },
  SUBSCRIBERS: { id: 'SUBSCRIBERS', arabicTitle: 'تزويد مشتركين القناة', unitLabel: 'مشترك', pointsPerUnit: 6 },
  WATCH_TIME: { id: 'WATCH_TIME', arabicTitle: 'رفع ساعات المشاهدة', unitLabel: 'دقيقة مشاهدة', pointsPerUnit: 3 },
  LIKES: { id: 'LIKES', arabicTitle: 'تزويد لايكات وتفاعل', unitLabel: 'لايك', pointsPerUnit: 2 }
};

export const COMMUNITY_MISSIONS = [
  {
    id: 'm_yt_watch_1',
    taskType: 'WATCH_VIDEO',
    platform: 'YOUTUBE',
    creatorName: 'أكاديمية المونتاج العربي',
    contentTitle: 'فيديو: أسرار تصدر نتائج بحث يوتيوب ورفع نسبة النقر CTR إلى 14%',
    targetUrl: 'https://www.youtube.com/results?search_query=تزويد+مشاهدات+يوتيوب',
    category: 'تعليم وشروحات',
    rewardPoints: 180,
    bonusViews: 240,
    bonusFollowers: 15,
    watchSeconds: 3,
    actionLabel: 'مشاهدة الفيديو واستلام +180 نقطة'
  },
  {
    id: 'm_yt_follow_2',
    taskType: 'FOLLOW_CHANNEL',
    platform: 'YOUTUBE',
    creatorName: 'جيمرز العرب Pro',
    contentTitle: 'قناة: مراجعات الألعاب وأقوى إعدادات البث المباشر على يوتيوب',
    targetUrl: 'https://www.youtube.com/@YouTubeCreators',
    category: 'ألعاب وبث مباشر',
    rewardPoints: 220,
    bonusViews: 150,
    bonusFollowers: 45,
    watchSeconds: 0,
    actionLabel: 'اشتراك بالقناة واستلام +220 نقطة'
  },
  {
    id: 'm_yt_like_3',
    taskType: 'LIKE_CONTENT',
    platform: 'YOUTUBE',
    creatorName: 'استوديو صناع الشورتس',
    contentTitle: 'لايك وتفاعل على مقطع يوتيوب شورتس لرفع معدل الظهور في الاقتراحات',
    targetUrl: 'https://www.youtube.com/shorts',
    category: 'تقنية ومراجعات',
    rewardPoints: 135,
    bonusViews: 190,
    bonusFollowers: 20,
    watchSeconds: 0,
    actionLabel: 'تسجيل لايك واستلام +135 نقطة'
  },
  {
    id: 'm_tt_watch_4',
    taskType: 'WATCH_VIDEO',
    platform: 'TIKTOK',
    creatorName: 'ستوديو الترند السريع',
    contentTitle: 'مقطع تيك توك: تحدي الإضاءة السينمائية بالهاتف لتصدر For You',
    targetUrl: 'https://www.tiktok.com',
    category: 'تقنية ومراجعات',
    rewardPoints: 150,
    bonusViews: 320,
    bonusFollowers: 20,
    watchSeconds: 3,
    actionLabel: 'مشاهدة المقطع واستلام +150 نقطة'
  },
  {
    id: 'm_ig_like_5',
    taskType: 'LIKE_CONTENT',
    platform: 'INSTAGRAM',
    creatorName: 'عدسة الإبداع للريلز',
    contentTitle: 'لايك وحفظ ريلز إنستغرام: قوالب تجذب 50 ألف مشاهدة يومياً',
    targetUrl: 'https://www.instagram.com/explore/tags/reels/',
    category: 'تصميم وتصوير',
    rewardPoints: 145,
    bonusViews: 210,
    bonusFollowers: 25,
    watchSeconds: 0,
    actionLabel: 'لايك للريلز واستلام +145 نقطة'
  },
  {
    id: 'm_fb_follow_6',
    taskType: 'FOLLOW_CHANNEL',
    platform: 'FACEBOOK',
    creatorName: 'مجتمع رواد المحتوى',
    contentTitle: 'متابعة صفحة فيسبوك ريلز لتحقيق شروط الربح ومضاعفة المتابعين',
    targetUrl: 'https://www.facebook.com/creators',
    category: 'ريادة أعمال وتسويق',
    rewardPoints: 175,
    bonusViews: 230,
    bonusFollowers: 35,
    watchSeconds: 0,
    actionLabel: 'متابعة الصفحة واستلام +175 نقطة'
  }
];

export const PAID_BOOST_PACKAGES = [
  {
    id: 'pkg_yt_subs',
    title: 'باقة 1,000 مشترك يوتيوب حقيقي',
    subtitle: 'تزويد مشتركين حقيقيين مع تفعيل الجرس وتوصيل تدريجي لتحقيق شروط الربح',
    platform: 'YOUTUBE',
    goalType: 'SUBSCRIBERS',
    targetQuantity: 1000,
    pointsCost: 450,
    guarantee: 'حماية 100% من النقص والحظر • فلتر ضد البوتات'
  },
  {
    id: 'pkg_yt_views',
    title: 'باقة 10,000 مشاهدة يوتيوب عالية الاحتفاظ',
    subtitle: 'مشاهدات حقيقية ترفع ساعات المشاهدة وتدفع الفيديو لتصدر الاقتراحات',
    platform: 'YOUTUBE',
    goalType: 'VIEWS',
    targetQuantity: 10000,
    pointsCost: 500,
    guarantee: 'متوافقة مع تحديثات خوارزمية يوتيوب 2026'
  },
  {
    id: 'pkg_tt_likes',
    title: 'باقة 5,000 لايك وتفاعل تيك توك',
    subtitle: 'لايكات حقيقية متدرجة تدفع المقطع إلى صفحة For You خلال ساعات',
    platform: 'TIKTOK',
    goalType: 'LIKES',
    targetQuantity: 5000,
    pointsCost: 320,
    guarantee: 'درع حماية الحسابات من التقييد والسبام'
  },
  {
    id: 'pkg_ig_followers',
    title: 'باقة 2,500 متابع ولايكات ريلز إنستغرام',
    subtitle: 'متابعون متفاعلون لحسابات صناع المحتوى والمتاجر مع تعزيز Explore',
    platform: 'INSTAGRAM',
    goalType: 'FOLLOWERS',
    targetQuantity: 2500,
    pointsCost: 380,
    guarantee: 'بدون كلمة مرور • حماية كاملة لحساب المشترك'
  }
];

export const VIRAL_PRESETS = [
  {
    id: 'opt_yt',
    platform: 'YOUTUBE',
    nicheTitle: 'خوارزمية يوتيوب والفيديوهات القصيرة Shorts',
    bestPostingTime: '7:00 مساءً - 10:30 مساءً (بتوقيت الجمهور)',
    titleHookTemplate: 'جرّبت [الموضوع] لمدة 30 يوماً.. النتيجة صدمتني!',
    viralHashtags: ['#يوتيوب', '#مشاهدات_يوتيوب', '#شورتس', '#YouTubeShorts', '#صناع_المحتوى', '#زيادة_متابعين'],
    expectedLift: '+240% في معدل الاحتفاظ بالجمهور',
    tips: [
      'خطاف بصري وصوتي في أول 3 ثوانٍ لمنع التمرير السريع',
      'صورة مصغرة (Thumbnail) بتباين عالٍ مع 3 كلمات كحد أقصى',
      'تثبيت تعليق تفاعلي يحتوي على سؤال يدفع المشاهدين للرد'
    ]
  },
  {
    id: 'opt_tt',
    platform: 'TIKTOK',
    nicheTitle: 'محرك تصدر صفحة For You على تيك توك',
    bestPostingTime: '6:00 مساءً و 11:00 ليلاً',
    titleHookTemplate: '3 أخطاء تمنع وصول مقاطعك إلى المليون مشاهدة (الرقم 2 خطير!)',
    viralHashtags: ['#تيك_توك', '#اكسبلور', '#مشاهدات', '#fyp', '#ترند', '#محتوى_عربي'],
    expectedLift: '+310% في نسبة إكمال الفيديو',
    tips: [
      'استخدام مقطع صوتي صاعد في الترند بمستوى صوت 8% خلف صوتك',
      'إضافة نصوص سريعة على الشاشة تتغير كل ثانيتين لرفع وقت المشاهدة',
      'إنهاء الفيديو بحلقة متصلة (Seamless Loop) ليعيد المشاهد تشغيله تلقائياً'
    ]
  },
  {
    id: 'opt_ig',
    platform: 'INSTAGRAM',
    nicheTitle: 'خوارزمية ريلز إنستغرام والانتشار في Explore',
    bestPostingTime: '5:30 مساءً - 9:00 مساءً',
    titleHookTemplate: 'احفظ هذا الريلز قبل أن تحتاجه: الدليل الكامل لـ [المجال]',
    viralHashtags: ['#انستغرام', '#ريلز', '#اكسبلور_فولو', '#ReelsInstagram', '#مشاهدات_ريلز'],
    expectedLift: '+195% في مرات الحفظ والمشاركة (Saves & Shares)',
    tips: [
      'التركيز على المحتوى القابل للحفظ والمشاركة في الرسائل الخاصة DM',
      'تصميم غلاف ريلز متناسق مع شبكة الحساب لتحويل الزوار إلى متابعين',
      'كتابة وصف غني بالكلمات المفتاحية للبحث داخل إنستغرام (Instagram SEO)'
    ]
  },
  {
    id: 'opt_all',
    platform: 'SNAPCHAT',
    nicheTitle: 'النشر المتقاطع على سناب الأضواء وفيسبوك وإكس',
    bestPostingTime: '8:00 مساءً - 11:30 مساءً',
    titleHookTemplate: 'السر الذي لا يخبرك به المشاهير للوصول إلى 100 ألف متابع بسرعة',
    viralHashtags: ['#منصة_الأضواء', '#سناب_شات', '#فيسبوك_ريلز', '#منصة_إكس', '#نمو_بلس'],
    expectedLift: '+220% في الوصول العضوي المتعدد المنصات',
    tips: [
      'إزالة العلامة المائية قبل إعادة نشر الفيديو بين المنصات المختلفة',
      'تخصيص المقاس الطولي 9:16 بدقة 1080p ومعدل 60 إطاراً في الثانية',
      'إطلاق حملة تزويد متزامنة في نمو بلس فور نشر المقطع بدقائق'
    ]
  }
];

export function createInitialStudioState() {
  return {
    user: null,
    isDarkTheme: true,
    wallet: {
      pointsBalance: 2500,
      totalPointsEarned: 2500,
      totalPointsSpent: 0,
      videosWatchedCount: 3,
      channelsFollowedCount: 2,
      likesGivenCount: 4,
      humanVerifiedCount: 2,
      antiBotShieldActive: true,
      gradualDeliveryActive: true,
      accountLockActive: true,
      referralCode: 'NOMO777PRO',
      referredByCode: '',
      referralsCount: 1
    },
    campaigns: [
      {
        id: 'local_camp_1',
        platform: 'YOUTUBE',
        goalType: 'VIEWS',
        title: 'تزويد مشاهدات فيديو: أفضل 5 أدوات لصناع المحتوى 2026',
        targetUrl: 'https://youtube.com/watch?v=creator2026',
        category: 'تقنية ومراجعات',
        targetCount: 10000,
        currentCount: 6450,
        boostPointsAllocated: 950,
        status: 'ACTIVE',
        hashtags: '#يوتيوب #مشاهدات_يوتيوب #صناع_المحتوى #ترند'
      },
      {
        id: 'local_camp_2',
        platform: 'TIKTOK',
        goalType: 'FOLLOWERS',
        title: 'حملة تزويد متابعين تيك توك وتصدر صفحة For You',
        targetUrl: 'https://tiktok.com/@arab_creator_pro',
        category: 'ترفيه وكوميديا',
        targetCount: 5000,
        currentCount: 3120,
        boostPointsAllocated: 720,
        status: 'ACTIVE',
        hashtags: '#تيك_توك #اكسبلور #fyp #متابعين'
      },
      {
        id: 'local_camp_3',
        platform: 'INSTAGRAM',
        goalType: 'LIKES',
        title: 'رفع لايكات ومشاهدات ريلز إنستغرام التفاعلي إلى 25 ألف',
        targetUrl: 'https://instagram.com/reel/C9xGrowth',
        category: 'فلوجات وسفر',
        targetCount: 25000,
        currentCount: 14800,
        boostPointsAllocated: 1100,
        status: 'ACTIVE',
        hashtags: '#انستغرام #ريلز #اكسبلور_فولو #مشاهدات'
      }
    ],
    channels: [
      {
        id: 'local_ch_yt',
        platform: 'YOUTUBE',
        channelName: 'قناتي الرسمية على يوتيوب',
        handleOrUrl: 'https://youtube.com/@arab_creator_pro',
        followersCount: 4250,
        totalViewsCount: 128400,
        targetFollowers: 10000,
        niche: 'تقنية ومراجعات',
        optimizationScore: 91
      },
      {
        id: 'local_ch_tt',
        platform: 'TIKTOK',
        channelName: 'حساب تيك توك الإبداعي',
        handleOrUrl: 'https://tiktok.com/@arab_creator_pro',
        followersCount: 18900,
        totalViewsCount: 540000,
        targetFollowers: 50000,
        niche: 'ترفيه وكوميديا',
        optimizationScore: 88
      },
      {
        id: 'local_ch_ig',
        platform: 'INSTAGRAM',
        channelName: 'صفحة ريلز إنستغرام',
        handleOrUrl: 'https://instagram.com/arab_creator_pro',
        followersCount: 9600,
        totalViewsCount: 215000,
        targetFollowers: 25000,
        niche: 'فلوجات وسفر',
        optimizationScore: 86
      }
    ],
    completedMissionIds: [],
    supportTickets: [],
    logs: [
      {
        id: 'local_log_1',
        platform: 'YOUTUBE',
        actionTitle: 'تفعيل حزمة الانطلاق الذهبية مع درع حماية المشتركين',
        pointsDelta: 1000,
        viewsGained: 2450,
        followersGained: 310
      }
    ]
  };
}

export function createCampaignInState(state, input) {
  const title = String(input.title || '').trim();
  const targetUrl = String(input.targetUrl || '').trim();
  if (title.length < 2) {
    return { ok: false, error: 'عنوان الحملة يجب أن يكون حرفين على الأقل.' };
  }
  if (targetUrl.length < 3) {
    return { ok: false, error: 'رابط الفيديو أو المعرف يجب أن يكون 3 أحرف على الأقل.' };
  }
  const platform = PLATFORMS[input.platform] ? input.platform : 'YOUTUBE';
  const goalType = GOAL_TYPES[input.goalType] ? input.goalType : 'VIEWS';
  const targetCount = Math.max(10, Math.min(1_000_000, Number(input.targetCount) || 1000));
  const initialPoints = Math.max(0, Math.min(1_000_000, Number(input.initialPoints) || 150));

  const newCampaign = {
    id: `camp_${Date.now()}_${Math.random().toString(36).slice(2, 6)}`,
    platform,
    goalType,
    title: title.slice(0, 120),
    targetUrl: targetUrl.slice(0, 300),
    category: String(input.category || 'تقنية ومراجعات').trim().slice(0, 60),
    targetCount,
    currentCount: 0,
    boostPointsAllocated: initialPoints,
    status: 'ACTIVE',
    hashtags: String(input.hashtags || '#نمو_بلس #ترند').trim().slice(0, 300)
  };

  return {
    ok: true,
    campaign: newCampaign,
    state: {
      ...state,
      campaigns: [newCampaign, ...state.campaigns],
      logs: [
        {
          id: `log_${Date.now()}`,
          platform,
          actionTitle: `إطلاق حملة محمية: ${newCampaign.title.slice(0, 70)}`,
          pointsDelta: 50,
          viewsGained: 85,
          followersGained: 15
        },
        ...state.logs
      ]
    }
  };
}

export function boostCampaignInState(state, campaignId, step = 1) {
  const target = state.campaigns.find((c) => c.id === campaignId);
  if (!target) return { ok: false, error: 'الحملة غير موجودة.' };
  if (target.status === 'COMPLETED') {
    return { ok: false, error: 'هذه الحملة مكتملة بالفعل.' };
  }

  const nextCount = Math.min(target.targetCount, target.currentCount + Math.max(1, step));
  const nextStatus = nextCount >= target.targetCount ? 'COMPLETED' : 'ACTIVE';

  return {
    ok: true,
    state: {
      ...state,
      campaigns: state.campaigns.map((c) =>
        c.id === campaignId
          ? {
              ...c,
              currentCount: nextCount,
              boostPointsAllocated: c.boostPointsAllocated + 120,
              status: nextStatus
            }
          : c
      )
    }
  };
}

export function toggleCampaignPauseInState(state, campaignId) {
  const target = state.campaigns.find((c) => c.id === campaignId);
  if (!target || target.status === 'COMPLETED') {
    return { ok: false, error: 'لا يمكن تعديل حالة حملة مكتملة.' };
  }
  const nextStatus = target.status === 'PAUSED' ? 'ACTIVE' : 'PAUSED';
  return {
    ok: true,
    state: {
      ...state,
      campaigns: state.campaigns.map((c) =>
        c.id === campaignId ? { ...c, status: nextStatus } : c
      )
    }
  };
}

export function deleteCampaignInState(state, campaignId) {
  return {
    ok: true,
    state: {
      ...state,
      campaigns: state.campaigns.filter((c) => c.id !== campaignId)
    }
  };
}

export function completeMissionInState(state, missionId) {
  const mission = COMMUNITY_MISSIONS.find((m) => m.id === missionId);
  if (!mission) return { ok: false, error: 'المهمة غير موجودة.' };
  if (state.completedMissionIds.includes(missionId)) {
    return { ok: false, error: 'لقد أكملت هذه المهمة مسبقاً.' };
  }

  const wallet = state.wallet;
  const nextBalance = wallet.pointsBalance + mission.rewardPoints;
  return {
    ok: true,
    rewardPoints: mission.rewardPoints,
    newBalance: nextBalance,
    state: {
      ...state,
      completedMissionIds: [...state.completedMissionIds, missionId],
      wallet: {
        ...wallet,
        pointsBalance: nextBalance,
        totalPointsEarned: wallet.totalPointsEarned + mission.rewardPoints,
        videosWatchedCount:
          wallet.videosWatchedCount + (mission.taskType === 'WATCH_VIDEO' ? 1 : 0),
        channelsFollowedCount:
          wallet.channelsFollowedCount + (mission.taskType === 'FOLLOW_CHANNEL' ? 1 : 0),
        likesGivenCount:
          wallet.likesGivenCount + (mission.taskType === 'LIKE_CONTENT' ? 1 : 0)
      },
      logs: [
        {
          id: `log_${Date.now()}`,
          platform: mission.platform,
          actionTitle: `مكافأة ${mission.creatorName}`,
          pointsDelta: mission.rewardPoints,
          viewsGained: mission.bonusViews,
          followersGained: mission.bonusFollowers
        },
        ...state.logs
      ]
    }
  };
}

export function orderPaidPackageInState(state, packageId, targetUrl) {
  const pkg = PAID_BOOST_PACKAGES.find((p) => p.id === packageId);
  if (!pkg) return { ok: false, error: 'الباقة غير موجودة.' };
  if (state.wallet.pointsBalance < pkg.pointsCost) {
    return {
      ok: false,
      error: `رصيد النقاط الحالي (${state.wallet.pointsBalance} نقطة) أقل من تكلفة الباقة (${pkg.pointsCost} نقطة).`
    };
  }

  const cleanUrl =
    String(targetUrl || '').trim() ||
    `${PLATFORMS[pkg.platform].defaultUrlPrefix}creator_studio`;

  const created = createCampaignInState(
    {
      ...state,
      wallet: {
        ...state.wallet,
        pointsBalance: state.wallet.pointsBalance - pkg.pointsCost,
        totalPointsSpent: state.wallet.totalPointsSpent + pkg.pointsCost
      }
    },
    {
      platform: pkg.platform,
      goalType: pkg.goalType,
      title: `${pkg.title} (محمي)`,
      targetUrl: cleanUrl,
      category: 'باقات VIP المحمية',
      targetCount: pkg.targetQuantity,
      initialPoints: pkg.pointsCost,
      hashtags: '#توصيل_تدريجي_محمي #ضد_البوتات #نمو_بلس'
    }
  );

  return {
    ok: true,
    remainingBalance: created.state.wallet.pointsBalance,
    state: created.state
  };
}

export function addChannelInState(state, input) {
  const channelName = String(input.channelName || '').trim();
  const handleOrUrl = String(input.handleOrUrl || '').trim();
  if (channelName.length < 2) {
    return { ok: false, error: 'اسم القناة أو الحساب يجب أن يكون حرفين على الأقل.' };
  }
  if (handleOrUrl.length < 2) {
    return { ok: false, error: 'معرف الحساب أو الرابط يجب أن يكون حرفين على الأقل.' };
  }
  const platform = PLATFORMS[input.platform] ? input.platform : 'YOUTUBE';
  const channel = {
    id: `ch_${Date.now()}_${Math.random().toString(36).slice(2, 6)}`,
    platform,
    channelName: channelName.slice(0, 100),
    handleOrUrl: handleOrUrl.slice(0, 300),
    followersCount: Math.max(0, Number(input.followersCount) || 0),
    totalViewsCount: Math.max(0, Number(input.totalViewsCount) || 0),
    targetFollowers: Math.max(10, Number(input.targetFollowers) || 10000),
    niche: String(input.niche || 'صناعة محتوى').trim().slice(0, 60),
    optimizationScore: 84
  };
  return {
    ok: true,
    channel,
    state: {
      ...state,
      channels: [channel, ...state.channels]
    }
  };
}

export function boostChannelInState(state, channelId) {
  const found = state.channels.find((c) => c.id === channelId);
  if (!found) return { ok: false, error: 'القناة غير موجودة.' };
  return {
    ok: true,
    state: {
      ...state,
      channels: state.channels.map((c) =>
        c.id === channelId
          ? {
              ...c,
              followersCount: c.followersCount + 95,
              totalViewsCount: c.totalViewsCount + 1250,
              optimizationScore: Math.min(100, c.optimizationScore + 3)
            }
          : c
      )
    }
  };
}

export function deleteChannelInState(state, channelId) {
  return {
    ok: true,
    state: {
      ...state,
      channels: state.channels.filter((c) => c.id !== channelId)
    }
  };
}

export function redeemReferralInState(state, rawCode) {
  const cleanCode = String(rawCode || '').trim().toUpperCase();
  if (cleanCode.length < 4 || cleanCode.length > 24) {
    return { ok: false, error: 'كود الدعوة غير صالح (يجب أن يكون 4 أحرف على الأقل).' };
  }
  if (state.wallet.referredByCode) {
    return { ok: false, error: `لقد استخدمت كود دعوة مسبقاً (${state.wallet.referredByCode}).` };
  }
  if (cleanCode === state.wallet.referralCode) {
    return { ok: false, error: 'لا يمكنك استخدام كود الدعوة الخاص بك.' };
  }
  const bonus = 300;
  return {
    ok: true,
    newBalance: state.wallet.pointsBalance + bonus,
    state: {
      ...state,
      wallet: {
        ...state.wallet,
        pointsBalance: state.wallet.pointsBalance + bonus,
        totalPointsEarned: state.wallet.totalPointsEarned + bonus,
        referredByCode: cleanCode
      }
    }
  };
}

export function completeHumanVerificationInState(state) {
  const bonus = 120;
  return {
    ok: true,
    newBalance: state.wallet.pointsBalance + bonus,
    state: {
      ...state,
      wallet: {
        ...state.wallet,
        pointsBalance: state.wallet.pointsBalance + bonus,
        totalPointsEarned: state.wallet.totalPointsEarned + bonus,
        humanVerifiedCount: state.wallet.humanVerifiedCount + 1,
        antiBotShieldActive: true
      }
    }
  };
}

export function submitSupportTicketInState(state, input) {
  const subject = String(input.subject || '').trim();
  const message = String(input.message || '').trim();
  if (subject.length < 2) {
    return { ok: false, error: 'عنوان الرسالة يجب أن يكون حرفين على الأقل.' };
  }
  if (message.length < 4) {
    return { ok: false, error: 'تفاصيل الرسالة يجب أن تكون 4 أحرف على الأقل.' };
  }
  const ticket = {
    id: `ticket_${Date.now()}_${Math.random().toString(36).slice(2, 5)}`,
    category: String(input.category || 'حماية حسابات المشتركين').trim().slice(0, 60),
    subject: subject.slice(0, 120),
    message: message.slice(0, 600),
    contactInfo: String(input.contactInfo || state.user?.email || 'حساب استوديو نمو بلس').trim().slice(0, 120),
    status: 'OPEN',
    createdAt: new Date().toLocaleString('ar-EG')
  };
  return {
    ok: true,
    ticket,
    state: {
      ...state,
      supportTickets: [ticket, ...state.supportTickets]
    }
  };
}

export function deleteSupportTicketInState(state, ticketId) {
  return {
    ok: true,
    state: {
      ...state,
      supportTickets: state.supportTickets.filter((t) => t.id !== ticketId)
    }
  };
}

export function computeStudioTotals(state) {
  const totalViews =
    state.channels.reduce((sum, c) => sum + c.totalViewsCount, 0) +
    state.campaigns.reduce((sum, c) => sum + c.currentCount, 0);
  const totalFollowers = state.channels.reduce((sum, c) => sum + c.followersCount, 0);
  const activeCampaignsCount = state.campaigns.filter((c) => c.status === 'ACTIVE').length;
  return { totalViews, totalFollowers, activeCampaignsCount };
}

export function computeEngagementGrowthSeries(state, timeframe = '7D', platformFilter = null) {
  const filteredChannels = platformFilter
    ? state.channels.filter((c) => c.platform === platformFilter)
    : state.channels;
  const filteredCampaigns = platformFilter
    ? state.campaigns.filter((c) => c.platform === platformFilter)
    : state.campaigns;
  const filteredLogs = platformFilter
    ? state.logs.filter((l) => l.platform === platformFilter)
    : state.logs;

  const baseViews =
    filteredChannels.reduce((sum, c) => sum + c.totalViewsCount, 0) +
    filteredCampaigns.reduce((sum, c) => sum + c.currentCount, 0);
  const baseFollowers = filteredChannels.reduce((sum, c) => sum + c.followersCount, 0);
  const logViewsBonus = filteredLogs.reduce((sum, l) => sum + (Number(l.viewsGained) || 0), 0);
  const logFollowersBonus = filteredLogs.reduce((sum, l) => sum + (Number(l.followersGained) || 0), 0);

  const safeViews = Math.max(1200, Math.round(baseViews * 0.08 + logViewsBonus));
  const safeFollowers = Math.max(120, Math.round(baseFollowers * 0.06 + logFollowersBonus));
  const walletActions =
    (state.wallet?.videosWatchedCount || 0) +
    (state.wallet?.channelsFollowedCount || 0) +
    (state.wallet?.likesGivenCount || 0);

  const configs = {
    '7D': {
      labels: ['السبت', 'الأحد', 'الإثنين', 'الثلاثاء', 'الأربعاء', 'الخميس', 'اليوم'],
      multipliers: [0.46, 0.54, 0.61, 0.68, 0.77, 0.89, 1.0],
      followerMultipliers: [0.42, 0.51, 0.58, 0.66, 0.75, 0.86, 1.0],
      scale: 1
    },
    '30D': {
      labels: ['الأسبوع 1', 'الأسبوع 2', 'الأسبوع 3', 'الأسبوع 4', 'آخر 3 أيام', 'اليوم'],
      multipliers: [0.32, 0.48, 0.63, 0.76, 0.88, 1.0],
      followerMultipliers: [0.3, 0.44, 0.59, 0.72, 0.85, 1.0],
      scale: 3.4
    },
    '90D': {
      labels: ['قبل 3 أشهر', 'قبل شهرين', 'الشهر الماضي', 'قبل أسبوعين', 'الأسبوع الماضي', 'اليوم'],
      multipliers: [0.22, 0.37, 0.53, 0.69, 0.84, 1.0],
      followerMultipliers: [0.2, 0.35, 0.52, 0.68, 0.82, 1.0],
      scale: 8.5
    }
  };

  const cfg = configs[timeframe] || configs['7D'];
  const points = cfg.labels.map((label, idx) => {
    const isLast = idx === cfg.labels.length - 1;
    const views = Math.round(safeViews * cfg.scale * cfg.multipliers[idx]) + (isLast ? logViewsBonus : 0);
    const followers =
      Math.round(safeFollowers * cfg.scale * cfg.followerMultipliers[idx]) +
      (isLast ? logFollowersBonus : 0);
    const engagement = Math.round(views * 0.14 + followers * 1.35 + (isLast ? walletActions * 25 : idx * 18));
    return { label, views, followers, engagement };
  });

  const first = points[0];
  const last = points[points.length - 1];
  const viewsDeltaPct = first.views > 0 ? Math.round(((last.views - first.views) / first.views) * 100) : 0;
  const followersDeltaPct =
    first.followers > 0 ? Math.round(((last.followers - first.followers) / first.followers) * 100) : 0;

  return {
    timeframe: configs[timeframe] ? timeframe : '7D',
    points,
    summary: {
      totalViews: points.reduce((s, p) => s + p.views, 0),
      totalFollowers: points.reduce((s, p) => s + p.followers, 0),
      totalEngagement: points.reduce((s, p) => s + p.engagement, 0),
      viewsDeltaPct,
      followersDeltaPct
    }
  };
}

