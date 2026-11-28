package com.example.data

import androidx.annotation.Keep
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.FacebookBlue
import com.example.ui.theme.InstagramMagenta
import com.example.ui.theme.SnapchatAmber
import com.example.ui.theme.TikTokCyan
import com.example.ui.theme.XSlate
import com.example.ui.theme.YouTubeRed
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class SocialPlatform(
    val arabicName: String,
    val badgeLabel: String,
    val brandColor: Color,
    val defaultUrlPrefix: String
) {
    YOUTUBE("يوتيوب", "YouTube", YouTubeRed, "https://youtube.com/@"),
    TIKTOK("تيك توك", "TikTok", TikTokCyan, "https://tiktok.com/@"),
    INSTAGRAM("إنستغرام", "Instagram", InstagramMagenta, "https://instagram.com/"),
    FACEBOOK("فيسبوك", "Facebook", FacebookBlue, "https://facebook.com/"),
    X("منصة إكس", "X / Twitter", XSlate, "https://x.com/"),
    SNAPCHAT("سناب شات", "Snapchat", SnapchatAmber, "https://snapchat.com/add/");

    companion object {
        fun fromRaw(raw: String?): SocialPlatform =
            entries.firstOrNull { it.name == raw } ?: YOUTUBE
    }
}

enum class GoalType(
    val arabicTitle: String,
    val unitLabel: String,
    val pointsPerUnit: Int
) {
    VIEWS("تزويد مشاهدات الفيديو", "مشاهدة", 2),
    FOLLOWERS("تزويد متابعين الحساب", "متابع", 5),
    SUBSCRIBERS("تزويد مشتركين القناة", "مشترك", 6),
    WATCH_TIME("رفع ساعات المشاهدة", "دقيقة مشاهدة", 3),
    LIKES("تزويد لايكات وتفاعل", "لايك", 2);

    companion object {
        fun fromRaw(raw: String?): GoalType =
            entries.firstOrNull { it.name == raw } ?: VIEWS
    }
}

enum class CampaignStatus(val arabicLabel: String) {
    ACTIVE("نشطة ومحمية"),
    PAUSED("متوقفة مؤقتاً"),
    COMPLETED("مكتملة بنجاح");

    companion object {
        fun fromRaw(raw: String?): CampaignStatus =
            entries.firstOrNull { it.name == raw } ?: ACTIVE
    }
}

enum class EarnTaskType(val arabicLabel: String) {
    WATCH_VIDEO("الدفع مقابل المشاهدة"),
    FOLLOW_CHANNEL("الدفع مقابل الاشتراك"),
    LIKE_CONTENT("الدفع مقابل اللايك")
}

@Keep
@IgnoreExtraProperties
data class UserPointsWallet(
    @DocumentId val id: String = "",
    val userId: String = "",
    val pointsBalance: Long = 1500L,
    val totalPointsEarned: Long = 1500L,
    val totalPointsSpent: Long = 0L,
    val videosWatchedCount: Long = 0L,
    val channelsFollowedCount: Long = 0L,
    val likesGivenCount: Long = 0L,
    val humanVerifiedCount: Long = 1L,
    val antiBotShieldActive: Boolean = true,
    val gradualDeliveryActive: Boolean = true,
    val accountLockActive: Boolean = true,
    val referralCode: String = "",
    val referredByCode: String = "",
    val referralsCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GrowthCampaign(
    @DocumentId val id: String = "",
    val userId: String = "",
    val platform: String = SocialPlatform.YOUTUBE.name,
    val goalType: String = GoalType.VIEWS.name,
    val title: String = "",
    val targetUrl: String = "",
    val category: String = "تقنية",
    val targetCount: Long = 1000L,
    val currentCount: Long = 0L,
    val boostPointsAllocated: Long = 100L,
    val status: String = CampaignStatus.ACTIVE.name,
    val hashtags: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val platformEnum: SocialPlatform
        get() = SocialPlatform.fromRaw(platform)

    val goalTypeEnum: GoalType
        get() = GoalType.fromRaw(goalType)

    val statusEnum: CampaignStatus
        get() = CampaignStatus.fromRaw(status)

    val progressFraction: Float
        get() = if (targetCount <= 0L) 0f else (currentCount.toFloat() / targetCount.toFloat()).coerceIn(0f, 1f)
}

@Keep
@IgnoreExtraProperties
data class SocialChannel(
    @DocumentId val id: String = "",
    val userId: String = "",
    val platform: String = SocialPlatform.YOUTUBE.name,
    val channelName: String = "",
    val handleOrUrl: String = "",
    val followersCount: Long = 0L,
    val totalViewsCount: Long = 0L,
    val targetFollowers: Long = 10000L,
    val niche: String = "صناعة محتوى",
    val optimizationScore: Long = 75L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val platformEnum: SocialPlatform
        get() = SocialPlatform.fromRaw(platform)

    val milestoneFraction: Float
        get() = if (targetFollowers <= 0L) 0f else (followersCount.toFloat() / targetFollowers.toFloat()).coerceIn(0f, 1f)
}

@Keep
@IgnoreExtraProperties
data class BoostActionLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val platform: String = SocialPlatform.YOUTUBE.name,
    val actionTitle: String = "",
    val pointsDelta: Long = 0L,
    val viewsGained: Long = 0L,
    val followersGained: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    val platformEnum: SocialPlatform
        get() = SocialPlatform.fromRaw(platform)
}

