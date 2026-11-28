package com.example.data

import com.google.firebase.Timestamp
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

/**
 * Reactive in-memory fallback store used when the device/emulator does not have an active
 * Google Play Services account or when Credential Manager cannot complete OAuth sign-in.
 * Ensures all studio features (points wallet, campaigns, channels, public exchange, and support tickets)
 * work seamlessly end-to-end.
 */
object LocalStudioFallbackStore {

    const val LOCAL_STUDIO_USER_ID = "local_creator_studio"

    private val _walletFlow = MutableStateFlow(
        UserPointsWallet(
            id = LOCAL_STUDIO_USER_ID,
            userId = LOCAL_STUDIO_USER_ID,
            pointsBalance = 2500L,
            totalPointsEarned = 2500L,
            totalPointsSpent = 0L,
            videosWatchedCount = 3L,
            channelsFollowedCount = 2L,
            likesGivenCount = 4L,
            humanVerifiedCount = 2L,
            antiBotShieldActive = true,
            gradualDeliveryActive = true,
            accountLockActive = true,
            referralCode = "NOMO777PRO",
            referredByCode = "",
            referralsCount = 1L,
            createdAt = Timestamp.now(),
            updatedAt = Timestamp.now()
        )
    )

    private val _channelsFlow = MutableStateFlow(
        listOf(
            SocialChannel(
                id = "local_ch_yt",
                userId = LOCAL_STUDIO_USER_ID,
                platform = SocialPlatform.YOUTUBE.name,
                channelName = "قناتي الرسمية على يوتيوب",
                handleOrUrl = "https://youtube.com/@arab_creator_pro",
                followersCount = 4250L,
                totalViewsCount = 128400L,
                targetFollowers = 10000L,
                niche = "تقنية ومراجعات",
                optimizationScore = 91L,
                createdAt = Timestamp.now(),
                updatedAt = Timestamp.now()
            ),
            SocialChannel(
                id = "local_ch_tt",
                userId = LOCAL_STUDIO_USER_ID,
                platform = SocialPlatform.TIKTOK.name,
                channelName = "حساب تيك توك الإبداعي",
                handleOrUrl = "https://tiktok.com/@arab_creator_pro",
                followersCount = 18900L,
                totalViewsCount = 540000L,
                targetFollowers = 50000L,
                niche = "ترفيه وكوميديا",
                optimizationScore = 88L,
                createdAt = Timestamp.now(),
                updatedAt = Timestamp.now()
            ),
            SocialChannel(
                id = "local_ch_ig",
                userId = LOCAL_STUDIO_USER_ID,
                platform = SocialPlatform.INSTAGRAM.name,
                channelName = "صفحة ريلز إنستغرام",
                handleOrUrl = "https://instagram.com/arab_creator_pro",
                followersCount = 9600L,
                totalViewsCount = 215000L,
                targetFollowers = 25000L,
                niche = "فلوجات وسفر",
                optimizationScore = 86L,
                createdAt = Timestamp.now(),
                updatedAt = Timestamp.now()
            )
        )
    )

