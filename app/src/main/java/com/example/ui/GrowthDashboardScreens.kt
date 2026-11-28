package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.PauseCircleOutline
import androidx.compose.material.icons.filled.PersonAddAlt1
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.RocketLaunch
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.BoostActionLog
import com.example.data.CampaignStatus
import com.example.data.CommunityBoostMission
import com.example.data.CreatorGrowthCatalog
import com.example.data.EarnTaskType
import com.example.data.GrowthCampaign
import com.example.data.PublicCampaign
import com.example.data.SocialChannel
import com.example.data.SocialPlatform
import com.example.data.UserPointsWallet
import com.example.data.ViralOptimizationPreset
import com.example.ui.theme.CreatorGold
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricCoral
import com.example.ui.theme.EmeraldSuccess
import java.text.NumberFormat
import java.util.Locale

enum class StudioTab(
    val title: String,
    val selectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val unselectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val testTag: String
) {
    DASHBOARD("الحملات", Icons.Filled.RocketLaunch, Icons.Outlined.RocketLaunch, "tab_dashboard"),
    EXCHANGE("الدفع والكسب", Icons.Filled.Bolt, Icons.Outlined.Bolt, "tab_exchange"),
    CHANNELS("قنواتي", Icons.Filled.Groups, Icons.Outlined.Groups, "tab_channels"),
    OPTIMIZER("الترند", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome, "tab_optimizer"),
    SECURITY_SUPPORT("الأمان والدعم", Icons.Filled.Security, Icons.Outlined.Security, "tab_security_support")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainGrowthStudioScreen(
    viewModel: GrowthViewModel,
    userPointsViewModel: UserPointsViewModel,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onSignOutComplete: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val campaignsUiState by viewModel.campaignsState.collectAsStateWithLifecycle()
    val channelsUiState by viewModel.channelsState.collectAsStateWithLifecycle()
    val boostLogsUiState by viewModel.boostLogsState.collectAsStateWithLifecycle()
    val selectedPlatformFilter by viewModel.selectedPlatformFilter.collectAsStateWithLifecycle()
    val bannerMessage by viewModel.bannerMessage.collectAsStateWithLifecycle()

    // Observe Firestore points balance & video/follow/like/protection state from UserPointsViewModel
    val walletUiState by userPointsViewModel.walletState.collectAsStateWithLifecycle()
    val supportTicketsUiState by userPointsViewModel.supportTicketsState.collectAsStateWithLifecycle()
    val publicCampaignsUiState by userPointsViewModel.publicCampaignsState.collectAsStateWithLifecycle()
    val persistedCompletedTaskIds by userPointsViewModel.persistedCompletedTaskIds.collectAsStateWithLifecycle()
    val activeYouTubeCampaign by userPointsViewModel.activeYouTubeCampaign.collectAsStateWithLifecycle()
    val youtubeWatchSecondsRemaining by userPointsViewModel.youtubeWatchSecondsRemaining.collectAsStateWithLifecycle()
    val selectedTaskTypeFilter by userPointsViewModel.selectedTaskTypeFilter.collectAsStateWithLifecycle()
    val completedMissionIds by userPointsViewModel.completedMissionIds.collectAsStateWithLifecycle()
    val activeWatchMissionId by userPointsViewModel.activeWatchMissionId.collectAsStateWithLifecycle()
    val watchSecondsRemaining by userPointsViewModel.watchSecondsRemaining.collectAsStateWithLifecycle()
    val pointsFeedbackMessage by userPointsViewModel.pointsFeedbackMessage.collectAsStateWithLifecycle()
    val requiresHumanVerification by userPointsViewModel.requiresHumanVerification.collectAsStateWithLifecycle()

    var currentTabIndex by rememberSaveable { mutableIntStateOf(0) }
    val currentTab = StudioTab.entries[currentTabIndex]

    var showCreateCampaignDialog by rememberSaveable { mutableStateOf(false) }
    var dialogPresetPlatform by remember { mutableStateOf(SocialPlatform.YOUTUBE) }
    var dialogPresetHashtags by remember { mutableStateOf("#يوتيوب #مشاهدات #متابعين #ترند") }
    var showAddChannelDialog by rememberSaveable { mutableStateOf(false) }

    // Mandatory BackHandler for secondary tabs
    BackHandler(enabled = currentTabIndex != 0) {
        currentTabIndex = 0
    }

    val campaigns = (campaignsUiState as? UiState.Success)?.data ?: emptyList()
    val channels = (channelsUiState as? UiState.Success)?.data ?: emptyList()
    val boostLogs = (boostLogsUiState as? UiState.Success)?.data ?: emptyList()
    val wallet = (walletUiState as? UiState.Success)?.data ?: UserPointsWallet()

    val totalPointsBalance = wallet.pointsBalance
    val totalViewsAcrossAll = remember(channels, campaigns, boostLogs) {
        channels.sumOf { it.totalViewsCount } +
            campaigns.sumOf { it.currentCount } +
            boostLogs.sumOf { it.viewsGained }
    }
    val totalFollowersAcrossAll = remember(channels, boostLogs) {
        channels.sumOf { it.followersCount } + boostLogs.sumOf { it.followersGained }
    }

    val combinedBannerMessage = pointsFeedbackMessage ?: bannerMessage

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, CreatorGold.copy(alpha = 0.7f)),
                            modifier = Modifier.size(38.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_pro_shield_icon_1795893558743),
                                contentDescription = "شعار تطبيق نمو بلس",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = stringResource(R.string.app_name),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Default.VerifiedUser,
                                    contentDescription = "درع حماية المشتركين مفعّل",
                                    tint = EmeraldSuccess,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = "مشاهدات • متابعين • حماية ضد البوتات",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                actions = {
                    // Live Firestore Points Balance Pill
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = CreatorGold.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, CreatorGold.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .padding(end = 4.dp)
                            .clickable { currentTabIndex = StudioTab.EXCHANGE.ordinal }
                            .testTag("points_balance_badge")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Stars,
                                contentDescription = "رصيد النقاط",
                                tint = CreatorGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${formatNumber(totalPointsBalance)} نقطة",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    IconButton(
                        onClick = onToggleTheme,
                        modifier = Modifier.testTag("toggle_theme_button")
                    ) {
                        Icon(
                            imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = "تبديل المظهر"
                        )
                    }

                    IconButton(
                        onClick = {
                            signOut(
                                credentialManager = credentialManager,
                                scope = scope,
                                onSignOutComplete = onSignOutComplete
                            )
                        },
                        modifier = Modifier.testTag("sign_out_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = stringResource(R.string.sign_out)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            when (currentTab) {
                StudioTab.DASHBOARD -> {
                    ExtendedFloatingActionButton(
                        onClick = {
                            dialogPresetPlatform = selectedPlatformFilter ?: SocialPlatform.YOUTUBE
                            dialogPresetHashtags = "#يوتيوب #مشاهدات #متابعين #ترند"
                            showCreateCampaignDialog = true
                        },
                        icon = { Icon(Icons.Default.Add, contentDescription = null) },
                        text = { Text(stringResource(R.string.new_campaign)) },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.testTag("fab_new_campaign")
                    )
                }
                StudioTab.CHANNELS -> {
                    ExtendedFloatingActionButton(
                        onClick = { showAddChannelDialog = true },
                        icon = { Icon(Icons.Default.Add, contentDescription = null) },
                        text = { Text(stringResource(R.string.add_channel)) },
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary,
                        modifier = Modifier.testTag("fab_add_channel")
                    )
                }
                else -> {}
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                StudioTab.entries.forEachIndexed { index, tab ->
                    val selected = currentTabIndex == index
                    NavigationBarItem(
                        selected = selected,
                        onClick = { currentTabIndex = index },
                        icon = {
                            Icon(
                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = tab.title
                            )
                        },
                        label = {
                            Text(
                                text = tab.title,
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        modifier = Modifier.testTag(tab.testTag)
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Transient feedback banner
            AnimatedVisibility(visible = combinedBannerMessage != null) {
                combinedBannerMessage?.let { msg ->
                    Surface(
                        color = EmeraldSuccess.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                            .clickable {
                                viewModel.clearBannerMessage()
                                userPointsViewModel.clearFeedbackMessage()
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = EmeraldSuccess,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            when (currentTab) {
                StudioTab.DASHBOARD -> {
                    DashboardCampaignsTab(
                        campaignsUiState = campaignsUiState,
                        channels = channels,
                        totalViews = totalViewsAcrossAll,
                        totalFollowers = totalFollowersAcrossAll,
                        totalPoints = totalPointsBalance,
                        selectedPlatform = selectedPlatformFilter,
                        onSelectPlatform = viewModel::setPlatformFilter,
                        onBoostCampaign = { campaign ->
                            userPointsViewModel.spendPoints(
                                pointsToSpend = 120L,
                                reasonTitle = campaign.title,
                                platform = campaign.platformEnum,
                                onSuccess = {
                                    viewModel.boostCampaign(campaign)
                                }
                            )
                        },
                        onTogglePause = viewModel::toggleCampaignPause,
                        onDeleteCampaign = viewModel::deleteCampaign,
                        onSeedStarterKit = viewModel::seedStarterKit,
                        onOpenNewCampaign = {
                            dialogPresetPlatform = selectedPlatformFilter ?: SocialPlatform.YOUTUBE
                            showCreateCampaignDialog = true
                        },
                        onOpenUrl = { url -> openExternalLink(context, url) }
                    )
                }

                StudioTab.EXCHANGE -> {
                    val publicCampaigns = (publicCampaignsUiState as? UiState.Success)?.data ?: emptyList()
                    BoostExchangeTab(
                        wallet = wallet,
                        publicCampaigns = publicCampaigns,
                        persistedCompletedTaskIds = persistedCompletedTaskIds,
                        missions = CreatorGrowthCatalog.communityMissions,
                        selectedTaskType = selectedTaskTypeFilter,
                        onSelectTaskType = userPointsViewModel::setTaskTypeFilter,
                        completedMissionIds = completedMissionIds,
                        activeWatchMissionId = activeWatchMissionId,
                        watchSecondsRemaining = watchSecondsRemaining,
                        boostLogs = boostLogs,
                        onWatchPublicCampaignInApp = { campaign ->
                            userPointsViewModel.startInAppYouTubeWatch(campaign, watchSeconds = 20)
                        },
                        onCompletePublicCampaign = userPointsViewModel::completePublicCampaign,
                        onCopyReferralCode = { code ->
                            copyToClipboard(context, code)
                            viewModel.showBannerMessage("تم نسخ كود الدعوة ($code) إلى الحافظة!")
                        },
                        onShareReferralInvite = { code ->
                            shareReferralInvite(context, code)
                        },
                        onRedeemReferralCode = userPointsViewModel::redeemReferralCode,
                        onStartWatchOrFollowMission = { mission ->
                            userPointsViewModel.executeEarnMission(mission, useTimerForVideo = true)
                        },
                        onInstantWatchVideoEarn = {
                            userPointsViewModel.earnPointsByWatchingVideo(
                                platform = SocialPlatform.YOUTUBE,
                                videoTitle = "فيديو مقترح في مجتمع يوتيوب وتيك توك",
                                rewardPoints = 150L,
                                bonusViewsGained = 250L
                            )
                        },
                        onInstantFollowChannelEarn = {
                            userPointsViewModel.earnPointsByFollowingChannel(
                                platform = SocialPlatform.YOUTUBE,
                                channelName = "قناة صناع المحتوى العرب الموصى بها",
                                rewardPoints = 200L,
                                bonusFollowersGained = 40L
                            )
                        },
                        onInstantLikeContentEarn = {
                            userPointsViewModel.earnPointsByLikingContent(
                                platform = SocialPlatform.TIKTOK,
                                contentTitle = "منشور وفيديو رائج لصناع المحتوى",
                                rewardPoints = 135L,
                                bonusViewsGained = 190L
                            )
                        },
                        onPreviewMissionUrl = { url -> openExternalLink(context, url) }
                    )
                }

                StudioTab.CHANNELS -> {
                    ChannelsManagerTab(
                        channelsUiState = channelsUiState,
                        onBoostChannel = { channel ->
                            userPointsViewModel.spendPoints(
                                pointsToSpend = 100L,
                                reasonTitle = channel.channelName,
                                platform = channel.platformEnum,
                                onSuccess = {
                                    viewModel.boostChannel(channel)
                                }
                            )
                        },
                        onDeleteChannel = viewModel::deleteChannel,
                        onAddChannelClick = { showAddChannelDialog = true },
                        onSeedStarterKit = viewModel::seedStarterKit,
                        onOpenUrl = { url -> openExternalLink(context, url) }
                    )
                }

                StudioTab.OPTIMIZER -> {
                    ViralOptimizerTab(
                        presets = CreatorGrowthCatalog.viralOptimizationPresets,
                        onCopyHashtags = { tagsText ->
                            copyToClipboard(context, tagsText)
                            viewModel.showBannerMessage("تم نسخ الهاشتاجات الفيروسية إلى الحافظة!")
                        },
                        onLaunchCampaignWithPreset = { preset ->
                            dialogPresetPlatform = preset.platform
                            dialogPresetHashtags = preset.viralHashtags.joinToString(" ")
                            showCreateCampaignDialog = true
                        }
                    )
                }

                StudioTab.SECURITY_SUPPORT -> {
                    SecurityAndSupportTab(
                        wallet = wallet,
                        supportTicketsUiState = supportTicketsUiState,
                        onUpdateProtectionSettings = userPointsViewModel::updateProtectionSettings,
                        onOpenAntiBotChallenge = userPointsViewModel::triggerAntiBotChallengeModal,
                        onOrderPaidPackage = userPointsViewModel::orderPaidBoostPackage,
                        onSubmitSupportTicket = userPointsViewModel::submitSupportTicket,
                        onDeleteSupportTicket = userPointsViewModel::deleteSupportTicket,
                        onQuickContactClick = { url -> openExternalLink(context, url) }
                    )
                }
            }
        }
    }

    if (requiresHumanVerification) {
        AntiBotChallengeDialog(
            onDismiss = userPointsViewModel::dismissAntiBotChallengeModal,
            onVerified = userPointsViewModel::completeHumanVerificationChallenge
        )
    }

    activeYouTubeCampaign?.let { ytCampaign ->
        InAppYouTubeWatchDialog(
            campaign = ytCampaign,
            secondsRemaining = youtubeWatchSecondsRemaining,
            onDismiss = userPointsViewModel::cancelInAppYouTubeWatch,
            onClaimReward = {
                userPointsViewModel.completePublicCampaign(ytCampaign)
            }
        )
    }

    if (showCreateCampaignDialog) {
        CreateCampaignDialog(
            initialPlatform = dialogPresetPlatform,
            initialHashtags = dialogPresetHashtags,
            onDismiss = { showCreateCampaignDialog = false },
            onCreate = { platform, goalType, title, targetUrl, category, targetCount, initialPoints, hashtags ->
                showCreateCampaignDialog = false
                viewModel.createCampaign(
                    platform = platform,
                    goalType = goalType,
                    title = title,
                    targetUrl = targetUrl,
                    category = category,
                    targetCount = targetCount,
                    initialPoints = initialPoints,
                    hashtags = hashtags
                )
            }
        )
    }

    if (showAddChannelDialog) {
        AddChannelDialog(
            onDismiss = { showAddChannelDialog = false },
            onAddChannel = { platform, channelName, handleOrUrl, followersCount, totalViewsCount, targetFollowers, niche ->
                showAddChannelDialog = false
                viewModel.addChannel(
                    platform = platform,
                    channelName = channelName,
                    handleOrUrl = handleOrUrl,
                    followersCount = followersCount,
                    totalViewsCount = totalViewsCount,
                    targetFollowers = targetFollowers,
                    niche = niche
                )
            }
        )
    }
}

@Composable
private fun DashboardCampaignsTab(
    campaignsUiState: UiState<List<GrowthCampaign>>,
    channels: List<SocialChannel>,
    totalViews: Long,
    totalFollowers: Long,
    totalPoints: Long,
    selectedPlatform: SocialPlatform?,
    onSelectPlatform: (SocialPlatform?) -> Unit,
    onBoostCampaign: (GrowthCampaign) -> Unit,
    onTogglePause: (GrowthCampaign) -> Unit,
    onDeleteCampaign: (String) -> Unit,
    onSeedStarterKit: () -> Unit,
    onOpenNewCampaign: () -> Unit,
    onOpenUrl: (String) -> Unit
) {
    val allCampaigns = (campaignsUiState as? UiState.Success)?.data ?: emptyList()
    val filteredCampaigns = remember(allCampaigns, selectedPlatform) {
        if (selectedPlatform == null) allCampaigns
        else allCampaigns.filter { it.platformEnum == selectedPlatform }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("dashboard_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            HeroGrowthOverviewCard(
                totalViews = totalViews,
                totalFollowers = totalFollowers,
                activeCampaignsCount = allCampaigns.count { it.status == CampaignStatus.ACTIVE.name },
                totalPoints = totalPoints
            )
        }

        item {
            PlatformGrowthChartCard(
                campaigns = allCampaigns,
                channels = channels
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedPlatform == null,
                    onClick = { onSelectPlatform(null) },
                    label = { Text("كل المنصات (${allCampaigns.size})") }
                )
                SocialPlatform.entries.forEach { platform ->
                    val count = allCampaigns.count { it.platformEnum == platform }
                    val selected = selectedPlatform == platform
                    FilterChip(
                        selected = selected,
                        onClick = {
                            onSelectPlatform(if (selected) null else platform)
                        },
                        label = { Text("${platform.arabicName} ($count)") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = platform.brandColor.copy(alpha = 0.22f)
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (selected) platform.brandColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                        )
                    )
                }
            }
        }

        when (campaignsUiState) {
            is UiState.Loading -> {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }

            is UiState.Error -> {
                item {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = campaignsUiState.message,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }

            is UiState.Success -> {
                if (filteredCampaigns.isEmpty()) {
                    item {
                        EmptyCampaignsStarterCard(
                            onSeedStarterKit = onSeedStarterKit,
                            onOpenNewCampaign = onOpenNewCampaign
                        )
                    }
                } else {
                    items(filteredCampaigns, key = { it.id }) { campaign ->
                        CampaignGrowthCard(
                            campaign = campaign,
                            onBoost = { onBoostCampaign(campaign) },
                            onTogglePause = { onTogglePause(campaign) },
                            onDelete = { onDeleteCampaign(campaign.id) },
                            onOpenUrl = { onOpenUrl(campaign.targetUrl) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroGrowthOverviewCard(
    totalViews: Long,
    totalFollowers: Long,
    activeCampaignsCount: Int,
    totalPoints: Long
) {
    Card(
        shape = RoundedCornerShape(26.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.img_hero_growth_banner_1795891570513),
                contentDescription = stringResource(R.string.hero_banner_desc),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(215.dp)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(215.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0x990A0F1D),
                                Color(0xEE0A0F1D)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Text(
                            text = "مركز قيادة المشاهدات والمتابعين",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "يوتيوب • تيك توك • إنستغرام • فيسبوك • إكس • سناب",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFCBD5E1)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = ElectricCoral.copy(alpha = 0.25f),
                        border = BorderStroke(1.dp, ElectricCoral)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                                contentDescription = null,
                                tint = ElectricCoral,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "$activeCampaignsCount حملة نشطة",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricKpiBox(
                        title = "إجمالي المشاهدات",
                        value = formatNumber(totalViews),
                        accent = CyberCyan,
                        icon = Icons.Default.Visibility,
                        modifier = Modifier.weight(1f)
                    )
                    MetricKpiBox(
                        title = "المتابعون والمشتركون",
                        value = formatNumber(totalFollowers),
                        accent = ElectricCoral,
                        icon = Icons.Default.Groups,
                        modifier = Modifier.weight(1f)
                    )
                    MetricKpiBox(
                        title = "نقاط التزويد",
                        value = formatNumber(totalPoints),
                        accent = CreatorGold,
                        icon = Icons.Default.Bolt,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun MetricKpiBox(
    title: String,
    value: String,
    accent: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xCC131C31),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFFCBD5E1),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun PlatformGrowthChartCard(
    campaigns: List<GrowthCampaign>,
    channels: List<SocialChannel>
) {
    val platformTotals = remember(campaigns, channels) {
        SocialPlatform.entries.map { platform ->
            val campViews = campaigns.filter { it.platformEnum == platform }.sumOf { it.currentCount }
            val chanScore = channels.filter { it.platformEnum == platform }.sumOf { it.followersCount }
            val combined = (campViews + chanScore).coerceAtLeast(250L)
            platform to combined
        }
    }
    val maxVal = remember(platformTotals) {
        platformTotals.maxOfOrNull { it.second }?.coerceAtLeast(1L) ?: 1L
    }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "مؤشر سرعة الانتشار عبر المنصات",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "توزيع المشاهدات والمتابعين حسب كل موقع تواصل",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = Icons.Default.Speed,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary
                )
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
            ) {
                val count = platformTotals.size
                val spacing = 14.dp.toPx()
                val totalSpacing = spacing * (count + 1)
                val barWidth = ((size.width - totalSpacing) / count).coerceAtLeast(12f)

                platformTotals.forEachIndexed { index, (platform, value) ->
                    val ratio = (value.toFloat() / maxVal.toFloat()).coerceIn(0.15f, 1f)
                    val barHeight = size.height * ratio
                    val x = spacing + index * (barWidth + spacing)
                    val y = size.height - barHeight

                    drawRoundRect(
                        color = platform.brandColor.copy(alpha = 0.2f),
                        topLeft = Offset(x, 0f),
                        size = Size(barWidth, size.height),
                        cornerRadius = CornerRadius(18f, 18f)
                    )
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                platform.brandColor,
                                platform.brandColor.copy(alpha = 0.55f)
                            ),
                            startY = y,
                            endY = size.height
                        ),
                        topLeft = Offset(x, y),
                        size = Size(barWidth, barHeight),
                        cornerRadius = CornerRadius(18f, 18f)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                platformTotals.forEach { (platform, value) ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = platform.arabicName,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = formatCompactNumber(value),
                            style = MaterialTheme.typography.labelMedium,
                            color = platform.brandColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyCampaignsStarterCard(
    onSeedStarterKit: () -> Unit,
    onOpenNewCampaign: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                modifier = Modifier.size(64.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.RocketLaunch,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
            Text(
                text = "ابدأ تزويد مشاهداتك ومتابعيك الآن",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "يمكنك إطلاق حملة مخصصة لقناتك على يوتيوب أو حسابك على تيك توك وإنستغرام، أو تفعيل حزمة البداية الذهبية بنقرة واحدة.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = onSeedStarterKit,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("seed_starter_kit_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("تفعيل حزمة البداية")
                }

                OutlinedButton(
                    onClick = onOpenNewCampaign,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("empty_create_campaign_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("حملة مخصصة")
                }
            }
        }
    }
}

@Composable
private fun CampaignGrowthCard(
    campaign: GrowthCampaign,
    onBoost: () -> Unit,
    onTogglePause: () -> Unit,
    onDelete: () -> Unit,
    onOpenUrl: () -> Unit
) {
    val platform = campaign.platformEnum
    val goal = campaign.goalTypeEnum
    val status = campaign.statusEnum
    val isCompleted = status == CampaignStatus.COMPLETED

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, platform.brandColor.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("campaign_card_${campaign.id}")
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = platform.brandColor.copy(alpha = 0.2f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = null,
                                tint = platform.brandColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = platform.arabicName,
                                style = MaterialTheme.typography.labelLarge,
                                color = platform.brandColor
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = goal.arabicTitle,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = when (status) {
                        CampaignStatus.ACTIVE -> EmeraldSuccess.copy(alpha = 0.18f)
                        CampaignStatus.PAUSED -> CreatorGold.copy(alpha = 0.18f)
                        CampaignStatus.COMPLETED -> CyberCyan.copy(alpha = 0.18f)
                    }
                ) {
                    Text(
                        text = status.arabicLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = when (status) {
                            CampaignStatus.ACTIVE -> EmeraldSuccess
                            CampaignStatus.PAUSED -> CreatorGold
                            CampaignStatus.COMPLETED -> CyberCyan
                        },
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = campaign.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "${formatNumber(campaign.currentCount)} / ${formatNumber(campaign.targetCount)} ${goal.unitLabel}",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "${(campaign.progressFraction * 100).toInt()}%",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            LinearProgressIndicator(
                progress = { campaign.progressFraction },
                color = platform.brandColor,
                trackColor = platform.brandColor.copy(alpha = 0.18f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(9.dp)
                    .clip(RoundedCornerShape(50))
            )

            if (!campaign.hashtags.isNullOrBlank()) {
                Text(
                    text = campaign.hashtags,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = onBoost,
                    enabled = !isCompleted,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = platform.brandColor,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("boost_campaign_button_${campaign.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Bolt,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isCompleted) "اكتمل الهدف" else "+1 حقيقي (-120 نقطة)")
                }

                if (!isCompleted) {
                    IconButton(
                        onClick = onTogglePause,
                        modifier = Modifier.testTag("pause_campaign_button_${campaign.id}")
                    ) {
                        Icon(
                            imageVector = if (status == CampaignStatus.PAUSED) {
                                Icons.Default.PlayCircleOutline
                            } else {
                                Icons.Default.PauseCircleOutline
                            },
                            contentDescription = "إيقاف أو استئناف الحملة"
                        )
                    }
                }

                IconButton(
                    onClick = onOpenUrl,
                    modifier = Modifier.testTag("open_campaign_url_${campaign.id}")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = "فتح الرابط"
                    )
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_campaign_button_${campaign.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "حذف الحملة",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
private fun BoostExchangeTab(
    wallet: UserPointsWallet,
    publicCampaigns: List<PublicCampaign>,
    persistedCompletedTaskIds: Set<String>,
    missions: List<CommunityBoostMission>,
    selectedTaskType: EarnTaskType?,
    onSelectTaskType: (EarnTaskType?) -> Unit,
    completedMissionIds: Set<String>,
    activeWatchMissionId: String?,
    watchSecondsRemaining: Int,
    boostLogs: List<BoostActionLog>,
    onWatchPublicCampaignInApp: (PublicCampaign) -> Unit,
    onCompletePublicCampaign: (PublicCampaign) -> Unit,
    onCopyReferralCode: (String) -> Unit,
    onShareReferralInvite: (String) -> Unit,
    onRedeemReferralCode: (String) -> Unit,
    onStartWatchOrFollowMission: (CommunityBoostMission) -> Unit,
    onInstantWatchVideoEarn: () -> Unit,
    onInstantFollowChannelEarn: () -> Unit,
    onInstantLikeContentEarn: () -> Unit,
    onPreviewMissionUrl: (String) -> Unit
) {
    val filteredPublicCampaigns = remember(publicCampaigns, selectedTaskType) {
        if (selectedTaskType == null) publicCampaigns
        else publicCampaigns.filter { it.taskTypeEnum == selectedTaskType }
    }
    val filteredMissions = remember(missions, selectedTaskType) {
        if (selectedTaskType == null) missions
        else missions.filter { it.taskType == selectedTaskType }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("exchange_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Firestore User Points Wallet Summary & Quick Earn Actions (Subscribe, Like, Watch)
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "نظام الدفع مقابل الاشتراك واللايك والمشاهدة",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "محفظة سحابية محمية ضد البوتات • اكسب النقاط فوراً",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = CreatorGold
                        ) {
                            Text(
                                text = "${formatNumber(wallet.pointsBalance)} نقطة",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1F1600),
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                    }

                    // Wallet Stats Row (Videos Watched, Channels Subscribed, Likes Given)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.35f),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "المشاهدات",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "${formatNumber(wallet.videosWatchedCount)} فيديو",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = CyberCyan
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.35f),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "الاشتراكات",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "${formatNumber(wallet.channelsFollowedCount)} قناة",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldSuccess
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.35f),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "اللايكات",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "${formatNumber(wallet.likesGivenCount)} لايك",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = CreatorGold
                                )
                            }
                        }
                    }

                    // Instant Quick-Earn Buttons (Watch Video / Subscribe Channel / Like Content)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Button(
                                onClick = onInstantWatchVideoEarn,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ElectricCoral,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("quick_watch_video_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.OndemandVideo,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("مشاهدة (+150)")
                            }

                            Button(
                                onClick = onInstantFollowChannelEarn,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EmeraldSuccess,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("quick_follow_channel_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PersonAddAlt1,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("اشتراك (+200)")
                            }
                        }

                        Button(
                            onClick = onInstantLikeContentEarn,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CreatorGold,
                                contentColor = Color(0xFF1F1600)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quick_like_content_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Favorite,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "الدفع مقابل اللايك والتفاعل السريع (+135 نقطة)",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // 1.5 Referral Invite System (نظام دعوة الأصدقاء)
        item {
            ReferralInviteCard(
                wallet = wallet,
                onCopyCode = onCopyReferralCode,
                onShareInvite = onShareReferralInvite,
                onRedeemCode = onRedeemReferralCode
            )
        }

        // 2. Task Type Filter Chips (All / Watch Videos / Subscribe Channels / Like Content)
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            ) {
                FilterChip(
                    selected = selectedTaskType == null,
                    onClick = { onSelectTaskType(null) },
                    label = { Text("كل المهام (${missions.size})") }
                )
                FilterChip(
                    selected = selectedTaskType == EarnTaskType.WATCH_VIDEO,
                    onClick = {
                        onSelectTaskType(
                            if (selectedTaskType == EarnTaskType.WATCH_VIDEO) null
                            else EarnTaskType.WATCH_VIDEO
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.OndemandVideo,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = {
                        Text("الدفع مقابل المشاهدة (${missions.count { it.taskType == EarnTaskType.WATCH_VIDEO }})")
                    }
                )
                FilterChip(
                    selected = selectedTaskType == EarnTaskType.FOLLOW_CHANNEL,
                    onClick = {
                        onSelectTaskType(
                            if (selectedTaskType == EarnTaskType.FOLLOW_CHANNEL) null
                            else EarnTaskType.FOLLOW_CHANNEL
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.PersonAddAlt1,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = {
                        Text("الدفع مقابل الاشتراك (${missions.count { it.taskType == EarnTaskType.FOLLOW_CHANNEL }})")
                    }
                )
                FilterChip(
                    selected = selectedTaskType == EarnTaskType.LIKE_CONTENT,
                    onClick = {
                        onSelectTaskType(
                            if (selectedTaskType == EarnTaskType.LIKE_CONTENT) null
                            else EarnTaskType.LIKE_CONTENT
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = {
                        Text("الدفع مقابل اللايك (${missions.count { it.taskType == EarnTaskType.LIKE_CONTENT }})")
                    }
                )
            }
        }

        // 2.5 Real Public Campaigns Pool (/public_campaigns)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "سوق الحملات العام (فيديوهات وقنوات المشاركين الحقيقيين)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (filteredPublicCampaigns.isEmpty()) {
                        "لا توجد حملات عامة منشورة بعد في هذا التصنيف — أطلق حملتك من تبويب الحملات لتظهر هنا لجميع المشاركين!"
                    } else {
                        "كل مهمة مكتملة تزيد عداد الحملة (+1 حقيقي) ولا يمكن تكرارها لضمان عدالة التبادل."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        items(filteredPublicCampaigns, key = { "pub_${it.id}" }) { pubCampaign ->
            PublicCampaignExchangeCard(
                campaign = pubCampaign,
                currentUserId = wallet.userId,
                isCompleted = persistedCompletedTaskIds.contains(pubCampaign.id),
                onWatchInApp = onWatchPublicCampaignInApp,
                onCompleteExternalTask = onCompletePublicCampaign,
                onPreviewUrl = onPreviewMissionUrl
            )
        }

        // 3. Community Starter Missions
        item {
            Text(
                text = "مهام مجتمعية إضافية لكسب النقاط",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        items(filteredMissions, key = { it.id }) { mission ->
            val isDone = completedMissionIds.contains(mission.id)
            val isWatchingNow = activeWatchMissionId == mission.id

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(1.dp, mission.platform.brandColor.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = mission.platform.brandColor.copy(alpha = 0.18f)
                            ) {
                                Text(
                                    text = "${mission.platform.arabicName} • ${mission.taskType.arabicLabel}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = mission.platform.brandColor,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Text(
                            text = "+${mission.bonusViewsToUser} مشاهدة • +${mission.bonusFollowersToUser} متابع",
                            style = MaterialTheme.typography.labelMedium,
                            color = EmeraldSuccess,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        text = mission.creatorName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = mission.contentTitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (isWatchingNow) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = CyberCyan.copy(alpha = 0.14f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = CyberCyan,
                                    strokeWidth = 2.5.dp
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "جارٍ مشاهدة الفيديو... متبقي $watchSecondsRemaining ثوانٍ لإضافة +${mission.rewardPoints} نقطة",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Button(
                            onClick = { onStartWatchOrFollowMission(mission) },
                            enabled = !isWatchingNow,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isDone) EmeraldSuccess else mission.platform.brandColor,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("mission_action_${mission.id}")
                        ) {
                            Icon(
                                imageVector = when {
                                    isDone -> Icons.Default.CheckCircle
                                    mission.taskType == EarnTaskType.WATCH_VIDEO -> Icons.Default.OndemandVideo
                                    mission.taskType == EarnTaskType.LIKE_CONTENT -> Icons.Default.Favorite
                                    else -> Icons.Default.PersonAddAlt1
                                },
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                when {
                                    isWatchingNow -> "جارٍ المشاهدة ($watchSecondsRemaining ث)..."
                                    isDone -> "إعادة الكسب (+${mission.rewardPoints} نقطة)"
                                    else -> mission.actionLabel
                                }
                            )
                        }

                        OutlinedButton(
                            onClick = { onPreviewMissionUrl(mission.targetHandleOrUrl) }
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                contentDescription = "معاينة المنصة",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        if (boostLogs.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "سجل عمليات كسب وصرف النقاط (Firestore)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            items(boostLogs.take(12), key = { it.id }) { log ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = log.actionTitle,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${log.platformEnum.arabicName} • +${log.viewsGained} مشاهدة • +${log.followersGained} متابع",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = if (log.pointsDelta >= 0) "+${log.pointsDelta} نقطة" else "${log.pointsDelta} نقطة",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (log.pointsDelta >= 0) EmeraldSuccess else ElectricCoral
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChannelsManagerTab(
    channelsUiState: UiState<List<SocialChannel>>,
    onBoostChannel: (SocialChannel) -> Unit,
    onDeleteChannel: (String) -> Unit,
    onAddChannelClick: () -> Unit,
    onSeedStarterKit: () -> Unit,
    onOpenUrl: (String) -> Unit
) {
    val channels = (channelsUiState as? UiState.Success)?.data ?: emptyList()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("channels_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "قنواتي وحساباتي المرتبطة",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Text(
                        text = "اربط قناتك على يوتيوب وحساباتك على تيك توك، إنستغرام، فيسبوك، سناب شات، وإكس لتتبع نمو المشتركين وتزويد المشاهدات مباشرة.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }

        if (channels.isEmpty()) {
            item {
                EmptyCampaignsStarterCard(
                    onSeedStarterKit = onSeedStarterKit,
                    onOpenNewCampaign = onAddChannelClick
                )
            }
        } else {
            items(channels, key = { it.id }) { channel ->
                val platform = channel.platformEnum
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(1.dp, platform.brandColor.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("channel_card_${channel.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = platform.brandColor.copy(alpha = 0.2f)
                                ) {
                                    Text(
                                        text = platform.arabicName,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = platform.brandColor,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = channel.channelName,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = channel.handleOrUrl,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(50),
                                color = EmeraldSuccess.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = "جودة SEO ${channel.optimizationScore}%",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = EmeraldSuccess,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "المتابعون / المشتركون",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = formatNumber(channel.followersCount),
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = platform.brandColor
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "إجمالي المشاهدات",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = formatNumber(channel.totalViewsCount),
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = CyberCyan
                                    )
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "التقدم نحو الهدف (${formatNumber(channel.targetFollowers)} متابع)",
                                    style = MaterialTheme.typography.labelMedium
                                )
                                Text(
                                    text = "${(channel.milestoneFraction * 100).toInt()}%",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = platform.brandColor
                                )
                            }
                            LinearProgressIndicator(
                                progress = { channel.milestoneFraction },
                                color = platform.brandColor,
                                trackColor = platform.brandColor.copy(alpha = 0.16f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(50))
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Button(
                                onClick = { onBoostChannel(channel) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = platform.brandColor,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("boost_channel_${channel.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.RocketLaunch,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("تزويد القناة (-100 نقطة)")
                            }

                            IconButton(onClick = { onOpenUrl(channel.handleOrUrl) }) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                    contentDescription = "فتح القناة"
                                )
                            }

                            IconButton(onClick = { onDeleteChannel(channel.id) }) {
                                Icon(
                                    imageVector = Icons.Default.DeleteOutline,
                                    contentDescription = "حذف القناة",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ViralOptimizerTab(
    presets: List<ViralOptimizationPreset>,
    onCopyHashtags: (String) -> Unit,
    onLaunchCampaignWithPreset: (ViralOptimizationPreset) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("optimizer_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "محسّن خوارزميات الانتشار والهاشتاجات الفيروسية",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                    Text(
                        text = "استخدم أقوى قوالب العناوين الجاذبة للنقرات (High-CTR Hooks)، وأوقات النشر الذهبية، والهاشتاجات النشطة لتصدر نتائج البحث في يوتيوب وتيك توك وإنستغرام.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
            }
        }

        items(presets, key = { it.id }) { preset ->
            val platform = preset.platform
            val tagsJoined = preset.viralHashtags.joinToString(" ")

            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(1.dp, platform.brandColor.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = platform.brandColor.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = platform.arabicName,
                                style = MaterialTheme.typography.labelLarge,
                                color = platform.brandColor,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = preset.expectedEngagementLift,
                            style = MaterialTheme.typography.labelLarge,
                            color = EmeraldSuccess
                        )
                    }

                    Text(
                        text = preset.nicheTitle,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "قالب العنوان الفيروسي المقترح:",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = preset.titleHookTemplate,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "أفضل وقت للنشر: ${preset.bestPostingTime}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        preset.viralHashtags.forEach { tag ->
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = platform.brandColor.copy(alpha = 0.14f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Tag,
                                        contentDescription = null,
                                        tint = platform.brandColor,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = tag.removePrefix("#"),
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        preset.checklistTips.forEach { tip ->
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = EmeraldSuccess,
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = tip,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedButton(
                            onClick = { onCopyHashtags(tagsJoined) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("copy_hashtags_${preset.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = null,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("نسخ الهاشتاجات")
                        }

                        Button(
                            onClick = { onLaunchCampaignWithPreset(preset) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = platform.brandColor,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("launch_preset_campaign_${preset.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.RocketLaunch,
                                contentDescription = null,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("حملة بهذه الهاشتاجات")
                        }
                    }
                }
            }
        }
    }
}

private fun formatNumber(value: Long): String =
    NumberFormat.getNumberInstance(Locale.US).format(value)

private fun formatCompactNumber(value: Long): String = when {
    value >= 1_000_000L -> String.format(Locale.US, "%.1fM", value / 1_000_000.0)
    value >= 1_000L -> String.format(Locale.US, "%.1fK", value / 1_000.0)
    else -> value.toString()
}

private fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText("viral_hashtags", text))
}

private fun shareReferralInvite(context: Context, referralCode: String) {
    try {
        val shareText = "انضم معي إلى تطبيق نمو بلس لتزويد المشاهدات والمتابعين بشكل حقيقي وآمن بدون كلمة مرور! استخدم كود الدعوة الخاص بي ($referralCode) واحصل على +300 نقطة مجانية فورياً."
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(Intent.createChooser(intent, "مشاركة كود الدعوة").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (_: Exception) {
        // Ignore in headless test environment
    }
}

private fun openExternalLink(context: Context, rawUrl: String) {
    try {
        val url = if (rawUrl.startsWith("http://") || rawUrl.startsWith("https://")) {
            rawUrl
        } else {
            "https://www.google.com/search?q=${Uri.encode(rawUrl)}"
        }
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    } catch (_: Exception) {
        // Ignore if no browser installed in headless test environment
    }
}