@Keep
@IgnoreExtraProperties
data class SupportTicket(
    @DocumentId val id: String = "",
    val userId: String = "",
    val category: String = "حماية حسابات المشتركين",
    val subject: String = "",
    val message: String = "",
    val contactInfo: String = "",
    val status: String = "OPEN",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PublicCampaign(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val ownerName: String = "صانع محتوى",
    val platform: String = SocialPlatform.YOUTUBE.name,
    val taskType: String = EarnTaskType.WATCH_VIDEO.name,
    val title: String = "",
    val targetUrl: String = "",
    val rewardPoints: Long = 150L,
    val targetCount: Long = 100L,
    val currentCount: Long = 0L,
    val status: String = CampaignStatus.ACTIVE.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val platformEnum: SocialPlatform
        get() = SocialPlatform.fromRaw(platform)

    val taskTypeEnum: EarnTaskType
        get() = EarnTaskType.entries.firstOrNull { it.name == taskType } ?: EarnTaskType.WATCH_VIDEO

    val statusEnum: CampaignStatus
        get() = CampaignStatus.fromRaw(status)

    val progressFraction: Float
        get() = if (targetCount <= 0L) 0f else (currentCount.toFloat() / targetCount.toFloat()).coerceIn(0f, 1f)
}

@Keep
@IgnoreExtraProperties
data class CompletedTaskRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val campaignId: String = "",
    val platform: String = SocialPlatform.YOUTUBE.name,
    val taskType: String = EarnTaskType.WATCH_VIDEO.name,
    val rewardPoints: Long = 0L,
    @ServerTimestamp val completedAt: Timestamp? = null
)

object YouTubeUrlHelper {
    private val patterns = listOf(
        Regex("(?:youtube\\.com/watch\\?v=|youtu\\.be/|youtube\\.com/shorts/|youtube\\.com/embed/)([A-Za-z0-9_-]{11})")
    )

    fun extractVideoId(url: String): String? {
        for (regex in patterns) {
            val match = regex.find(url)
            if (match != null) {
                return match.groupValues.getOrNull(1)
            }
        }
        return null
    }
}

data class CommunityBoostMission(
    val id: String,
    val taskType: EarnTaskType,
    val platform: SocialPlatform,
    val creatorName: String,
    val contentTitle: String,
    val targetHandleOrUrl: String,
    val category: String,
    val rewardPoints: Long,
    val bonusViewsToUser: Long,
    val bonusFollowersToUser: Long,
    val watchDurationSeconds: Int = 5,
    val actionLabel: String
)

data class PaidBoostPackage(
    val id: String,
    val title: String,
    val subtitle: String,
    val platform: SocialPlatform,
    val goalType: GoalType,
    val targetQuantity: Long,
    val pointsCost: Long,
    val priceDisplay: String,
    val protectionGuarantee: String
)

data class AppEssentialSection(
    val id: String,
    val title: String,
    val badge: String,
    val summary: String,
    val bulletPoints: List<String>
)

data class ViralOptimizationPreset(
    val id: String,
    val platform: SocialPlatform,
    val nicheTitle: String,
    val bestPostingTime: String,
    val titleHookTemplate: String,
    val viralHashtags: List<String>,
    val expectedEngagementLift: String,
    val checklistTips: List<String>
)

object CreatorGrowthCatalog {
    val categories = listOf(
        "تقنية ومراجعات",
        "ألعاب وبث مباشر",
        "تعليم وشروحات",
        "ترفيه وكوميديا",
        "رياضة ولياقة",
        "فلوجات وسفر",
        "طبخ ووصفات",
        "ريادة أعمال وتسويق"
    )