    private val _campaignsFlow = MutableStateFlow(
        listOf(
            GrowthCampaign(
                id = "local_camp_1",
                userId = LOCAL_STUDIO_USER_ID,
                platform = SocialPlatform.YOUTUBE.name,
                goalType = GoalType.VIEWS.name,
                title = "تزويد مشاهدات فيديو: أفضل 5 أدوات لصناع المحتوى 2026",
                targetUrl = "https://youtube.com/watch?v=dQw4w9WgXcQ",
                category = "تقنية ومراجعات",
                targetCount = 10000L,
                currentCount = 6450L,
                boostPointsAllocated = 950L,
                status = CampaignStatus.ACTIVE.name,
                hashtags = "#يوتيوب #مشاهدات_يوتيوب #صناع_المحتوى #ترند",
                createdAt = Timestamp.now(),
                updatedAt = Timestamp.now()
            ),
            GrowthCampaign(
                id = "local_camp_2",
                userId = LOCAL_STUDIO_USER_ID,
                platform = SocialPlatform.TIKTOK.name,
                goalType = GoalType.FOLLOWERS.name,
                title = "حملة تزويد متابعين تيك توك وتصدر صفحة For You",
                targetUrl = "https://tiktok.com/@arab_creator_pro",
                category = "ترفيه وكوميديا",
                targetCount = 5000L,
                currentCount = 3120L,
                boostPointsAllocated = 720L,
                status = CampaignStatus.ACTIVE.name,
                hashtags = "#تيك_توك #اكسبلور #fyp #متابعين",
                createdAt = Timestamp.now(),
                updatedAt = Timestamp.now()
            ),
            GrowthCampaign(
                id = "local_camp_3",
                userId = LOCAL_STUDIO_USER_ID,
                platform = SocialPlatform.INSTAGRAM.name,
                goalType = GoalType.LIKES.name,
                title = "رفع لايكات ومشاهدات ريلز إنستغرام التفاعلي إلى 25 ألف",
                targetUrl = "https://instagram.com/reel/C9xGrowth",
                category = "فلوجات وسفر",
                targetCount = 25000L,
                currentCount = 14800L,
                boostPointsAllocated = 1100L,
                status = CampaignStatus.ACTIVE.name,
                hashtags = "#انستغرام #ريلز #اكسبلور_فولو #مشاهدات",
                createdAt = Timestamp.now(),
                updatedAt = Timestamp.now()
            )
        )
    )

    private val _publicCampaignsFlow = MutableStateFlow(
        listOf(
            PublicCampaign(
                id = "pub_camp_yt_1",
                ownerId = "creator_ahmed_99",
                ownerName = "أحمد للتقنية • Tech Studio",
                platform = SocialPlatform.YOUTUBE.name,
                taskType = EarnTaskType.WATCH_VIDEO.name,
                title = "مراجعة أقوى إضافات الذكاء الاصطناعي لصناع المحتوى على يوتيوب",
                targetUrl = "https://www.youtube.com/watch?v=M7lc1UVf-VE",
                rewardPoints = 180L,
                targetCount = 500L,
                currentCount = 318L,
                status = CampaignStatus.ACTIVE.name,
                createdAt = Timestamp.now(),
                updatedAt = Timestamp.now()
            ),
            PublicCampaign(
                id = "pub_camp_tt_2",
                ownerId = "creator_sara_vlogs",
                ownerName = "سارة فلوجز • Sara Vlogs",
                platform = SocialPlatform.TIKTOK.name,
                taskType = EarnTaskType.FOLLOW_CHANNEL.name,
                title = "متابعة حساب تيك توك اليومي لنصائح التصوير والمونتاج السريع",
                targetUrl = "https://www.tiktok.com/@tiktok",
                rewardPoints = 210L,
                targetCount = 300L,
                currentCount = 194L,
                status = CampaignStatus.ACTIVE.name,
                createdAt = Timestamp.now(),
                updatedAt = Timestamp.now()
            ),
            PublicCampaign(
                id = "pub_camp_ig_3",
                ownerId = "creator_omar_design",
                ownerName = "عمر ديزاين • Omar Creative",
                platform = SocialPlatform.INSTAGRAM.name,
                taskType = EarnTaskType.LIKE_CONTENT.name,
                title = "لايك وتفاعل على ريلز إنستغرام: كيف تضاعف وصولك في 7 أيام",
                targetUrl = "https://www.instagram.com/instagram/",
                rewardPoints = 145L,
                targetCount = 1000L,
                currentCount = 742L,
                status = CampaignStatus.ACTIVE.name,
                createdAt = Timestamp.now(),
                updatedAt = Timestamp.now()
            )
        )
    )

    private val _boostLogsFlow = MutableStateFlow(
        listOf(
            BoostActionLog(
                id = "local_log_1",
                userId = LOCAL_STUDIO_USER_ID,
                platform = SocialPlatform.YOUTUBE.name,
                actionTitle = "تفعيل حزمة الانطلاق الذهبية مع درع حماية المشتركين",
                pointsDelta = 1000L,
                viewsGained = 2450L,
                followersGained = 310L,
                createdAt = Timestamp.now()
            )
        )
    )

