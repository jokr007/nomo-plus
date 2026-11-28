package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CommunityBoostMission
import com.example.data.EarnTaskType
import com.example.data.GrowthRepository
import com.example.data.PaidBoostPackage
import com.example.data.PublicCampaign
import com.example.data.SocialPlatform
import com.example.data.SupportTicket
import com.example.data.UserPointsWallet
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel dedicated to reading and writing user point balances, paid rewards (watch, subscribe/follow, like),
 * anti-bot human verification shield, subscriber account protection settings, and support tickets in Firestore.
 */
class UserPointsViewModel(
    private val repository: GrowthRepository,
    private val currentUserId: String
) : ViewModel() {

    val walletState: StateFlow<UiState<UserPointsWallet>> =
        repository.observeUserPointsWallet(currentUserId)
            .map<UserPointsWallet, UiState<UserPointsWallet>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing user points wallet", rootError)
                emit(UiState.Error(rootError.localizedMessage ?: "تعذر تحميل رصيد النقاط"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val supportTicketsState: StateFlow<UiState<List<SupportTicket>>> =
        repository.observeSupportTickets(currentUserId)
            .map<List<SupportTicket>, UiState<List<SupportTicket>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing support tickets", rootError)
                emit(UiState.Error(rootError.localizedMessage ?: "تعذر تحميل تذاكر الدعم"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val publicCampaignsState: StateFlow<UiState<List<PublicCampaign>>> =
        repository.observePublicCampaigns()
            .map<List<PublicCampaign>, UiState<List<PublicCampaign>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing public campaigns", rootError)
                emit(UiState.Error(rootError.localizedMessage ?: "تعذر تحميل سوق الحملات العام"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val persistedCompletedTaskIds: StateFlow<Set<String>> =
        repository.observeCompletedTaskIds(currentUserId)
            .catch { error ->
                if (error is CancellationException) throw error
                Log.w(TAG, "Error observing completed tasks", error)
                emit(emptySet())
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = emptySet()
            )

    private val _activeYouTubeCampaign = MutableStateFlow<PublicCampaign?>(null)
    val activeYouTubeCampaign: StateFlow<PublicCampaign?> = _activeYouTubeCampaign.asStateFlow()

    private val _youtubeWatchSecondsRemaining = MutableStateFlow(0)
    val youtubeWatchSecondsRemaining: StateFlow<Int> = _youtubeWatchSecondsRemaining.asStateFlow()

    private var youtubeTimerJob: Job? = null

    private val _selectedTaskTypeFilter = MutableStateFlow<EarnTaskType?>(null)
    val selectedTaskTypeFilter: StateFlow<EarnTaskType?> = _selectedTaskTypeFilter.asStateFlow()

    private val _completedMissionIds = MutableStateFlow<Set<String>>(emptySet())
    val completedMissionIds: StateFlow<Set<String>> = _completedMissionIds.asStateFlow()

    private val _activeWatchMissionId = MutableStateFlow<String?>(null)
    val activeWatchMissionId: StateFlow<String?> = _activeWatchMissionId.asStateFlow()

    private val _watchSecondsRemaining = MutableStateFlow(0)
    val watchSecondsRemaining: StateFlow<Int> = _watchSecondsRemaining.asStateFlow()

    private val _isProcessingPoints = MutableStateFlow(false)
    val isProcessingPoints: StateFlow<Boolean> = _isProcessingPoints.asStateFlow()

    private val _pointsFeedbackMessage = MutableStateFlow<String?>(null)
    val pointsFeedbackMessage: StateFlow<String?> = _pointsFeedbackMessage.asStateFlow()

    // Anti-Bot rate-limiting counter: triggers human verification prompt after 4 rapid consecutive actions
    private var consecutiveActionsSinceVerification = 0
    private val _requiresHumanVerification = MutableStateFlow(false)
    val requiresHumanVerification: StateFlow<Boolean> = _requiresHumanVerification.asStateFlow()

    private var watchTimerJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureUserPointsWalletInitialized()
        }
    }

    fun setTaskTypeFilter(taskType: EarnTaskType?) {
        _selectedTaskTypeFilter.value = taskType
    }

    fun clearFeedbackMessage() {
        _pointsFeedbackMessage.value = null
    }

    fun triggerAntiBotChallengeModal() {
        _requiresHumanVerification.value = true
    }

    fun dismissAntiBotChallengeModal() {
        _requiresHumanVerification.value = false
    }

    private fun checkAntiBotGuardBeforeEarn(): Boolean {
        consecutiveActionsSinceVerification++
        if (consecutiveActionsSinceVerification >= 5) {
            _requiresHumanVerification.value = true
            _pointsFeedbackMessage.value =
                "درع الحماية من البوتات: يرجى تأكيد التحقق البشري السريع للاستمرار وكسب +120 نقطة إضافية!"
            return false
        }
        return true
    }

    fun completeHumanVerificationChallenge() {
        viewModelScope.launch {
            _isProcessingPoints.value = true
            val result = repository.completeHumanAntiBotVerification(rewardPoints = 120L)
            _isProcessingPoints.value = false
            result.onSuccess { newBalance ->
                consecutiveActionsSinceVerification = 0
                _requiresHumanVerification.value = false
                _pointsFeedbackMessage.value =
                    "تم التحقق البشري وتأمين حسابك ضد البوتات! حصلت على +120 نقطة مكافأة أمان (الرصيد: $newBalance)"
            }.onFailure { err ->
                _pointsFeedbackMessage.value =
                    err.localizedMessage ?: "تعذر إتمام التحقق البشري"
            }
        }
    }

    fun updateProtectionSettings(
        antiBotShieldActive: Boolean,
        gradualDeliveryActive: Boolean,
        accountLockActive: Boolean
    ) {
        viewModelScope.launch {
            repository.updateAccountProtectionSettings(
                antiBotShieldActive = antiBotShieldActive,
                gradualDeliveryActive = gradualDeliveryActive,
                accountLockActive = accountLockActive
            ).onSuccess {
                _pointsFeedbackMessage.value = "تم تحديث إعدادات درع حماية حسابات المشتركين في السحابة!"
            }.onFailure { err ->
                _pointsFeedbackMessage.value = err.localizedMessage ?: "تعذر حفظ إعدادات الحماية"
            }
        }
    }

    fun startWatchingVideoMission(mission: CommunityBoostMission) {
        if (!checkAntiBotGuardBeforeEarn()) return
        if (_activeWatchMissionId.value == mission.id) return
        watchTimerJob?.cancel()
        val duration = mission.watchDurationSeconds.coerceIn(2, 15)
        _activeWatchMissionId.value = mission.id
        _watchSecondsRemaining.value = duration

        watchTimerJob = viewModelScope.launch {
            for (remaining in duration downTo 1) {
                _watchSecondsRemaining.value = remaining
                delay(1000L)
            }
            _watchSecondsRemaining.value = 0
            _activeWatchMissionId.value = null
            earnPointsByWatchingVideo(
                platform = mission.platform,
                videoTitle = "${mission.creatorName} - ${mission.contentTitle}",
                rewardPoints = mission.rewardPoints,
                bonusViewsGained = mission.bonusViewsToUser,
                missionId = mission.id,
                bypassRateCheck = true
            )
        }
    }

    fun earnPointsByWatchingVideo(
        platform: SocialPlatform,
        videoTitle: String,
        rewardPoints: Long,
        bonusViewsGained: Long = 240L,
        missionId: String? = null,
        bypassRateCheck: Boolean = false
    ) {
        if (!bypassRateCheck && !checkAntiBotGuardBeforeEarn()) return
        viewModelScope.launch {
            _isProcessingPoints.value = true
            val result = repository.earnPointsByWatchingVideo(
                platform = platform,
                videoTitle = videoTitle,
                rewardPoints = rewardPoints,
                bonusViewsGained = bonusViewsGained
            )
            _isProcessingPoints.value = false
            result.onSuccess { newBalance ->
                if (missionId != null) {
                    _completedMissionIds.value = _completedMissionIds.value + missionId
                }
                _pointsFeedbackMessage.value =
                    "تم الدفع مقابل المشاهدة! كسبت +$rewardPoints نقطة (رصيدك: $newBalance نقطة)"
            }.onFailure { err ->
                _pointsFeedbackMessage.value =
                    err.localizedMessage ?: "تعذر تحديث رصيد النقاط بعد المشاهدة"
            }
        }
    }

    fun earnPointsByFollowingChannel(
        platform: SocialPlatform,
        channelName: String,
        rewardPoints: Long,
        bonusFollowersGained: Long = 35L,
        missionId: String? = null
    ) {
        if (!checkAntiBotGuardBeforeEarn()) return
        viewModelScope.launch {
            _isProcessingPoints.value = true
            val result = repository.earnPointsByFollowingChannel(
                platform = platform,
                channelName = channelName,
                rewardPoints = rewardPoints,
                bonusFollowersGained = bonusFollowersGained
            )
            _isProcessingPoints.value = false
            result.onSuccess { newBalance ->
                if (missionId != null) {
                    _completedMissionIds.value = _completedMissionIds.value + missionId
                }
                _pointsFeedbackMessage.value =
                    "تم الدفع مقابل الاشتراك بالقناة ($channelName)! كسبت +$rewardPoints نقطة (رصيدك: $newBalance نقطة)"
            }.onFailure { err ->
                _pointsFeedbackMessage.value =
                    err.localizedMessage ?: "تعذر تحديث رصيد النقاط بعد الاشتراك"
            }
        }
    }

    fun earnPointsByLikingContent(
        platform: SocialPlatform,
        contentTitle: String,
        rewardPoints: Long,
        bonusViewsGained: Long = 180L,
        missionId: String? = null
    ) {
        if (!checkAntiBotGuardBeforeEarn()) return
        viewModelScope.launch {
            _isProcessingPoints.value = true
            val result = repository.earnPointsByLikingContent(
                platform = platform,
                contentTitle = contentTitle,
                rewardPoints = rewardPoints,
                bonusViewsGained = bonusViewsGained
            )
            _isProcessingPoints.value = false
            result.onSuccess { newBalance ->
                if (missionId != null) {
                    _completedMissionIds.value = _completedMissionIds.value + missionId
                }
                _pointsFeedbackMessage.value =
                    "تم الدفع مقابل اللايك والتفاعل! كسبت +$rewardPoints نقطة (رصيدك: $newBalance نقطة)"
            }.onFailure { err ->
                _pointsFeedbackMessage.value =
                    err.localizedMessage ?: "تعذر تحديث رصيد النقاط بعد اللايك"
            }
        }
    }

    fun executeEarnMission(mission: CommunityBoostMission, useTimerForVideo: Boolean = true) {
        when (mission.taskType) {
            EarnTaskType.WATCH_VIDEO -> {
                if (useTimerForVideo) {
                    startWatchingVideoMission(mission)
                } else {
                    earnPointsByWatchingVideo(
                        platform = mission.platform,
                        videoTitle = "${mission.creatorName} - ${mission.contentTitle}",
                        rewardPoints = mission.rewardPoints,
                        bonusViewsGained = mission.bonusViewsToUser,
                        missionId = mission.id
                    )
                }
            }
            EarnTaskType.FOLLOW_CHANNEL -> {
                earnPointsByFollowingChannel(
                    platform = mission.platform,
                    channelName = mission.creatorName,
                    rewardPoints = mission.rewardPoints,
                    bonusFollowersGained = mission.bonusFollowersToUser,
                    missionId = mission.id
                )
            }
            EarnTaskType.LIKE_CONTENT -> {
                earnPointsByLikingContent(
                    platform = mission.platform,
                    contentTitle = "${mission.creatorName} - ${mission.contentTitle}",
                    rewardPoints = mission.rewardPoints,
                    bonusViewsGained = mission.bonusViewsToUser,
                    missionId = mission.id
                )
            }
        }
    }

    fun spendPoints(
        pointsToSpend: Long,
        reasonTitle: String,
        platform: SocialPlatform,
        onSuccess: (Long) -> Unit = {}
    ) {
        viewModelScope.launch {
            _isProcessingPoints.value = true
            val result = repository.spendPointsFromWallet(
                pointsToSpend = pointsToSpend,
                reasonTitle = reasonTitle,
                platform = platform
            )
            _isProcessingPoints.value = false
            result.onSuccess { remainingBalance ->
                onSuccess(remainingBalance)
            }.onFailure { err ->
                _pointsFeedbackMessage.value =
                    err.localizedMessage ?: "رصيد النقاط غير كافٍ لإتمام التزويد"
            }
        }
    }

    fun orderPaidBoostPackage(
        pkg: PaidBoostPackage,
        targetUrl: String,
        useGradualProtection: Boolean
    ) {
        viewModelScope.launch {
            _isProcessingPoints.value = true
            val spendResult = repository.spendPointsFromWallet(
                pointsToSpend = pkg.pointsCost,
                reasonTitle = pkg.title,
                platform = pkg.platform
            )
            spendResult.onSuccess { remainingBalance ->
                val protectionTag = if (useGradualProtection) "#توصيل_تدريجي_محمي #ضد_البوتات" else "#تزويد_سريع"
                repository.createCampaign(
                    platform = pkg.platform,
                    goalType = pkg.goalType,
                    title = "${pkg.title} (محمي)",
                    targetUrl = targetUrl.ifBlank { pkg.platform.defaultUrlPrefix + "creator" },
                    category = "باقات VIP المحمية",
                    targetCount = pkg.targetQuantity,
                    initialPointsAllocated = pkg.pointsCost,
                    hashtags = "$protectionTag #نمو_بلس"
                )
                _isProcessingPoints.value = false
                _pointsFeedbackMessage.value =
                    "تم تفعيل ${pkg.title} مع درع حماية المشتركين! (الرصيد المتبقي: $remainingBalance نقطة)"
            }.onFailure { err ->
                _isProcessingPoints.value = false
                _pointsFeedbackMessage.value =
                    err.localizedMessage ?: "رصيد النقاط غير كافٍ لتفعيل الباقة"
            }
        }
    }

    fun submitSupportTicket(
        category: String,
        subject: String,
        message: String,
        contactInfo: String
    ) {
        viewModelScope.launch {
            _isProcessingPoints.value = true
            val result = repository.submitSupportTicket(
                category = category,
                subject = subject,
                message = message,
                contactInfo = contactInfo
            )
            _isProcessingPoints.value = false
            result.onSuccess {
                _pointsFeedbackMessage.value =
                    "تم إرسال رسالتك إلى فريق الدعم وحماية الحسابات بنجاح!"
            }.onFailure { err ->
                _pointsFeedbackMessage.value =
                    err.localizedMessage ?: "تعذر إرسال تذكرة الدعم"
            }
        }
    }

    fun deleteSupportTicket(ticketId: String) {
        viewModelScope.launch {
            repository.deleteSupportTicket(ticketId)
                .onSuccess {
                    _pointsFeedbackMessage.value = "تم حذف تذكرة الدعم"
                }
        }
    }

    fun startInAppYouTubeWatch(campaign: PublicCampaign, watchSeconds: Int = 20) {
        if (!checkAntiBotGuardBeforeEarn()) return
        youtubeTimerJob?.cancel()
        _activeYouTubeCampaign.value = campaign
        val duration = watchSeconds.coerceIn(5, 60)
        _youtubeWatchSecondsRemaining.value = duration

        youtubeTimerJob = viewModelScope.launch {
            for (remaining in duration downTo 1) {
                _youtubeWatchSecondsRemaining.value = remaining
                delay(1000L)
            }
            _youtubeWatchSecondsRemaining.value = 0
        }
    }

    fun cancelInAppYouTubeWatch() {
        youtubeTimerJob?.cancel()
        _activeYouTubeCampaign.value = null
        _youtubeWatchSecondsRemaining.value = 0
    }

    fun completePublicCampaign(campaign: PublicCampaign) {
        viewModelScope.launch {
            _isProcessingPoints.value = true
            val result = repository.completePublicCampaignTask(campaign)
            _isProcessingPoints.value = false
            result.onSuccess { newBalance ->
                _activeYouTubeCampaign.value = null
                _youtubeWatchSecondsRemaining.value = 0
                _pointsFeedbackMessage.value =
                    "تفاعل حقيقي (+1)! كسبت +${campaign.rewardPoints} نقطة وتم تحديث الحملة بنجاح (رصيدك: $newBalance نقطة)"
            }.onFailure { err ->
                _pointsFeedbackMessage.value =
                    err.localizedMessage ?: "تعذر إتمام المهمة"
            }
        }
    }

    fun redeemReferralCode(code: String) {
        viewModelScope.launch {
            _isProcessingPoints.value = true
            val result = repository.redeemReferralCode(code)
            _isProcessingPoints.value = false
            result.onSuccess { newBalance ->
                _pointsFeedbackMessage.value =
                    "تم تفعيل كود الدعوة! حصلت على +300 نقطة إضافية (رصيدك: $newBalance نقطة)"
            }.onFailure { err ->
                _pointsFeedbackMessage.value =
                    err.localizedMessage ?: "تعذر تفعيل كود الدعوة"
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        watchTimerJob?.cancel()
        youtubeTimerJob?.cancel()
    }

    private companion object {
        const val TAG = "UserPointsVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