    val supportCategories = listOf(
        "حماية حسابات المشتركين",
        "الدفع وباقات الاشتراك واللايك والمشاهدة",
        "الحماية من البوتات والاختراق",
        "مشكلة تقنية أو استفسار عام",
        "اقتراح ميزة جديدة"
    )

    val communityMissions = listOf(
        CommunityBoostMission(
            id = "m_yt_watch_1",
            taskType = EarnTaskType.WATCH_VIDEO,
            platform = SocialPlatform.YOUTUBE,
            creatorName = "أكاديمية المونتاج العربي",
            contentTitle = "فيديو: أسرار تصدر نتائج بحث يوتيوب ورفع نسبة النقر CTR إلى 14%",
            targetHandleOrUrl = "https://www.youtube.com/results?search_query=تزويد+مشاهدات+يوتيوب",
            category = "تعليم وشروحات",
            rewardPoints = 180L,
            bonusViewsToUser = 240L,
            bonusFollowersToUser = 15L,
            watchDurationSeconds = 5,
            actionLabel = "مشاهدة الفيديو واستلام +180 نقطة"
        ),
        CommunityBoostMission(
            id = "m_yt_follow_2",
            taskType = EarnTaskType.FOLLOW_CHANNEL,
            platform = SocialPlatform.YOUTUBE,
            creatorName = "جيمرز العرب Pro",
            contentTitle = "قناة: مراجعات الألعاب وأقوى إعدادات البث المباشر على يوتيوب",
            targetHandleOrUrl = "https://www.youtube.com/@YouTubeCreators",
            category = "ألعاب وبث مباشر",
            rewardPoints = 220L,
            bonusViewsToUser = 150L,
            bonusFollowersToUser = 45L,
            watchDurationSeconds = 0,
            actionLabel = "اشتراك بالقناة واستلام +220 نقطة"
        ),
        CommunityBoostMission(
            id = "m_yt_like_3",
            taskType = EarnTaskType.LIKE_CONTENT,
            platform = SocialPlatform.YOUTUBE,
            creatorName = "استوديو صناع الشورتس",
            contentTitle = "لايك وتفاعل على مقطع يوتيوب شورتس لرفع معدل الظهور في الاقتراحات",
            targetHandleOrUrl = "https://www.youtube.com/shorts",
            category = "تقنية ومراجعات",
            rewardPoints = 135L,
            bonusViewsToUser = 190L,
            bonusFollowersToUser = 20L,
            watchDurationSeconds = 0,
            actionLabel = "تسجيل لايك واستلام +135 نقطة"
        ),
        CommunityBoostMission(
            id = "m_tt_watch_4",
            taskType = EarnTaskType.WATCH_VIDEO,
            platform = SocialPlatform.TIKTOK,
            creatorName = "ستوديو الترند السريع",
            contentTitle = "مقطع تيك توك: تحدي الإضاءة السينمائية بالهاتف لتصدر For You",
            targetHandleOrUrl = "https://www.tiktok.com/tag/صناع_المحتوى",
            category = "تقنية ومراجعات",
            rewardPoints = 150L,
            bonusViewsToUser = 320L,
            bonusFollowersToUser = 20L,
            watchDurationSeconds = 4,
            actionLabel = "مشاهدة المقطع واستلام +150 نقطة"
        ),
        CommunityBoostMission(
            id = "m_ig_like_5",
            taskType = EarnTaskType.LIKE_CONTENT,
            platform = SocialPlatform.INSTAGRAM,
            creatorName = "عدسة الإبداع للريلز",
            contentTitle = "لايك وحفظ ريلز إنستغرام: قوالب تجذب 50 ألف مشاهدة يومياً",
            targetHandleOrUrl = "https://www.instagram.com/explore/tags/reels/",
            category = "تصميم وتصوير",
            rewardPoints = 145L,
            bonusViewsToUser = 210L,
            bonusFollowersToUser = 25L,
            watchDurationSeconds = 0,
            actionLabel = "لايك للريلز واستلام +145 نقطة"
        ),
        CommunityBoostMission(
            id = "m_fb_follow_6",
            taskType = EarnTaskType.FOLLOW_CHANNEL,
            platform = SocialPlatform.FACEBOOK,
            creatorName = "مجتمع رواد المحتوى",
            contentTitle = "متابعة صفحة فيسبوك ريلز لتحقيق شروط الربح ومضاعفة المتابعين",
            targetHandleOrUrl = "https://www.facebook.com/creators",
            category = "ريادة أعمال وتسويق",
            rewardPoints = 175L,
            bonusViewsToUser = 230L,
            bonusFollowersToUser = 35L,
            watchDurationSeconds = 0,
            actionLabel = "متابعة الصفحة واستلام +175 نقطة"
        ),
        CommunityBoostMission(
            id = "m_snap_watch_7",
            taskType = EarnTaskType.WATCH_VIDEO,
            platform = SocialPlatform.SNAPCHAT,
            creatorName = "نجوم منصة الأضواء Spotlight",
            contentTitle = "مقطع الأضواء: كيف ترفع مقاطعك وتحصل على آلاف المشاهدات يومياً",
            targetHandleOrUrl = "https://www.snapchat.com/spotlight",
            category = "فلوجات وسفر",
            rewardPoints = 170L,
            bonusViewsToUser = 290L,
            bonusFollowersToUser = 22L,
            watchDurationSeconds = 5,
            actionLabel = "مشاهدة الأضواء واستلام +170 نقطة"
        ),
        CommunityBoostMission(
            id = "m_x_like_8",
            taskType = EarnTaskType.LIKE_CONTENT,
            platform = SocialPlatform.X,
            creatorName = "ثريدات التقنية والذكاء",
            contentTitle = "لايك وإعادة نشر ثريد تقني لزيادة الانطباعات والمتابعين على منصة X",
            targetHandleOrUrl = "https://x.com/explore",
            category = "تقنية ومراجعات",
            rewardPoints = 130L,
            bonusViewsToUser = 175L,
            bonusFollowersToUser = 18L,
            watchDurationSeconds = 0,
            actionLabel = "لايك للثريد واستلام +130 نقطة"
        )
    )