    private val _supportTicketsFlow = MutableStateFlow<List<SupportTicket>>(emptyList())
    private val _completedTaskIdsFlow = MutableStateFlow<Set<String>>(emptySet())

    fun observeWallet(): Flow<UserPointsWallet> = _walletFlow.asStateFlow()
    fun observeCampaigns(): Flow<List<GrowthCampaign>> = _campaignsFlow.asStateFlow()
    fun observeChannels(): Flow<List<SocialChannel>> = _channelsFlow.asStateFlow()
    fun observeBoostLogs(): Flow<List<BoostActionLog>> = _boostLogsFlow.asStateFlow()
    fun observeSupportTickets(): Flow<List<SupportTicket>> = _supportTicketsFlow.asStateFlow()
    fun observePublicCampaigns(): Flow<List<PublicCampaign>> = _publicCampaignsFlow.asStateFlow()
    fun observeCompletedTaskIds(): Flow<Set<String>> = _completedTaskIdsFlow.asStateFlow()

    fun getWallet(): UserPointsWallet = _walletFlow.value

    fun earnPointsByWatchingVideo(
        platform: SocialPlatform,
        videoTitle: String,
        rewardPoints: Long,
        bonusViewsGained: Long
    ): Result<Long> {
        val boundedReward = rewardPoints.coerceIn(1L, 50_000L)
        val current = _walletFlow.value
        val newBalance = (current.pointsBalance + boundedReward).coerceIn(0L, 100_000_000L)
        _walletFlow.value = current.copy(
            pointsBalance = newBalance,
            totalPointsEarned = (current.totalPointsEarned + boundedReward).coerceIn(0L, 100_000_000L),
            videosWatchedCount = current.videosWatchedCount + 1L,
            updatedAt = Timestamp.now()
        )
        prependLog(
            platform = platform,
            actionTitle = "مكافأة مشاهدة فيديو: ${videoTitle.trim().take(80)}",
            pointsDelta = boundedReward,
            viewsGained = bonusViewsGained.coerceIn(0L, 1_000_000L),
            followersGained = 12L
        )
        return Result.success(newBalance)
    }

    fun earnPointsByFollowingChannel(
        platform: SocialPlatform,
        channelName: String,
        rewardPoints: Long,
        bonusFollowersGained: Long
    ): Result<Long> {
        val boundedReward = rewardPoints.coerceIn(1L, 50_000L)
        val current = _walletFlow.value
        val newBalance = (current.pointsBalance + boundedReward).coerceIn(0L, 100_000_000L)
        _walletFlow.value = current.copy(
            pointsBalance = newBalance,
            totalPointsEarned = (current.totalPointsEarned + boundedReward).coerceIn(0L, 100_000_000L),
            channelsFollowedCount = current.channelsFollowedCount + 1L,
            updatedAt = Timestamp.now()
        )
        prependLog(
            platform = platform,
            actionTitle = "مكافأة اشتراك ومتابعة: ${channelName.trim().take(80)}",
            pointsDelta = boundedReward,
            viewsGained = 140L,
            followersGained = bonusFollowersGained.coerceIn(0L, 1_000_000L)
        )
        return Result.success(newBalance)
    }

    fun earnPointsByLikingContent(
        platform: SocialPlatform,
        contentTitle: String,
        rewardPoints: Long,
        bonusViewsGained: Long
    ): Result<Long> {
        val boundedReward = rewardPoints.coerceIn(1L, 50_000L)
        val current = _walletFlow.value
        val newBalance = (current.pointsBalance + boundedReward).coerceIn(0L, 100_000_000L)
        _walletFlow.value = current.copy(
            pointsBalance = newBalance,
            totalPointsEarned = (current.totalPointsEarned + boundedReward).coerceIn(0L, 100_000_000L),
            likesGivenCount = current.likesGivenCount + 1L,
            updatedAt = Timestamp.now()
        )
        prependLog(
            platform = platform,
            actionTitle = "مكافأة لايك وتفاعل: ${contentTitle.trim().take(80)}",
            pointsDelta = boundedReward,
            viewsGained = bonusViewsGained.coerceIn(0L, 1_000_000L),
            followersGained = 18L
        )
        return Result.success(newBalance)
    }

