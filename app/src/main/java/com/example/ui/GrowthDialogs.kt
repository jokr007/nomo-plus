package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.CreatorGrowthCatalog
import com.example.data.GoalType
import com.example.data.SocialPlatform

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreateCampaignDialog(
    initialPlatform: SocialPlatform = SocialPlatform.YOUTUBE,
    initialHashtags: String = "#يوتيوب #مشاهدات #متابعين #ترند",
    onDismiss: () -> Unit,
    onCreate: (
        platform: SocialPlatform,
        goalType: GoalType,
        title: String,
        targetUrl: String,
        category: String,
        targetCount: Long,
        initialPoints: Long,
        hashtags: String?
    ) -> Unit
) {
    var selectedPlatform by remember { mutableStateOf(initialPlatform) }
    var selectedGoal by remember { mutableStateOf(GoalType.VIEWS) }
    var title by remember { mutableStateOf("") }
    var targetUrl by remember { mutableStateOf(initialPlatform.defaultUrlPrefix) }
    var selectedCategory by remember { mutableStateOf(CreatorGrowthCatalog.categories.first()) }
    var targetCountInput by remember { mutableStateOf("5000") }
    var hashtagsInput by remember { mutableStateOf(initialHashtags) }
    var validationError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "إطلاق حملة تزويد مشاهدات ومتابعين",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "1. اختر المنصة المستهدفة:",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SocialPlatform.entries.forEach { platform ->
                        val selected = selectedPlatform == platform
                        FilterChip(
                            selected = selected,
                            onClick = {
                                selectedPlatform = platform
                                if (targetUrl.startsWith("https://")) {
                                    targetUrl = platform.defaultUrlPrefix
                                }
                            },
                            label = { Text(platform.arabicName) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = platform.brandColor.copy(alpha = 0.24f),
                                selectedLabelColor = MaterialTheme.colorScheme.onSurface
                            ),
                            border = BorderStroke(
                                1.dp,
                                if (selected) platform.brandColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                            )
                        )
                    }
                }

                Text(
                    text = "2. نوع التزويد المطلوب:",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    GoalType.entries.forEach { goal ->
                        FilterChip(
                            selected = selectedGoal == goal,
                            onClick = { selectedGoal = goal },
                            label = { Text(goal.arabicTitle) }
                        )
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        validationError = null
                    },
                    label = { Text("عنوان الفيديو أو الحملة") },
                    placeholder = { Text("مثال: فيديو مراجعة أو حساب القناة الرسمية") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("campaign_title_input")
                )

                OutlinedTextField(
                    value = targetUrl,
                    onValueChange = {
                        targetUrl = it
                        validationError = null
                    },
                    label = { Text("رابط الفيديو أو معرف الحساب (@handle)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("campaign_url_input")
                )

                Text(
                    text = "3. تصنيف المحتوى:",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CreatorGrowthCatalog.categories.take(6).forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat) }
                        )
                    }
                }

                OutlinedTextField(
                    value = targetCountInput,
                    onValueChange = { input ->
                        targetCountInput = input.filter { it.isDigit() }
                    },
                    label = { Text("العدد المستهدف (${selectedGoal.unitLabel})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("campaign_target_input")
                )

                // Quick target presets
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listOf(1000L, 5000L, 10000L, 50000L).forEach { preset ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { targetCountInput = preset.toString() }
                        ) {
                            Text(
                                text = "+$preset",
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp)
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = hashtagsInput,
                    onValueChange = { hashtagsInput = it },
                    label = { Text("الهاشتاجات الداعمة للخوارزمية (اختياري)") },
                    singleLine = false,
                    maxLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("campaign_hashtags_input")
                )

                if (validationError != null) {
                    Text(
                        text = validationError ?: "",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleanTitle = title.trim()
                    val cleanUrl = targetUrl.trim()
                    val count = targetCountInput.toLongOrNull() ?: 1000L
                    if (cleanTitle.length < 2) {
                        validationError = "يرجى إدخال عنوان للحملة (حرفان على الأقل)"
                        return@Button
                    }
                    if (cleanUrl.length < 3) {
                        validationError = "يرجى إدخال رابط الفيديو أو معرف الحساب"
                        return@Button
                    }
                    val boundedCount = count.coerceIn(10L, 1_000_000L)
                    val initialPoints = (boundedCount / 10L).coerceIn(50L, 50_000L)
                    onCreate(
                        selectedPlatform,
                        selectedGoal,
                        cleanTitle,
                        cleanUrl,
                        selectedCategory,
                        boundedCount,
                        initialPoints,
                        hashtagsInput.trim().ifBlank { null }
                    )
                },
                modifier = Modifier.testTag("confirm_create_campaign_button")
            ) {
                Text("إطلاق الحملة الآن")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddChannelDialog(
    onDismiss: () -> Unit,
    onAddChannel: (
        platform: SocialPlatform,
        channelName: String,
        handleOrUrl: String,
        followersCount: Long,
        totalViewsCount: Long,
        targetFollowers: Long,
        niche: String
    ) -> Unit
) {
    var selectedPlatform by remember { mutableStateOf(SocialPlatform.YOUTUBE) }
    var channelName by remember { mutableStateOf("") }
    var handleOrUrl by remember { mutableStateOf(SocialPlatform.YOUTUBE.defaultUrlPrefix) }
    var currentFollowersInput by remember { mutableStateOf("1200") }
    var currentViewsInput by remember { mutableStateOf("25000") }
    var targetFollowersInput by remember { mutableStateOf("10000") }
    var selectedNiche by remember { mutableStateOf(CreatorGrowthCatalog.categories.first()) }
    var validationError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "ربط قناة يوتيوب أو حساب تواصل",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "المنصة:",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SocialPlatform.entries.forEach { platform ->
                        FilterChip(
                            selected = selectedPlatform == platform,
                            onClick = {
                                selectedPlatform = platform
                                handleOrUrl = platform.defaultUrlPrefix
                            },
                            label = { Text(platform.arabicName) }
                        )
                    }
                }

                OutlinedTextField(
                    value = channelName,
                    onValueChange = {
                        channelName = it
                        validationError = null
                    },
                    label = { Text("اسم القناة أو الصفحة") },
                    placeholder = { Text("مثال: قناة التقنية العربية") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("channel_name_input")
                )

                OutlinedTextField(
                    value = handleOrUrl,
                    onValueChange = {
                        handleOrUrl = it
                        validationError = null
                    },
                    label = { Text("المعرف (@handle) أو رابط القناة") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("channel_handle_input")
                )

                Row(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = currentFollowersInput,
                        onValueChange = { currentFollowersInput = it.filter { c -> c.isDigit() } },
                        label = { Text("المتابعون الحاليون") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedTextField(
                        value = targetFollowersInput,
                        onValueChange = { targetFollowersInput = it.filter { c -> c.isDigit() } },
                        label = { Text("الهدف القادم") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = currentViewsInput,
                    onValueChange = { currentViewsInput = it.filter { c -> c.isDigit() } },
                    label = { Text("إجمالي المشاهدات الحالية") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (validationError != null) {
                    Text(
                        text = validationError ?: "",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleanName = channelName.trim()
                    val cleanHandle = handleOrUrl.trim()
                    if (cleanName.length < 2) {
                        validationError = "يرجى إدخال اسم القناة (حرفان على الأقل)"
                        return@Button
                    }
                    if (cleanHandle.length < 2) {
                        validationError = "يرجى إدخال رابط أو معرف القناة"
                        return@Button
                    }
                    onAddChannel(
                        selectedPlatform,
                        cleanName,
                        cleanHandle,
                        (currentFollowersInput.toLongOrNull() ?: 0L).coerceIn(0L, 100_000_000L),
                        (currentViewsInput.toLongOrNull() ?: 0L).coerceIn(0L, 1_000_000_000L),
                        (targetFollowersInput.toLongOrNull() ?: 10000L).coerceIn(10L, 100_000_000L),
                        selectedNiche
                    )
                },
                modifier = Modifier.testTag("confirm_add_channel_button")
            ) {
                Text("حفظ القناة")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )
}
