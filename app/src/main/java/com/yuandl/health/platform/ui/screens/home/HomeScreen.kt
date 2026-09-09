package com.yuandl.health.platform.ui.screens.home

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.yuandl.health.platform.R
import com.yuandl.health.platform.data.session.SessionManager
import com.yuandl.health.platform.navigation.Screen
import com.yuandl.health.platform.ui.components.PageHeader
import com.yuandl.health.platform.ui.components.PrimaryButton
import com.yuandl.health.platform.ui.components.SectionHeader
import com.yuandl.health.platform.ui.components.UiTokens

/* Hallmark - genre: modern-minimal - macrostructure: Workbench - design-system: design.md - designed-as-app */

@Composable
fun HomeScreen(navController: NavController) {
    val session by SessionManager.sessionState.collectAsState()
    val name = session?.displayName?.takeIf { it.isNotBlank() } ?: "朋友"

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = UiTokens.ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(UiTokens.SectionSpacing)
        ) {
            Spacer(Modifier.height(UiTokens.SpaceSm))
            HomeHeader(name)
            NextActionPanel(navController)
            HealthRecordSection(navController)
            SupportSection(navController)
            Spacer(Modifier.height(UiTokens.SpaceXxl))
        }
    }
}

@Composable
private fun HomeHeader(name: String) {
    PageHeader(
        title = "你好，$name",
        subtitle = "先记录，再判断；一次只处理最重要的事",
        trailing = {
            Image(
                painter = painterResource(id = R.drawable.home_icon_transparent),
                contentDescription = "应用图标",
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(44.dp)
            )
        }
    )
}

@Composable
private fun NextActionPanel(navController: NavController) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(UiTokens.RadiusMd),
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
    ) {
        Column(modifier = Modifier.padding(UiTokens.SpaceXl)) {
            Text(
                text = "今天的下一步",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(UiTokens.SpaceSm))
            Text(
                text = "先建立身体状态基线",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(UiTokens.SpaceSm))
            Text(
                text = "当前没有可核验的近期健康记录。完成一次疼痛记录后，再根据变化决定是否评估或咨询。",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(UiTokens.SpaceXl))
            PrimaryButton(
                text = "记录当前疼痛",
                onClick = { navController.navigate(Screen.PainRecord.route) }
            )
            Spacer(Modifier.height(UiTokens.SpaceSm))
            SecondaryAction(
                text = "进行 3 分钟体态评估",
                icon = Icons.Default.Assessment,
                onClick = { navController.navigate(Screen.PostureTest.route) }
            )
        }
    }
}

@Composable
private fun HealthRecordSection(navController: NavController) {
    Column {
        SectionHeader(
            title = "近期健康记录",
            subtitle = "数据会注明记录时间和来源"
        )
        Spacer(Modifier.height(UiTokens.SpaceMd))
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(UiTokens.RadiusMd),
            color = MaterialTheme.colorScheme.surface,
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(UiTokens.SpaceLg)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.width(UiTokens.SpaceMd))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("还没有形成趋势", fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(2.dp))
                        Text(
                            "至少完成两次同类记录后再展示变化。",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(UiTokens.SpaceMd))
                Divider(color = MaterialTheme.colorScheme.outlineVariant)
                CompactActionRow(
                    title = "康复日记",
                    subtitle = "查看训练与打卡记录",
                    icon = Icons.Default.Today,
                    tint = MaterialTheme.colorScheme.primary,
                    onClick = { navController.navigate(Screen.RehabilitationCheckIn.route) }
                )
                Divider(color = MaterialTheme.colorScheme.outlineVariant)
                CompactActionRow(
                    title = "疗效记录",
                    subtitle = "查看已有评估与变化",
                    icon = Icons.Default.Assessment,
                    tint = MaterialTheme.colorScheme.secondary,
                    onClick = { navController.navigate(Screen.EfficacyDashboard.route) }
                )
            }
        }
    }
}

@Composable
private fun SupportSection(navController: NavController) {
    Column {
        SectionHeader(
            title = "需要更多支持",
            subtitle = "评估之后，再选择合适的服务"
        )
        Spacer(Modifier.height(UiTokens.SpaceMd))
        Column {
            CompactActionRow(
                title = "预约治疗师",
                subtitle = "选择门店、服务和时间",
                icon = Icons.Default.CalendarMonth,
                tint = MaterialTheme.colorScheme.primary,
                onClick = { navController.navigate(Screen.Booking.route) }
            )
            Divider(color = MaterialTheme.colorScheme.outlineVariant)
            CompactActionRow(
                title = "康复商城",
                subtitle = "购买 / 租赁康复器械与耗材",
                icon = Icons.Default.ShoppingBag,
                tint = MaterialTheme.colorScheme.primary,
                onClick = { navController.navigate(Screen.Mall.route) }
            )
            Divider(color = MaterialTheme.colorScheme.outlineVariant)
            CompactActionRow(
                title = "在线咨询",
                subtitle = "向专业人员补充说明症状",
                icon = Icons.Default.LocalHospital,
                tint = MaterialTheme.colorScheme.secondary,
                onClick = { navController.navigate(Screen.OnlineConsult.route) }
            )
            Divider(color = MaterialTheme.colorScheme.outlineVariant)
            CompactActionRow(
                title = "健康社区",
                subtitle = "浏览经验与恢复知识",
                icon = Icons.Default.Forum,
                tint = MaterialTheme.colorScheme.tertiary,
                onClick = { navController.navigate(Screen.Community.route) }
            )
        }
    }
}

@Composable
private fun SecondaryAction(text: String, icon: ImageVector, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(UiTokens.SpaceSm))
        Text(text, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
private fun CompactActionRow(
    title: String,
    subtitle: String,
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
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(UiTokens.SpaceMd))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