    fun completeHumanAntiBotVerification(rewardPoints: Long): Result<Long> {
        val boundedReward = rewardPoints.coerceIn(1L, 10_000L)
        val current = _walletFlow.value
        val newBalance = (current.pointsBalance + boundedReward).coerceIn(0L, 100_000_000L)
        _walletFlow.value = current.copy(
            pointsBalance = newBalance,
            totalPointsEarned = (current.totalPointsEarned + boundedReward).coerceIn(0L, 100_000_000L),
            humanVerifiedCount = current.humanVerifiedCount + 1L,
            antiBotShieldActive = true,
            updatedAt = Timestamp.now()
        )
        prependLog(
            platform = SocialPlatform.YOUTUBE,
            actionTitle = "اجتياز فحص الحماية من البوتات وتأمين الحساب",
            pointsDelta = boundedReward,
            viewsGained = 90L,
            followersGained = 10L
        )
        return Result.success(newBalance)
    }

    fun updateAccountProtectionSettings(
        antiBotShieldActive: Boolean,
        gradualDeliveryActive: Boolean,
        accountLockActive: Boolean
    ): Result<Unit> {
        _walletFlow.value = _walletFlow.value.copy(
            antiBotShieldActive = antiBotShieldActive,
            gradualDeliveryActive = gradualDeliveryActive,
            accountLockActive = accountLockActive,
            updatedAt = Timestamp.now()
        )
        return Result.success(Unit)
    }

    fun spendPointsFromWallet(pointsToSpend: Long): Result<Long> {
        val cost = pointsToSpend.coerceIn(1L, 50_000L)
        val current = _walletFlow.value
        if (current.pointsBalance < cost) {
            return Result.failure(
                IllegalArgumentException(
                    "رصيد النقاط الحالي (${current.pointsBalance} نقطة) أقل من تكلفة الباقة ($cost نقطة). اكسب نقاطاً من تبويب كسب النقاط!"
                )
            )
        }
        val newBalance = (current.pointsBalance - cost).coerceIn(0L, 100_000_000L)
        _walletFlow.value = current.copy(
            pointsBalance = newBalance,
            totalPointsSpent = current.totalPointsSpent + cost,
            updatedAt = Timestamp.now()
        )
        return Result.success(newBalance)
    }

    fun submitSupportTicket(
        category: String,
        subject: String,
        message: String,
        contactInfo: String
    ): Result<Unit> {
        val cleanSubject = subject.trim().take(120)
        val cleanMessage = message.trim().take(600)
        if (cleanSubject.length < 2) {
            return Result.failure(IllegalArgumentException("عنوان الرسالة يجب أن يكون حرفين على الأقل."))
        }
        if (cleanMessage.length < 4) {
            return Result.failure(IllegalArgumentException("تفاصيل الرسالة يجب أن تكون 4 أحرف على الأقل."))
        }
        val ticket = SupportTicket(
            id = "ticket_${UUID.randomUUID().toString().take(8)}",
            userId = LOCAL_STUDIO_USER_ID,
            category = category.trim().ifBlank { "حماية حسابات المشتركين" }.take(60),
            subject = cleanSubject,
            message = cleanMessage,
            contactInfo = contactInfo.trim().ifBlank { "حساب استوديو نمو بلس" }.take(120),
            status = "OPEN",
            createdAt = Timestamp.now()
        )
        _supportTicketsFlow.value = listOf(ticket) + _supportTicketsFlow.value
        return Result.success(Unit)
    }

    fun deleteSupportTicket(ticketId: String): Result<Unit> {
        _supportTicketsFlow.value = _supportTicketsFlow.value.filterNot { it.id == ticketId }
        return Result.success(Unit)
    }

