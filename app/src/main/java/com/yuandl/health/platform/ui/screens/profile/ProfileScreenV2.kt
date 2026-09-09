package com.yuandl.health.platform.ui.screens.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.yuandl.health.platform.data.model.AuthSession
import com.yuandl.health.platform.data.model.UserProfileV2
import com.yuandl.health.platform.data.repository.PlatformUpgradeRepository
import com.yuandl.health.platform.navigation.Screen
import com.yuandl.health.platform.ui.components.Avatar
import com.yuandl.health.platform.ui.components.OutlineButton
import com.yuandl.health.platform.ui.components.SectionHeader
import com.yuandl.health.platform.ui.components.UiTokens
import com.yuandl.health.platform.ui.theme.ThemeManager
import com.yuandl.health.platform.ui.theme.ThemeStyle
import com.yuandl.health.platform.ui.theme.activeThemeStyle

/* Hallmark - genre: modern-minimal - macrostructure: Workbench - design-system: design.md - designed-as-app */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreenV2(
    navController: NavController,
    session: AuthSession,
    onLogout: () -> Unit
) {
    var showLogoutDialog by remember { mutableStateOf(false) }
    val userProfile = remember(session.userId, session.displayName) {
        PlatformUpgradeRepository.demoUserProfilesV2.firstOrNull { profile ->
            profile.id.normalizeId() == session.userId.normalizeId() || profile.name == session.displayName
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("我的", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            verticalArrangement = Arrangement.spacedBy(UiTokens.SectionSpacing)
        ) {
            item { IdentityHeader(session, userProfile) }

            if (userProfile == null) {
                item { MissingProfilePanel(navController) }
            } else {
                item { CurrentHealthSummary(userProfile, navController) }
                item { HealthBackground(userProfile) }
                item { ActivitySummary(userProfile) }
            }

            item { AccountServices(navController) }
            item {
                OutlineButton(
                    text = "退出登录",
                    onClick = { showLogoutDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = UiTokens.ScreenPadding)
                )
            }
            item { Spacer(Modifier.height(UiTokens.SpaceXl)) }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("确认退出") },
            text = { Text("确定要退出登录吗？") },
            confirmButton = {
                TextButton(onClick = { showLogoutDialog = false; onLogout() }) {
                    Text("退出", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) { Text("取消") }
            }
        )
    }
}

private fun String.normalizeId(): String = lowercase().filter(Char::isLetterOrDigit)

@Composable
private fun IdentityHeader(session: AuthSession, profile: UserProfileV2?) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = UiTokens.ScreenPadding, vertical = UiTokens.SpaceSm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Avatar(
            initials = session.displayName.take(1),
            size = 60.dp,
            backgroundColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
        Spacer(Modifier.width(UiTokens.SpaceLg))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = session.displayName,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(UiTokens.SpaceXs))
            Text(
                text = profile?.let { "${it.userSegment.displayName} · 演示档案" } ?: "健康档案未建立",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun MissingProfilePanel(navController: NavController) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = UiTokens.ScreenPadding),
        shape = RoundedCornerShape(UiTokens.RadiusMd),
        color = MaterialTheme.colorScheme.primaryContainer
    ) {
        Column(modifier = Modifier.padding(UiTokens.SpaceXl)) {
            Text("没有找到与当前账号对应的档案", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(UiTokens.SpaceSm))
            Text(
                "为避免显示其他用户的信息，这里不会自动套用演示档案。",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(UiTokens.SpaceLg))
            Text(
                text = "从体态评估开始",
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clickable { navController.navigate(Screen.PostureTest.route) }
            )
        }
    }
}

@Composable
private fun CurrentHealthSummary(profile: UserProfileV2, navController: NavController) {
    Column(modifier = Modifier.padding(horizontal = UiTokens.ScreenPadding)) {
        SectionHeader("当前关注")
        Spacer(Modifier.height(UiTokens.SpaceMd))
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(UiTokens.RadiusMd),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(UiTokens.SpaceLg)) {
                Text(
                    text = profile.injuryProfile.primaryComplaint.ifBlank { "尚未填写主诉" },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(UiTokens.SpaceMd))
                ProfileFact(
                    label = "持续时间",
                    value = profile.injuryProfile.painDuration.displayName
                )
                if (profile.injuryProfile.affectedBodyParts.isNotEmpty()) {
                    ProfileFact(
                        label = "涉及部位",
                        value = profile.injuryProfile.affectedBodyParts.joinToString("、")
                    )
                }
                Spacer(Modifier.height(UiTokens.SpaceMd))
                Divider(color = MaterialTheme.colorScheme.outlineVariant)
                ProfileActionRow(
                    title = "更新疼痛记录",
                    icon = Icons.Default.Assessment,
                    tint = MaterialTheme.colorScheme.primary,
                    onClick = { navController.navigate(Screen.PainRecord.route) }
                )
            }
        }
    }
}

