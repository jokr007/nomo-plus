package com.example.ui

import android.annotation.SuppressLint
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.PersonAddAlt1
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.EarnTaskType
import com.example.data.PublicCampaign
import com.example.data.UserPointsWallet
import com.example.data.YouTubeUrlHelper
import com.example.ui.theme.CreatorGold
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.EmeraldSuccess

@Composable
fun ReferralInviteCard(
    wallet: UserPointsWallet,
    onCopyCode: (String) -> Unit,
    onShareInvite: (String) -> Unit,
    onRedeemCode: (String) -> Unit
) {
    var friendCodeInput by rememberSaveable { mutableStateOf("") }
    val myCode = wallet.referralCode.ifBlank { "NOMO777" }
    val alreadyRedeemed = wallet.referredByCode.isNotBlank()

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, CreatorGold.copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("referral_invite_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CreatorGold.copy(alpha = 0.2f),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.CardGiftcard,
                            contentDescription = null,
                            tint = CreatorGold,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "نظام دعوة الأصدقاء (Referral)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "شارك كودك مع صناع المحتوى ليكسب صديقك +300 نقطة وتكبر شبكة المشاهدات الحقيقية!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = CreatorGold.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, CreatorGold.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "كود الدعوة الخاص بك:",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = myCode,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = CreatorGold
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { onCopyCode(myCode) },
                            modifier = Modifier.testTag("copy_referral_code_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "نسخ الكود",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("نسخ")
                        }
                        Button(
                            onClick = { onShareInvite(myCode) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CreatorGold,
                                contentColor = Color(0xFF1F1600)
                            ),
                            modifier = Modifier.testTag("share_referral_code_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "مشاركة",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("مشاركة", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            if (alreadyRedeemed) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = EmeraldSuccess.copy(alpha = 0.16f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = EmeraldSuccess,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "تم تفعيل كود دعوة الصديق بنجاح: ${wallet.referredByCode}",
                            style = MaterialTheme.typography.labelLarge,
                            color = EmeraldSuccess
                        )
                    }
                }
            } else {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = friendCodeInput,
                        onValueChange = { friendCodeInput = it.uppercase() },
                        label = { Text("لديك كود دعوة صديق؟") },
                        placeholder = { Text("مثال: NOMO123456") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("redeem_referral_input")
                    )
                    Button(
                        onClick = {
                            if (friendCodeInput.isNotBlank()) {
                                onRedeemCode(friendCodeInput)
                            }
                        },
                        enabled = friendCodeInput.trim().length >= 4,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldSuccess,
                            contentColor = Color.White
                        ),
                        modifier = Modifier.testTag("redeem_referral_button")
                    ) {
                        Text("تفعيل (+300)")
                    }
                }
            }
        }
    }
}