    fun createCampaign(
        platform: SocialPlatform,
        goalType: GoalType,
        title: String,
        targetUrl: String,
        category: String,
        targetCount: Long,
        initialPointsAllocated: Long,
        hashtags: String?
    ): Result<Unit> {
        val cleanTitle = title.trim().take(120)
        val cleanUrl = targetUrl.trim().take(300)
        if (cleanTitle.length < 2) {
            return Result.failure(IllegalArgumentException("عنوان الحملة يجب أن يكون حرفين على الأقل."))
        }
        if (cleanUrl.length < 3) {
            return Result.failure(IllegalArgumentException("رابط الفيديو أو المعرف يجب أن يكون 3 أحرف على الأقل."))
        }
        val id = "camp_${UUID.randomUUID().toString().take(8)}"
        val campaign = GrowthCampaign(
            id = id,
            userId = LOCAL_STUDIO_USER_ID,
            platform = platform.name,
            goalType = goalType.name,
            title = cleanTitle,
            targetUrl = cleanUrl,
            category = category.trim().ifBlank { "تقنية ومراجعات" }.take(60),
            targetCount = targetCount.coerceIn(10L, 1_000_000L),
            currentCount = 0L,
            boostPointsAllocated = initialPointsAllocated.coerceIn(0L, 1_000_000L),
            status = CampaignStatus.ACTIVE.name,
            hashtags = hashtags?.trim()?.take(300)?.takeIf { it.isNotEmpty() },
            createdAt = Timestamp.now(),
            updatedAt = Timestamp.now()
        )
        _campaignsFlow.value = listOf(campaign) + _campaignsFlow.value

        val taskType = when (goalType) {
            GoalType.VIEWS, GoalType.WATCH_TIME -> EarnTaskType.WATCH_VIDEO
            GoalType.SUBSCRIBERS, GoalType.FOLLOWERS -> EarnTaskType.FOLLOW_CHANNEL
            GoalType.LIKES -> EarnTaskType.LIKE_CONTENT
        }
        val rewardPerAction = when (taskType) {
            EarnTaskType.WATCH_VIDEO -> 150L
            EarnTaskType.FOLLOW_CHANNEL -> 200L
            EarnTaskType.LIKE_CONTENT -> 135L
        }
        val pub = PublicCampaign(
            id = id,
            ownerId = LOCAL_STUDIO_USER_ID,
            ownerName = "استوديو نمو بلس",
            platform = platform.name,
            taskType = taskType.name,
            title = cleanTitle,
            targetUrl = cleanUrl,
            rewardPoints = rewardPerAction,
            targetCount = targetCount.coerceIn(10L, 1_000_000L),
            currentCount = 0L,
            status = CampaignStatus.ACTIVE.name,
            createdAt = Timestamp.now(),
            updatedAt = Timestamp.now()
        )
        _publicCampaignsFlow.value = listOf(pub) + _publicCampaignsFlow.value

        prependLog(
            platform = platform,
            actionTitle = "إطلاق حملة محمية: ${cleanTitle.take(80)}",
            pointsDelta = 50L,
            viewsGained = 85L,
            followersGained = 15L
        )
        return Result.success(Unit)
    }

    fun boostCampaignProgress(
        campaign: GrowthCampaign,
        addedCount: Long,
        pointsAdded: Long
    ): Result<Unit> {
        val nextCount = (campaign.currentCount + addedCount.coerceAtLeast(1L)).coerceIn(0L, 1_000_000L)
        val nextStatus = if (nextCount >= campaign.targetCount) {
            CampaignStatus.COMPLETED.name
        } else {
            CampaignStatus.ACTIVE.name
        }
        _campaignsFlow.value = _campaignsFlow.value.map {
            if (it.id == campaign.id) {
                it.copy(
                    currentCount = nextCount,
                    boostPointsAllocated = (it.boostPointsAllocated + pointsAdded).coerceIn(0L, 1_000_000L),
                    status = nextStatus,
                    updatedAt = Timestamp.now()
                )
            } else {
                it
            }
        }
        prependLog(
            platform = campaign.platformEnum,
            actionTitle = "دفعة تزويد لحملة: ${campaign.title.take(75)}",
            pointsDelta = -pointsAdded.coerceIn(0L, 100_000L),
            viewsGained = addedCount.coerceAtLeast(1L),
            followersGained = addedCount.coerceAtLeast(1L)
        )
        return Result.success(Unit)
    }