    val paidBoostPackages = listOf(
        PaidBoostPackage(
            id = "pkg_yt_subs",
            title = "باقة 1,000 مشترك يوتيوب حقيقي",
            subtitle = "تزويد مشتركين حقيقيين مع تفعيل الجرس وتوصيل تدريجي لتحقيق شروط الربح",
            platform = SocialPlatform.YOUTUBE,
            goalType = GoalType.SUBSCRIBERS,
            targetQuantity = 1000L,
            pointsCost = 450L,
            priceDisplay = "450 نقطة (أو باقة VIP فورية)",
            protectionGuarantee = "حماية 100% من النقص والحظر • فلتر ضد البوتات"
        ),
        PaidBoostPackage(
            id = "pkg_yt_views",
            title = "باقة 10,000 مشاهدة يوتيوب عالية الاحتفاظ",
            subtitle = "مشاهدات حقيقية ترفع ساعات المشاهدة وتدفع الفيديو لتصدر الاقتراحات",
            platform = SocialPlatform.YOUTUBE,
            goalType = GoalType.VIEWS,
            targetQuantity = 10000L,
            pointsCost = 500L,
            priceDisplay = "500 نقطة (أو باقة VIP فورية)",
            protectionGuarantee = "متوافقة مع تحديثات خوارزمية يوتيوب 2026"
        ),
        PaidBoostPackage(
            id = "pkg_tt_likes",
            title = "باقة 5,000 لايك وتفاعل تيك توك",
            subtitle = "لايكات حقيقية متدرجة تدفع المقطع إلى صفحة For You خلال ساعات",
            platform = SocialPlatform.TIKTOK,
            goalType = GoalType.LIKES,
            targetQuantity = 5000L,
            pointsCost = 320L,
            priceDisplay = "320 نقطة (أو باقة VIP فورية)",
            protectionGuarantee = "درع حماية الحسابات من التقييد والسبام"
        ),
        PaidBoostPackage(
            id = "pkg_ig_followers",
            title = "باقة 2,500 متابع ولايكات ريلز إنستغرام",
            subtitle = "متابعون متفاعلون لحسابات صناع المحتوى والمتاجر مع تعزيز Explore",
            platform = SocialPlatform.INSTAGRAM,
            goalType = GoalType.FOLLOWERS,
            targetQuantity = 2500L,
            pointsCost = 380L,
            priceDisplay = "380 نقطة (أو باقة VIP فورية)",
            protectionGuarantee = "بدون كلمة مرور • حماية كاملة لحساب المشترك"
        ),
        PaidBoostPackage(
            id = "pkg_all_multi",
            title = "باقة الانتشار الشامل (مشاهدة + اشتراك + لايك)",
            subtitle = "حزمة متكاملة لدعم حساباتك على فيسبوك وسناب شات ومنصة إكس معاً",
            platform = SocialPlatform.SNAPCHAT,
            goalType = GoalType.VIEWS,
            targetQuantity = 15000L,
            pointsCost = 550L,
            priceDisplay = "550 نقطة (أو باقة VIP فورية)",
            protectionGuarantee = "فحص أمني مزدوج ضد الحسابات الوهمية"
        )
    )

