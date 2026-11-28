package com.example.ui

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GppGood
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.PersonAddAlt1
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppEssentialSection
import com.example.data.CreatorGrowthCatalog
import com.example.data.GoalType
import com.example.data.PaidBoostPackage
import com.example.data.SupportTicket
import com.example.data.UserPointsWallet
import com.example.ui.theme.CreatorGold
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricCoral
import com.example.ui.theme.EmeraldSuccess
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SecurityAndSupportTab(
    wallet: UserPointsWallet,
    supportTicketsUiState: UiState<List<SupportTicket>>,
    onUpdateProtectionSettings: (Boolean, Boolean, Boolean) -> Unit,
    onOpenAntiBotChallenge: () -> Unit,
    onOrderPaidPackage: (PaidBoostPackage, String, Boolean) -> Unit,
    onSubmitSupportTicket: (String, String, String, String) -> Unit,
    onDeleteSupportTicket: (String) -> Unit,
    onQuickContactClick: (String) -> Unit
) {
    var selectedPackageForOrder by remember { mutableStateOf<PaidBoostPackage?>(null) }

    var selectedSupportCategory by rememberSaveable {
        mutableStateOf(CreatorGrowthCatalog.supportCategories.first())
    }
    var ticketSubject by rememberSaveable { mutableStateOf("") }
    var ticketMessage by rememberSaveable { mutableStateOf("") }
    var ticketContactInfo by rememberSaveable { mutableStateOf("") }

    val tickets = (supportTicketsUiState as? UiState.Success)?.data ?: emptyList()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("security_support_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // 1. Professional Brand Shield Logo + Anti-Bot & Anti-Hacking Protection Center
        item {
            AntiBotAndSubscriberProtectionCard(
                wallet = wallet,
                onUpdateProtectionSettings = onUpdateProtectionSettings,
                onOpenAntiBotChallenge = onOpenAntiBotChallenge
            )
        }

        // 2. Paid / Points Boost Packages (الدفع مقابل الاشتراك واللايك والمشاهدة)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Bolt,
                            contentDescription = null,
                            tint = CreatorGold,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "باقات الدفع مقابل الاشتراك واللايك والمشاهدة",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Text(
                    text = "استبدل نقاطك بباقات مشتركين ولايكات ومشاهدات حقيقية ومفحوصة ضد البوتات مع ضمان عدم النقصان وحماية حسابك 100%.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        items(CreatorGrowthCatalog.paidBoostPackages, key = { it.id }) { pkg ->
            PaidBoostPackageCard(
                pkg = pkg,
                userBalance = wallet.pointsBalance,
                onSelectPackage = { selectedPackageForOrder = pkg }
            )
        }

        // 3. Contact Us & Direct Support Center (تواصل معنا والدعم الفني المباشر)
        item {
            ContactAndSupportCard(
                selectedCategory = selectedSupportCategory,
                onSelectCategory = { selectedSupportCategory = it },
                subject = ticketSubject,
                onSubjectChange = { ticketSubject = it },
                message = ticketMessage,
                onMessageChange = { ticketMessage = it },
                contactInfo = ticketContactInfo,
                onContactInfoChange = { ticketContactInfo = it },
                onSubmit = {
                    val cleanSubject = ticketSubject.trim().ifBlank { "طلب دعم - $selectedSupportCategory" }
                    val cleanMessage = ticketMessage.trim()
                    if (cleanMessage.isNotEmpty()) {
                        onSubmitSupportTicket(
                            selectedSupportCategory,
                            cleanSubject,
                            cleanMessage,
                            ticketContactInfo.trim().ifBlank { "حساب Google المرتبط" }
                        )
                        ticketSubject = ""
                        ticketMessage = ""
                    }
                },
                onQuickContactClick = onQuickContactClick
            )
        }

        // 4. User's Submitted Support Tickets from Firestore
        if (tickets.isNotEmpty()) {
            item {
                Text(
                    text = "تذاكر الدعم والطلبات المرسلة (${tickets.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            items(tickets, key = { it.id }) { ticket ->
                SupportTicketItemCard(
                    ticket = ticket,
                    onDelete = { onDeleteSupportTicket(ticket.id) }
                )
            }
        }

        // 5. App Essentials & Subscriber Safety Charter (أساسيات التطبيق وميثاق حماية حسابات المشتركين)
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = CyberCyan,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "أساسيات التطبيق وميثاق حماية حسابات المشتركين",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        items(CreatorGrowthCatalog.appEssentials, key = { it.id }) { section ->
            AppEssentialSectionCard(section = section)
        }
    }

    selectedPackageForOrder?.let { pkg ->
        OrderPaidPackageDialog(
            pkg = pkg,
            userBalance = wallet.pointsBalance,
            defaultGradualProtection = wallet.gradualDeliveryActive,
            onDismiss = { selectedPackageForOrder = null },
            onConfirmOrder = { targetUrl, useGradualProtection ->
                selectedPackageForOrder = null
                onOrderPaidPackage(pkg, targetUrl, useGradualProtection)
            }
        )
    }
}

@Composable
private fun AntiBotAndSubscriberProtectionCard(
    wallet: UserPointsWallet,
    onUpdateProtectionSettings: (Boolean, Boolean, Boolean) -> Unit,
    onOpenAntiBotChallenge: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(26.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("anti_bot_shield_card")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Brand Shield Banner with Overlay
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(185.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_brand_shield_logo_1795893558380),
                    contentDescription = "شعار درع نمو بلس لحماية الحسابات ومكافحة البوتات",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0x660A0F1D),
                                    Color(0xF20A0F1D)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = EmeraldSuccess.copy(alpha = 0.25f),
                            border = BorderStroke(1.dp, EmeraldSuccess)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.VerifiedUser,
                                    contentDescription = null,
                                    tint = EmeraldSuccess,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "الدرع الذكي مفعّل • فحوصات الأمان: ${wallet.humanVerifiedCount}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            color = CreatorGold.copy(alpha = 0.22f),
                            border = BorderStroke(1.dp, CreatorGold)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = CreatorGold,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "بدون كلمة مرور 100%",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CreatorGold
                                )
                            }
                        }
                    }

                    Text(
                        text = "درع الحماية من البوتات والاختراق وحماية المشتركين",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "تشفير كامل، فلترة تلقائية للنقرات الوهمية، وتوصيل تدريجي يحمي قناتك وحساباتك من الحظر أو تقييد الوصول.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFE2E8F0)
                    )
                }
            }

            // Protection Toggles & Human Verification Action
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ProtectionToggleRow(
                    icon = Icons.Default.Security,
                    title = "حجب البوتات والنقرات الآلية (Anti-Bot Firewall)",
                    subtitle = "فحص كل مشاهدة واشتراك ولايك للتأكد من أنها من أجهزة حقيقية 100%",
                    checked = wallet.antiBotShieldActive,
                    onCheckedChange = { newVal ->
                        onUpdateProtectionSettings(
                            newVal,
                            wallet.gradualDeliveryActive,
                            wallet.accountLockActive
                        )
                    },
                    testTag = "switch_anti_bot_shield"
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

                ProtectionToggleRow(
                    icon = Icons.Default.GppGood,
                    title = "حماية حسابات المشتركين بالتوصيل التدريجي (Anti-Ban)",
                    subtitle = "توزيع المشاهدات والمتابعين على دفعات طبيعية متوافقة مع خوارزميات يوتيوب وتيك توك",
                    checked = wallet.gradualDeliveryActive,
                    onCheckedChange = { newVal ->
                        onUpdateProtectionSettings(
                            wallet.antiBotShieldActive,
                            newVal,
                            wallet.accountLockActive
                        )
                    },
                    testTag = "switch_gradual_delivery"
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

                ProtectionToggleRow(
                    icon = Icons.Default.AdminPanelSettings,
                    title = "قفل حماية القنوات من الاختراق (Zero-Password Guard)",
                    subtitle = "منع أي تعديل غير مصرح به وتأمين رصيد النقاط والقنوات المرتبطة بحساب Google",
                    checked = wallet.accountLockActive,
                    onCheckedChange = { newVal ->
                        onUpdateProtectionSettings(
                            wallet.antiBotShieldActive,
                            wallet.gradualDeliveryActive,
                            newVal
                        )
                    },
                    testTag = "switch_account_lock"
                )

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = onOpenAntiBotChallenge,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldSuccess,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("verify_human_shield_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "إجراء فحص التحقق البشري ضد البوتات (+120 نقطة مكافأة)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun ProtectionToggleRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            modifier = Modifier.weight(1f)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = EmeraldSuccess.copy(alpha = 0.16f),
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = EmeraldSuccess,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = EmeraldSuccess
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun PaidBoostPackageCard(
    pkg: PaidBoostPackage,
    userBalance: Long,
    onSelectPackage: () -> Unit
) {
    val canAfford = userBalance >= pkg.pointsCost
    val goalIcon = when (pkg.goalType) {
        GoalType.SUBSCRIBERS, GoalType.FOLLOWERS -> Icons.Default.PersonAddAlt1
        GoalType.VIEWS, GoalType.WATCH_TIME -> Icons.Default.OndemandVideo
        GoalType.LIKES -> Icons.Default.Favorite
    }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, pkg.platform.brandColor.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("paid_package_card_${pkg.id}")
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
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
                        color = pkg.platform.brandColor.copy(alpha = 0.18f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = goalIcon,
                                contentDescription = null,
                                tint = pkg.platform.brandColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "${pkg.platform.arabicName} • ${pkg.goalType.arabicTitle}",
                                style = MaterialTheme.typography.labelLarge,
                                color = pkg.platform.brandColor
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = CreatorGold.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, CreatorGold.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = pkg.priceDisplay,
                        style = MaterialTheme.typography.labelMedium,
                        color = CreatorGold,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = pkg.title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = pkg.subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = EmeraldSuccess.copy(alpha = 0.12f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.VerifiedUser,
                        contentDescription = null,
                        tint = EmeraldSuccess,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = pkg.protectionGuarantee,
                        style = MaterialTheme.typography.labelLarge,
                        color = EmeraldSuccess
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text(
                        text = "التكلفة بالنقاط",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${formatPkgNumber(pkg.pointsCost)} نقطة",
                        style = MaterialTheme.typography.titleLarge,
                        color = CreatorGold,
                        fontWeight = FontWeight.Bold
                    )
                }

                Button(
                    onClick = onSelectPackage,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (canAfford) pkg.platform.brandColor else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.testTag("order_paid_pkg_${pkg.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Bolt,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (canAfford) "تفعيل الباقة الآن" else "اكسب النقاط للتفعيل",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun ContactAndSupportCard(
    selectedCategory: String,
    onSelectCategory: (String) -> Unit,
    subject: String,
    onSubjectChange: (String) -> Unit,
    message: String,
    onMessageChange: (String) -> Unit,
    contactInfo: String,
    onContactInfoChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onQuickContactClick: (String) -> Unit
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("contact_support_card")
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = CyberCyan.copy(alpha = 0.18f),
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.SupportAgent,
                            contentDescription = null,
                            tint = CyberCyan,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "تواصل معنا ومركز حماية المشتركين",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "دعم فني على مدار الساعة لحماية القنوات، الباقات، واستفسارات النقاط",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Direct Contact Channels Row
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(
                    onClick = { onQuickContactClick("mailto:support@nomoplus.studio?subject=دعم%20نمو%20بلس") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("contact_email_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Email,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("البريد الرسمي")
                }

                OutlinedButton(
                    onClick = { onQuickContactClick("https://t.me/nomoplus_support") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("contact_telegram_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("تيليجرام الدعم")
                }
            }

            Text(
                text = "اختر قسم التواصل:",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            ) {
                CreatorGrowthCatalog.supportCategories.forEach { category ->
                    val selected = selectedCategory == category
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectCategory(category) },
                        label = { Text(category) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyberCyan.copy(alpha = 0.22f)
                        )
                    )
                }
            }

            OutlinedTextField(
                value = subject,
                onValueChange = onSubjectChange,
                label = { Text("عنوان الطلب أو اسم القناة") },
                placeholder = { Text("مثال: تفعيل حماية إضافية لقناتي على يوتيوب") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("support_subject_input")
            )

            OutlinedTextField(
                value = contactInfo,
                onValueChange = onContactInfoChange,
                label = { Text("وسيلة التواصل المفضلة (بريد / تيليجرام / واتساب)") },
                placeholder = { Text("مثال: @creator_arabic أو بريدك الإلكتروني") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("support_contact_input")
            )

            OutlinedTextField(
                value = message,
                onValueChange = onMessageChange,
                label = { Text("تفاصيل الرسالة أو الاستفسار") },
                placeholder = { Text("اكتب رسالتك لفريق الدعم وحماية الحسابات...") },
                minLines = 3,
                maxLines = 5,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("support_message_input")
            )

            Button(
                onClick = onSubmit,
                enabled = message.trim().isNotEmpty(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyberCyan,
                    contentColor = Color(0xFF001F24)
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("submit_support_ticket_button")
            ) {
                Icon(
                    imageVector = Icons.Default.MarkEmailRead,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "إرسال تذكرة الدعم المباشر (محفوظة سحابياً)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun SupportTicketItemCard(
    ticket: SupportTicket,
    onDelete: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.4f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("support_ticket_item_${ticket.id}")
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = CyberCyan.copy(alpha = 0.18f)
                    ) {
                        Text(
                            text = ticket.category,
                            style = MaterialTheme.typography.labelMedium,
                            color = CyberCyan,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = EmeraldSuccess.copy(alpha = 0.18f)
                    ) {
                        Text(
                            text = "قيد المتابعة الفورية",
                            style = MaterialTheme.typography.labelMedium,
                            color = EmeraldSuccess,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                Text(
                    text = ticket.subject,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = ticket.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "وسيلة الرد: ${ticket.contactInfo}",
                    style = MaterialTheme.typography.labelMedium,
                    color = CreatorGold
                )
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("delete_ticket_${ticket.id}")
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = "حذف التذكرة",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
private fun AppEssentialSectionCard(section: AppEssentialSection) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("essential_card_${section.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = EmeraldSuccess,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = section.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = EmeraldSuccess.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = section.badge,
                        style = MaterialTheme.typography.labelMedium,
                        color = EmeraldSuccess,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            section.bulletPoints.forEach { bullet ->
                Row(verticalAlignment = Alignment.Top) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = CyberCyan,
                        modifier = Modifier
                            .padding(top = 3.dp)
                            .size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = bullet,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun AntiBotChallengeDialog(
    onDismiss: () -> Unit,
    onVerified: () -> Unit
) {
    // Simple interactive human verification challenge
    val challengeOptions = remember {
        listOf(
            "درع نمو 77" to true,
            "بوت تلقائي 00" to false,
            "سبام 99" to false
        )
    }
    var selectedIndex by remember { mutableIntStateOf(0) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Default.VerifiedUser,
                contentDescription = null,
                tint = EmeraldSuccess,
                modifier = Modifier.size(36.dp)
            )
        },
        title = {
            Text(
                text = "فحص الدرع الذكي ضد البوتات والاختراق",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "لحماية حسابات المشتركين وضمان أن جميع المشاهدات واللايكات والاشتراكات من مستخدمين حقيقيين، اختر رمز الأمان الصحيح «درع نمو 77» لكسب +120 نقطة مكافأة:",
                    style = MaterialTheme.typography.bodyMedium
                )
                challengeOptions.forEachIndexed { index, (label, _) ->
                    val isSelected = selectedIndex == index
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) {
                            EmeraldSuccess.copy(alpha = 0.2f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        },
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) EmeraldSuccess else Color.Transparent
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedIndex = index }
                            .testTag("antibot_option_$index")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isSelected) Icons.Default.CheckCircle else Icons.Default.Shield,
                                contentDescription = null,
                                tint = if (isSelected) EmeraldSuccess else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (challengeOptions[selectedIndex].second) {
                        onVerified()
                    }
                },
                enabled = challengeOptions[selectedIndex].second,
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmeraldSuccess,
                    contentColor = Color.White
                ),
                modifier = Modifier.testTag("confirm_antibot_verify_button")
            ) {
                Text("تأكيد الحماية (+120 نقطة)")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إغلاق")
            }
        }
    )
}

@Composable
private fun OrderPaidPackageDialog(
    pkg: PaidBoostPackage,
    userBalance: Long,
    defaultGradualProtection: Boolean,
    onDismiss: () -> Unit,
    onConfirmOrder: (String, Boolean) -> Unit
) {
    var targetUrl by rememberSaveable {
        mutableStateOf(pkg.platform.defaultUrlPrefix + "my_channel")
    }
    var useGradualProtection by rememberSaveable {
        mutableStateOf(defaultGradualProtection)
    }
    val canAfford = userBalance >= pkg.pointsCost

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "تفعيل ${pkg.title}",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "${pkg.subtitle}\nالتكلفة: ${formatPkgNumber(pkg.pointsCost)} نقطة (رصيدك الحالي: ${formatPkgNumber(userBalance)} نقطة)",
                    style = MaterialTheme.typography.bodyMedium
                )

                OutlinedTextField(
                    value = targetUrl,
                    onValueChange = { targetUrl = it },
                    label = { Text("رابط القناة أو الفيديو أو المعرّف (@handle)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("paid_pkg_url_input")
                )

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = EmeraldSuccess.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "حماية حساب المشترك (توصيل تدريجي)",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldSuccess
                            )
                            Text(
                                text = "يمنع الحظر ويضمن ثبات المشتركين واللايكات والمشاهدات بدون كلمة مرور",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Switch(
                            checked = useGradualProtection,
                            onCheckedChange = { useGradualProtection = it }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirmOrder(targetUrl.trim(), useGradualProtection) },
                enabled = canAfford && targetUrl.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = pkg.platform.brandColor,
                    contentColor = Color.White
                ),
                modifier = Modifier.testTag("confirm_paid_pkg_button")
            ) {
                Text("تأكيد الدفع بالنقاط والتفعيل")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )
}

private fun formatPkgNumber(value: Long): String =
    NumberFormat.getNumberInstance(Locale.US).format(value)