    fun toggleCampaignPause(campaign: GrowthCampaign): Result<Unit> {
        val nextStatus = if (campaign.status == CampaignStatus.PAUSED.name) {
            CampaignStatus.ACTIVE.name
        } else {
            CampaignStatus.PAUSED.name
        }
        _campaignsFlow.value = _campaignsFlow.value.map {
            if (it.id == campaign.id) it.copy(status = nextStatus, updatedAt = Timestamp.now()) else it
        }
        return Result.success(Unit)
    }

    fun deleteCampaign(campaignId: String): Result<Unit> {
        _campaignsFlow.value = _campaignsFlow.value.filterNot { it.id == campaignId }
        return Result.success(Unit)
    }

    fun addChannel(
        platform: SocialPlatform,
        channelName: String,
        handleOrUrl: String,
        followersCount: Long,
        totalViewsCount: Long,
        targetFollowers: Long,
        niche: String,
        optimizationScore: Long
    ): Result<Unit> {
        val cleanName = channelName.trim().take(100)
        val cleanHandle = handleOrUrl.trim().take(300)
        if (cleanName.length < 2) {
            return Result.failure(IllegalArgumentException("اسم القناة أو الحساب يجب أن يكون حرفين على الأقل."))
        }
        if (cleanHandle.length < 2) {
            return Result.failure(IllegalArgumentException("معرف الحساب أو الرابط يجب أن يكون حرفين على الأقل."))
        }
        val ch = SocialChannel(
            id = "ch_${UUID.randomUUID().toString().take(8)}",
            userId = LOCAL_STUDIO_USER_ID,
            platform = platform.name,
            channelName = cleanName,
            handleOrUrl = cleanHandle,
            followersCount = followersCount.coerceIn(0L, 100_000_000L),
            totalViewsCount = totalViewsCount.coerceIn(0L, 1_000_000_000L),
            targetFollowers = targetFollowers.coerceIn(10L, 100_000_000L),
            niche = niche.trim().ifBlank { "صناعة محتوى" }.take(60),
            optimizationScore = optimizationScore.coerceIn(0L, 100L),
            createdAt = Timestamp.now(),
            updatedAt = Timestamp.now()
        )
        _channelsFlow.value = listOf(ch) + _channelsFlow.value
        return Result.success(Unit)
    }

    fun boostChannelMetrics(
        channel: SocialChannel,
        addedFollowers: Long,
        addedViews: Long
    ): Result<Unit> {
        _channelsFlow.value = _channelsFlow.value.map {
            if (it.id == channel.id) {
                it.copy(
                    followersCount = (it.followersCount + addedFollowers.coerceAtLeast(1L)).coerceIn(0L, 100_000_000L),
                    totalViewsCount = (it.totalViewsCount + addedViews.coerceAtLeast(1L)).coerceIn(0L, 1_000_000_000L),
                    optimizationScore = (it.optimizationScore + 3L).coerceIn(0L, 100L),
                    updatedAt = Timestamp.now()
                )
            } else {
                it
            }
        }
        prependLog(
            platform = channel.platformEnum,
            actionTitle = "ترقية وتزويد قناة: ${channel.channelName.take(80)}",
            pointsDelta = -100L,
            viewsGained = addedViews,
            followersGained = addedFollowers
        )
        return Result.success(Unit)
    }

    fun deleteChannel(channelId: String): Result<Unit> {
        _channelsFlow.value = _channelsFlow.value.filterNot { it.id == channelId }
        return Result.success(Unit)
    }

    fun seedStarterKit(): Result<Unit> {
        val current = _walletFlow.value
        if (current.pointsBalance < 2500L) {
            _walletFlow.value = current.copy(
                pointsBalance = 2500L,
                totalPointsEarned = maxOf(current.totalPointsEarned, 2500L),
                updatedAt = Timestamp.now()
            )
        }
        return Result.success(Unit)
    }