    val appEssentials = listOf(
        AppEssentialSection(
            id = "ess_antibot",
            title = "1. نظام الحماية من البوتات والاختراق (Anti-Bot & Cyber Shield)",
            badge = "أمان سحابي نشط",
            summary = "يعمل تطبيق نمو بلس بدرع حماية متعدد الطبقات لمنع أي بوتات أو نقرات آلية أو محاولات اختراق.",
            bulletPoints = listOf(
                "اختبار التحقق البشري الذكي (Human Captcha Guard) لمنع السكربتات الآلية.",
                "تشفير كامل للبيانات عبر Google Sign-In وقواعد أمان Firebase Zero-Trust.",
                "عزل بيانات كل مشترك بحيث لا يمكن لأي طرف ثالث الوصول إلى حملاتك أو رصيدك."
            )
        ),
        AppEssentialSection(
            id = "ess_account_safety",
            title = "2. حماية حسابات المشتركين من الحظر أو النقص",
            badge = "ضمان الحسابات",
            summary = "صُممت خوارزمية التزويد لحماية قناتك على يوتيوب وحساباتك على منصات التواصل من أي تقييد.",
            bulletPoints = listOf(
                "لا يطلب التطبيق كلمة مرور قناتك أو حسابك أبداً؛ يتم التزويد عبر الرابط العام أو المعرف (@handle) فقط.",
                "نظام التوصيل التدريجي الطبيعي (Gradual Delivery) يمنع الارتفاع المفاجئ المشبوه في المشاهدات.",
                "فلترة مستمرة للمشتركين واللايكات لضمان تفاعل بشري حقيقي يتوافق مع سياسات يوتيوب وتيك توك."
            )
        ),
        AppEssentialSection(
            id = "ess_payment_rewards",
            title = "3. آلية الدفع مقابل الاشتراك واللايك والمشاهدة",
            badge = "نظام المكافآت والباقات",
            summary = "نظام عادل وشفاف يكافئك بالنقاط مقابل كل تفاعل حقيقي ويتيح لك شراء باقات التزويد الفوري.",
            bulletPoints = listOf(
                "اكسب نقاطاً فورية في محفظتك السحابية عند مشاهدة الفيديوهات، تسجيل اللايك، أو الاشتراك بالقنوات.",
                "استخدم رصيد نقاطك لشراء باقات المشتركين واللايكات والمشاهدات لأي منصة تواصل.",
                "سجل مالي واضح في Firestore يوثق كل عملية كسب أو صرف نقاط لحظة بلحظة."
            )
        ),
        AppEssentialSection(
            id = "ess_privacy_terms",
            title = "4. أساسيات التطبيق وسياسة الخصوصية والاستخدام",
            badge = "المعايير الرسمية",
            summary = "نلتزم بأعلى معايير الخصوصية وحماية حقوق صناع المحتوى العرب على جميع المنصات.",
            bulletPoints = listOf(
                "يُمنع الترويج لأي محتوى مخالف أو مضلل؛ جميع الحملات تخضع لفلتر الجودة الآمن.",
                "يحق للمستخدم حذف أي حملة أو قناة أو تذكرة دعم من حسابه السحابي في أي وقت.",
                "فريق الدعم الفني متاح على مدار الساعة عبر نظام التذاكر المباشر داخل التطبيق."
            )
        )
    )

