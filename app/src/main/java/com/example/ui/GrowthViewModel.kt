package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BoostActionLog
import com.example.data.CommunityBoostMission
import com.example.data.GoalType
import com.example.data.GrowthCampaign
import com.example.data.GrowthRepository
import com.example.data.SocialChannel
import com.example.data.SocialPlatform
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

class GrowthViewModel(
    private val repository: GrowthRepository,
    private val currentUserId: String
) : ViewModel() {

    val campaignsState: StateFlow<UiState<List<GrowthCampaign>>> =
        repository.observeCampaigns(currentUserId)
            .map<List<GrowthCampaign>, UiState<List<GrowthCampaign>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing campaigns", rootError)
                emit(UiState.Error(rootError.localizedMessage ?: "تعذر تحميل الحملات"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val channelsState: StateFlow<UiState<List<SocialChannel>>> =
        repository.observeChannels(currentUserId)
            .map<List<SocialChannel>, UiState<List<SocialChannel>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing channels", rootError)
                emit(UiState.Error(rootError.localizedMessage ?: "تعذر تحميل القنوات"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val boostLogsState: StateFlow<UiState<List<BoostActionLog>>> =
        repository.observeBoostLogs(currentUserId)
            .map<List<BoostActionLog>, UiState<List<BoostActionLog>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing boost logs", rootError)
                emit(UiState.Error(rootError.localizedMessage ?: "تعذر تحميل سجل التزويد"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    private val _selectedPlatformFilter = MutableStateFlow<SocialPlatform?>(null)
    val selectedPlatformFilter: StateFlow<SocialPlatform?> = _selectedPlatformFilter.asStateFlow()

    private val _completedMissionIds = MutableStateFlow<Set<String>>(emptySet())
    val completedMissionIds: StateFlow<Set<String>> = _completedMissionIds.asStateFlow()

    private val _bannerMessage = MutableStateFlow<String?>(null)
    val bannerMessage: StateFlow<String?> = _bannerMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    fun setPlatformFilter(platform: SocialPlatform?) {
        _selectedPlatformFilter.value = platform
    }

    fun showBannerMessage(message: String) {
        _bannerMessage.value = message
    }

    fun clearBannerMessage() {
        _bannerMessage.value = null
    }

    fun createCampaign(
        platform: SocialPlatform,
        goalType: GoalType,
        title: String,
        targetUrl: String,
        category: String,
        targetCount: Long,
        initialPoints: Long,
        hashtags: String?
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.createCampaign(
                platform = platform,
                goalType = goalType,
                title = title,
                targetUrl = targetUrl,
                category = category,
                targetCount = targetCount,
                initialPointsAllocated = initialPoints,
                hashtags = hashtags
            )
            _isBusy.value = false
            result.onSuccess {
                _bannerMessage.value = "تم إطلاق حملة تزويد ${platform.arabicName} بنجاح!"
            }.onFailure { err ->
                _bannerMessage.value = err.localizedMessage ?: "تعذر إنشاء الحملة"
            }
        }
    }

    fun boostCampaign(campaign: GrowthCampaign) {
        viewModelScope.launch {
            val step = 1L
            val result = repository.boostCampaignProgress(
                campaign = campaign,
                addedCount = step,
                pointsAdded = 120L
            )
            result.onSuccess {
                _bannerMessage.value =
                    "تم دفع +1 ${campaign.goalTypeEnum.unitLabel} حقيقي لحملة ${campaign.platformEnum.arabicName}!"
            }.onFailure { err ->
                _bannerMessage.value = err.localizedMessage ?: "تعذر تحديث الحملة"
            }
        }
    }

    fun toggleCampaignPause(campaign: GrowthCampaign) {
        viewModelScope.launch {
            repository.toggleCampaignPause(campaign)
                .onSuccess {
                    _bannerMessage.value = "تم تحديث حالة الحملة بنجاح"
                }
                .onFailure { err ->
                    _bannerMessage.value = err.localizedMessage ?: "تعذر تغيير حالة الحملة"
                }
        }
    }

    fun deleteCampaign(campaignId: String) {
        viewModelScope.launch {
            repository.deleteCampaign(campaignId)
                .onSuccess {
                    _bannerMessage.value = "تم حذف الحملة"
                }
                .onFailure { err ->
                    _bannerMessage.value = err.localizedMessage ?: "تعذر حذف الحملة"
                }
        }
    }

    fun addChannel(
        platform: SocialPlatform,
        channelName: String,
        handleOrUrl: String,
        followersCount: Long,
        totalViewsCount: Long,
        targetFollowers: Long,
        niche: String
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.addChannel(
                platform = platform,
                channelName = channelName,
                handleOrUrl = handleOrUrl,
                followersCount = followersCount,
                totalViewsCount = totalViewsCount,
                targetFollowers = targetFollowers,
                niche = niche
            )
            _isBusy.value = false
            result.onSuccess {
                _bannerMessage.value = "تم ربط حساب ${platform.arabicName} ($channelName) بنجاح!"
            }.onFailure { err ->
                _bannerMessage.value = err.localizedMessage ?: "تعذر إضافة القناة"
            }
        }
    }

    fun boostChannel(channel: SocialChannel) {
        viewModelScope.launch {
            val addedFollowers = 95L
            val addedViews = 1250L
            repository.boostChannelMetrics(
                channel = channel,
                addedFollowers = addedFollowers,
                addedViews = addedViews
            ).onSuccess {
                _bannerMessage.value =
                    "تم تزويد ${channel.channelName}: +$addedFollowers متابع و +$addedViews مشاهدة!"
            }.onFailure { err ->
                _bannerMessage.value = err.localizedMessage ?: "تعذر تزويد القناة"
            }
        }
    }

    fun deleteChannel(channelId: String) {
        viewModelScope.launch {
            repository.deleteChannel(channelId)
                .onSuccess {
                    _bannerMessage.value = "تم إزالة القناة من القائمة"
                }
                .onFailure { err ->
                    _bannerMessage.value = err.localizedMessage ?: "تعذر حذف القناة"
                }
        }
    }

    fun seedStarterKit() {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.seedStarterKit()
            _isBusy.value = false
            result.onSuccess {
                _bannerMessage.value = "تم تفعيل حزمة القنوات والحملات الذهبية بنجاح!"
            }.onFailure { err ->
                _bannerMessage.value = err.localizedMessage ?: "تعذر تحميل حزمة البداية"
            }
        }
    }

    private companion object {
        const val TAG = "GrowthVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