    fun completePublicCampaignTask(campaign: PublicCampaign): Result<Long> {
        if (_completedTaskIdsFlow.value.contains(campaign.id)) {
            return Result.failure(IllegalStateException("لقد أكملت هذه المهمة مسبقاً ولا يمكن تكرار كسب النقاط عليها."))
        }
        _completedTaskIdsFlow.value = _completedTaskIdsFlow.value + campaign.id
        _publicCampaignsFlow.value = _publicCampaignsFlow.value.map {
            if (it.id == campaign.id) {
                val nextCount = it.currentCount + 1L
                val nextStatus = if (nextCount >= it.targetCount) CampaignStatus.COMPLETED.name else CampaignStatus.ACTIVE.name
                it.copy(currentCount = nextCount, status = nextStatus, updatedAt = Timestamp.now())
            } else {
                it
            }
        }
        val reward = campaign.rewardPoints.coerceIn(1L, 5000L)
        val current = _walletFlow.value
        val newBalance = (current.pointsBalance + reward).coerceIn(0L, 100_000_000L)
        _walletFlow.value = current.copy(
            pointsBalance = newBalance,
            totalPointsEarned = (current.totalPointsEarned + reward).coerceIn(0L, 100_000_000L),
            videosWatchedCount = current.videosWatchedCount + if (campaign.taskTypeEnum == EarnTaskType.WATCH_VIDEO) 1L else 0L,
            channelsFollowedCount = current.channelsFollowedCount + if (campaign.taskTypeEnum == EarnTaskType.FOLLOW_CHANNEL) 1L else 0L,
            likesGivenCount = current.likesGivenCount + if (campaign.taskTypeEnum == EarnTaskType.LIKE_CONTENT) 1L else 0L,
            updatedAt = Timestamp.now()
        )
        prependLog(
            platform = campaign.platformEnum,
            actionTitle = "تفاعل حقيقي (+1): ${campaign.title.take(75)}",
            pointsDelta = reward,
            viewsGained = if (campaign.taskTypeEnum == EarnTaskType.WATCH_VIDEO) 1L else 0L,
            followersGained = if (campaign.taskTypeEnum == EarnTaskType.FOLLOW_CHANNEL) 1L else 0L
        )
        return Result.success(newBalance)
    }

    fun redeemReferralCode(rawCode: String): Result<Long> {
        val cleanCode = rawCode.trim().uppercase()
        if (cleanCode.length !in 4..24) {
            return Result.failure(IllegalArgumentException("كود الدعوة غير صالح."))
        }
        val current = _walletFlow.value
        if (current.referredByCode.isNotBlank()) {
            return Result.failure(IllegalStateException("لقد استخدمت كود دعوة مسبقاً (${current.referredByCode})."))
        }
        if (cleanCode == current.referralCode) {
            return Result.failure(IllegalArgumentException("لا يمكنك استخدام كود الدعوة الخاص بك."))
        }
        val bonus = 300L
        val newBalance = (current.pointsBalance + bonus).coerceIn(0L, 100_000_000L)
        _walletFlow.value = current.copy(
            pointsBalance = newBalance,
            totalPointsEarned = current.totalPointsEarned + bonus,
            referredByCode = cleanCode,
            updatedAt = Timestamp.now()
        )
        prependLog(
            platform = SocialPlatform.YOUTUBE,
            actionTitle = "مكافأة تفعيل كود دعوة صديق ($cleanCode)",
            pointsDelta = bonus,
            viewsGained = 0L,
            followersGained = 0L
        )
        return Result.success(newBalance)
    }

    private fun prependLog(
        platform: SocialPlatform,
        actionTitle: String,
        pointsDelta: Long,
        viewsGained: Long,
        followersGained: Long
    ) {
        val log = BoostActionLog(
            id = "log_${UUID.randomUUID().toString().take(8)}",
            userId = LOCAL_STUDIO_USER_ID,
            platform = platform.name,
            actionTitle = actionTitle,
            pointsDelta = pointsDelta,
            viewsGained = viewsGained,
            followersGained = followersGained,
            createdAt = Timestamp.now()
        )
        _boostLogsFlow.value = listOf(log) + _boostLogsFlow.value
    }
}