    val viralOptimizationPresets = listOf(
        ViralOptimizationPreset(
            id = "opt_yt",
            platform = SocialPlatform.YOUTUBE,
            nicheTitle = "خوارزمية يوتيوب والفيديوهات القصيرة Shorts",
            bestPostingTime = "7:00 مساءً - 10:30 مساءً (بتوقيت الجمهور)",
            titleHookTemplate = "جرّبت [الموضوع] لمدة 30 يوماً.. النتيجة صدمتني! 🔥",
            viralHashtags = listOf(
                "#يوتيوب", "#مشاهدات_يوتيوب", "#شورتس", "#YouTubeShorts",
                "#صناع_المحتوى", "#زيادة_متابعين", "#ترند_العرب", "#تطوير_القناة"
            ),
            expectedEngagementLift = "+240% في معدل الاحتفاظ بالجمهور",
            checklistTips = listOf(
                "خطاف بصري وصوتي في أول 3 ثوانٍ لمنع التمرير السريع",
                "صورة مصغرة (Thumbnail) بتباين عالٍ مع 3 كلمات كحد أقصى",
                "تثبيت تعليق تفاعلي يحتوي على سؤال يدفع المشاهدين للرد",
                "ربط الفيديو القصير Shorts بفيديو طويل داخل القناة لمضاعفة المشتركين"
            )
        ),
        ViralOptimizationPreset(
            id = "opt_tt",
            platform = SocialPlatform.TIKTOK,
            nicheTitle = "محرك تصدر صفحة For You على تيك توك",
            bestPostingTime = "6:00 مساءً و 11:00 ليلاً",
            titleHookTemplate = "3 أخطاء تمنع وصول مقاطعك إلى المليون مشاهدة (الرقم 2 خطير!)",
            viralHashtags = listOf(
                "#تيك_توك", "#اكسبلور", "#مشاهدات", "#fyp",
                "#foryoupage", "#ترند", "#متابعين_تيك_توك", "#محتوى_عربي"
            ),
            expectedEngagementLift = "+310% في نسبة إكمال الفيديو",
            checklistTips = listOf(
                "استخدام مقطع صوتي صاعد في الترند بمستوى صوت 8% خلف صوتك",
                "إضافة نصوص سريعة على الشاشة تتغير كل ثانيتين لرفع وقت المشاهدة",
                "إنهاء الفيديو بحلقة متصلة (Seamless Loop) ليعيد المشاهد تشغيله تلقائياً",
                "الرد على أول 10 تعليقات بفيديو قصير لفتح موجات مشاهدات إضافية"
            )
        ),
        ViralOptimizationPreset(
            id = "opt_ig",
            platform = SocialPlatform.INSTAGRAM,
            nicheTitle = "خوارزمية ريلز إنستغرام والانتشار في Explore",
            bestPostingTime = "5:30 مساءً - 9:00 مساءً",
            titleHookTemplate = "احفظ هذا الريلز قبل أن تحتاجه: الدليل الكامل لـ [المجال] ✨",
            viralHashtags = listOf(
                "#انستغرام", "#ريلز", "#اكسبلور_فولو", "#ReelsInstagram",
                "#زيادة_متابعين_انستقرام", "#مشاهدات_ريلز", "#صناع_المحتوى_العرب"
            ),
            expectedEngagementLift = "+195% في مرات الحفظ والمشاركة (Saves & Shares)",
            checklistTips = listOf(
                "التركيز على المحتوى القابل للحفظ والمشاركة في الرسائل الخاصة DM",
                "تصميم غلاف ريلز متناسق مع شبكة الحساب لتحويل الزوار إلى متابعين",
                "كتابة وصف غني بالكلمات المفتاحية للبحث داخل إنستغرام (Instagram SEO)",
                "مشاركة الريلز في الستوري مع ملصق تصويت تفاعلي خلال أول ساعة"
            )
        ),
        ViralOptimizationPreset(
            id = "opt_all",
            platform = SocialPlatform.SNAPCHAT,
            nicheTitle = "النشر المتقاطع على سناب الأضواء وفيسبوك وإكس",
            bestPostingTime = "8:00 مساءً - 11:30 مساءً",
            titleHookTemplate = "السر الذي لا يخبرك به المشاهير للوصول إلى 100 ألف متابع بسرعة 🚀",
            viralHashtags = listOf(
                "#منصة_الأضواء", "#سناب_شات", "#فيسبوك_ريلز", "#منصة_إكس",
                "#تزويد_متابعين", "#نمو_بلس", "#انتشار_سريع"
            ),
            expectedEngagementLift = "+220% في الوصول العضوي المتعدد المنصات",
            checklistTips = listOf(
                "إزالة العلامة المائية قبل إعادة نشر الفيديو بين المنصات المختلفة",
                "تخصيص المقاس الطولي 9:16 بدقة 1080p ومعدل 60 إطاراً في الثانية",
                "توحيد اسم المستخدم (@handle) على كل المنصات لسهولة العثور عليك",
                "إطلاق حملة تزويد متزامنة في نمو بلس فور نشر المقطع بدقائق"
            )
        )
    )
}