@Composable
private fun HealthBackground(profile: UserProfileV2) {
    Column(modifier = Modifier.padding(horizontal = UiTokens.ScreenPadding)) {
        SectionHeader("健康背景", subtitle = "用于理解当前问题，不代表诊断")
        Spacer(Modifier.height(UiTokens.SpaceMd))
        Column(verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceSm)) {
            ProfileFact(
                label = "运动习惯",
                value = profile.exerciseProfile.exerciseType
                    .joinToString("、") { it.displayName }
                    .ifBlank { "未填写" }
            )
            ProfileFact(label = "运动频次", value = profile.exerciseProfile.exerciseFrequency.displayName)
            ProfileFact(
                label = "问题类型",
                value = profile.injuryProfile.injuryTypes
                    .joinToString("、") { it.displayName }
                    .ifBlank { "未填写" }
            )
            ProfileFact(label = "使用场景", value = profile.scenarioProfile.primaryScenario.displayName)
        }
    }
}

@Composable
private fun ActivitySummary(profile: UserProfileV2) {
    Column(modifier = Modifier.padding(horizontal = UiTokens.ScreenPadding)) {
        SectionHeader("账户活动", subtitle = "演示账号数据，不作为健康结论")
        Spacer(Modifier.height(UiTokens.SpaceMd))
        Row(horizontalArrangement = Arrangement.spacedBy(UiTokens.SpaceSm)) {
            ActivityItem("${profile.stats.totalCheckIns}", "打卡", Modifier.weight(1f))
            ActivityItem("${profile.stats.bookingsCount}", "预约", Modifier.weight(1f))
            ActivityItem("${profile.stats.communityPosts}", "分享", Modifier.weight(1f))
        }
    }
}

@Composable
private fun ActivityItem(value: String, label: String, modifier: Modifier) {
    Box(modifier = modifier, contentAlignment = Alignment.CenterStart) {
        Column {
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun AccountServices(navController: NavController) {
    var showThemeDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.padding(horizontal = UiTokens.ScreenPadding)) {
        SectionHeader("记录与服务")
        Spacer(Modifier.height(UiTokens.SpaceSm))
        val items = listOf(
            ServiceItem("康复日记", Icons.Default.Today, MaterialTheme.colorScheme.primary) {
                navController.navigate(Screen.RehabilitationCheckIn.route)
            },
            ServiceItem("康复进展", Icons.Default.History, MaterialTheme.colorScheme.secondary) {
                navController.navigate(Screen.EfficacyDashboard.route)
            },
            ServiceItem("预约记录", Icons.Default.CalendarMonth, MaterialTheme.colorScheme.tertiary) {
                navController.navigate(Screen.BookingHistory.route)
            },
            ServiceItem("我的订单", Icons.Default.ReceiptLong, MaterialTheme.colorScheme.primary) {
                navController.navigate(Screen.OrderList.route)
            },
            ServiceItem("在线咨询", Icons.Default.LocalHospital, MaterialTheme.colorScheme.primary) {
                navController.navigate(Screen.OnlineConsult.route)
            },
            ServiceItem("社区互动", Icons.Default.Forum, MaterialTheme.colorScheme.secondary) {
                navController.navigate(Screen.Community.route)
            },
            ServiceItem("主题风格", Icons.Default.Palette, MaterialTheme.colorScheme.tertiary) {
                showThemeDialog = true
            }
        )
        items.forEachIndexed { index, item ->
            ProfileActionRow(item.title, item.icon, item.tint, item.onClick)
            if (index < items.lastIndex) Divider(color = MaterialTheme.colorScheme.outlineVariant)
        }
    }

    if (showThemeDialog) {
        ThemeStyleDialog(onDismiss = { showThemeDialog = false })
    }
}

/** 主题风格选择弹窗：即时生效 + 持久化，当前风格带选中标记。 */
@Composable
private fun ThemeStyleDialog(onDismiss: () -> Unit) {
    val current = activeThemeStyle
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("主题风格") },
        text = {
            Column {
                listOf(
                    ThemeStyle.ModernMinimal to "现代简约 · 健康青绿",
                    ThemeStyle.TechDark to "科技暗黑 · 霓虹深空"
                ).forEach { (style, label) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp)
                            .clickable {
                                ThemeManager.switchTheme(style)
                                onDismiss()
                            },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f)
                        )
                        if (style == current) {
                            Text(
                                text = "当前",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "切换立即生效，全应用同步更新",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("关闭") }
        }
    )
}

@Composable
private fun ProfileFact(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = UiTokens.SpaceXs),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            modifier = Modifier.width(84.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun ProfileActionRow(
    title: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = UiTokens.SpaceMd),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(UiTokens.SpaceMd))
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold
        )
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private data class ServiceItem(
    val title: String,
    val icon: ImageVector,
    val tint: Color,
    val onClick: () -> Unit
)