@Composable
fun PublicCampaignExchangeCard(
    campaign: PublicCampaign,
    currentUserId: String,
    isCompleted: Boolean,
    onWatchInApp: (PublicCampaign) -> Unit,
    onCompleteExternalTask: (PublicCampaign) -> Unit,
    onPreviewUrl: (String) -> Unit
) {
    val isOwnCampaign = campaign.ownerId == currentUserId
    val platform = campaign.platformEnum
    val taskType = campaign.taskTypeEnum
    val canWatchInApp = taskType == EarnTaskType.WATCH_VIDEO &&
        YouTubeUrlHelper.extractVideoId(campaign.targetUrl) != null

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            1.dp,
            when {
                isCompleted -> EmeraldSuccess.copy(alpha = 0.5f)
                isOwnCampaign -> CreatorGold.copy(alpha = 0.55f)
                else -> platform.brandColor.copy(alpha = 0.45f)
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("public_campaign_card_${campaign.id}")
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
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = platform.brandColor.copy(alpha = 0.18f)
                ) {
                    Text(
                        text = "${platform.arabicName} • ${taskType.arabicLabel}",
                        style = MaterialTheme.typography.labelLarge,
                        color = platform.brandColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = EmeraldSuccess.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = "+${campaign.rewardPoints} نقطة",
                        style = MaterialTheme.typography.labelLarge,
                        color = EmeraldSuccess,
                        fontWeight = FontWeight.Bold,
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
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "بواسطة: ${campaign.ownerName}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "التقدم الحقيقي: ${campaign.currentCount} / ${campaign.targetCount}",
                    style = MaterialTheme.typography.labelMedium,
                    color = CyberCyan,
                    fontWeight = FontWeight.Bold
                )
            }

            LinearProgressIndicator(
                progress = { campaign.progressFraction },
                color = platform.brandColor,
                trackColor = platform.brandColor.copy(alpha = 0.18f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(50))
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = {
                        if (canWatchInApp) {
                            onWatchInApp(campaign)
                        } else {
                            onPreviewUrl(campaign.targetUrl)
                            onCompleteExternalTask(campaign)
                        }
                    },
                    enabled = !isOwnCampaign && !isCompleted,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = when {
                            isCompleted -> EmeraldSuccess
                            isOwnCampaign -> CreatorGold
                            else -> platform.brandColor
                        },
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("public_campaign_action_${campaign.id}")
                ) {
                    Icon(
                        imageVector = when {
                            isCompleted -> Icons.Default.CheckCircle
                            isOwnCampaign -> Icons.Default.Verified
                            taskType == EarnTaskType.WATCH_VIDEO -> Icons.Default.OndemandVideo
                            taskType == EarnTaskType.LIKE_CONTENT -> Icons.Default.Favorite
                            else -> Icons.Default.PersonAddAlt1
                        },
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = when {
                            isOwnCampaign -> "حملتك منشورة للجميع"
                            isCompleted -> "تم الإنجاز ✓ (لا يمكن التكرار)"
                            canWatchInApp -> "مشاهدة داخل التطبيق (+${campaign.rewardPoints})"
                            taskType == EarnTaskType.LIKE_CONTENT -> "فتح وتسجيل لايك (+${campaign.rewardPoints})"
                            taskType == EarnTaskType.FOLLOW_CHANNEL -> "فتح واشتراك بالقناة (+${campaign.rewardPoints})"
                            else -> "مشاهدة واستلام (+${campaign.rewardPoints})"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = { onPreviewUrl(campaign.targetUrl) }
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = "فتح الرابط",
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun InAppYouTubeWatchDialog(
    campaign: PublicCampaign,
    secondsRemaining: Int,
    onDismiss: () -> Unit,
    onClaimReward: () -> Unit
) {
    val videoId = remember(campaign.targetUrl) {
        YouTubeUrlHelper.extractVideoId(campaign.targetUrl)
    }
    val embedUrl = remember(videoId, campaign.targetUrl) {
        if (videoId != null) {
            "https://www.youtube.com/embed/$videoId?autoplay=1&playsinline=1&rel=0"
        } else {
            campaign.targetUrl
        }
    }
    val canClaim = secondsRemaining <= 0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "مشاهدة حقيقية داخل التطبيق",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = campaign.title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.Black,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                ) {
                    AndroidView(
                        factory = { ctx ->
                            WebView(ctx).apply {
                                settings.javaScriptEnabled = true
                                settings.domStorageEnabled = true
                                settings.mediaPlaybackRequiresUserGesture = false
                                webChromeClient = WebChromeClient()
                                webViewClient = WebViewClient()
                                loadUrl(embedUrl)
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (canClaim) EmeraldSuccess.copy(alpha = 0.16f) else CyberCyan.copy(alpha = 0.14f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (canClaim) {
                            "اكتمل وقت المشاهدة الحقيقية! اضغط الآن لاستلام +${campaign.rewardPoints} نقطة وتحديث عداد الحملة (+1)."
                        } else {
                            "شاهد الفيديو لمدة $secondsRemaining ثانية إضافية لتأكيد المشاهدة الحقيقية..."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (canClaim) EmeraldSuccess else MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onClaimReward,
                enabled = canClaim,
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmeraldSuccess,
                    contentColor = Color.White
                ),
                modifier = Modifier.testTag("claim_youtube_watch_button")
            ) {
                Text(
                    text = if (canClaim) "استلام +${campaign.rewardPoints} نقطة" else "انتظر ($secondsRemaining ث)",
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إغلاق")
            }
        }
    )
}
