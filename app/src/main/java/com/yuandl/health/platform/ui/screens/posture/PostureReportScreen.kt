package com.yuandl.health.platform.ui.screens.posture

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.yuandl.health.platform.data.model.PostureIssue
import com.yuandl.health.platform.data.model.PostureIssueType
import com.yuandl.health.platform.data.model.SeverityLevel
import com.yuandl.health.platform.navigation.Screen
import com.yuandl.health.platform.ui.components.PrimaryButton
import com.yuandl.health.platform.ui.components.SectionHeader
import com.yuandl.health.platform.ui.components.StatusPill
import com.yuandl.health.platform.ui.components.SurfaceCard
import com.yuandl.health.platform.ui.components.UiTokens
import com.yuandl.health.platform.ui.theme.AppPalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostureReportScreen(navController: NavController) {
    val score = 85f
    val issues = remember { getMockIssues() }
    val recommendations = remember { getMockRecommendations() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("体态分析报告", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.Default.ArrowBack, "返回") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding).padding(horizontal = UiTokens.ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(UiTokens.SectionSpacing)
        ) {
            item { Spacer(Modifier.height(UiTokens.SpaceSm)) }
            item { AnimatedVisibility(visible = true, enter = fadeIn(tween(350))) { OverallScoreCard(score) } }
            item {
                SectionHeader(title = "重点区域", subtitle = "红色标记代表需要优先关注的部位")
                Spacer(Modifier.height(UiTokens.SpaceSm))
                SurfaceCard(containerColor = MaterialTheme.colorScheme.surface) {
                    BodyPostureDiagram()
                    Spacer(Modifier.height(UiTokens.SpaceSm))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(8.dp).background(AppPalette.Danger, CircleShape))
                        Spacer(Modifier.width(6.dp))
                        Text("肩部与骨盆存在轻微偏移", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            item { SectionHeader(title = "体态问题", subtitle = "共 ${issues.size} 项，建议按严重程度逐项改善") }
            items(issues) { issue -> PostureIssueCard(issue) }
            item { SectionHeader(title = "接下来这样做", subtitle = "从今天开始，先完成最重要的一步") }
            item {
                SurfaceCard(containerColor = MaterialTheme.colorScheme.secondaryContainer) {
                    Row(verticalAlignment = Alignment.Top) {
                        Box(Modifier.size(36.dp).background(MaterialTheme.colorScheme.secondary.copy(alpha = .14f), CircleShape), contentAlignment = Alignment.Center) { Icon(Icons.Default.Lightbulb, null, tint = MaterialTheme.colorScheme.secondary) }
                        Spacer(Modifier.width(UiTokens.SpaceMd))
                        Column {
                            Text("今天先做 15 分钟颈部与核心训练", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondaryContainer)
                            Spacer(Modifier.height(4.dp))
                            Text("连续练习比一次做很多更重要。完成后记得在康复打卡中记录。", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = .78f))
                        }
                    }
                }
            }
            items(recommendations) { recommendation -> RecommendationCard(recommendation) }
            item {
                PrimaryButton(text = "预约康复师，获得个性化方案", onClick = { navController.navigate(Screen.Booking.route) })
                Spacer(Modifier.height(UiTokens.SpaceSm))
                Text("AI 结果仅作健康参考，不能替代专业诊断。", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(UiTokens.SpaceLg))
            }
        }
    }
}

@Composable
fun BodyPostureDiagram(modifier: Modifier = Modifier) {
    val lineColor = MaterialTheme.colorScheme.onSurfaceVariant
    val dotColor = AppPalette.Danger
    Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Box(Modifier.size(200.dp, 240.dp)) {
            Canvas(Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val stroke = 4.dp.toPx()
                val headR = 15.dp.toPx()
                val headCY = headR + 14.dp.toPx()
                val shoulderY = headCY + headR + 16.dp.toPx()
                val shoulderHalf = 42.dp.toPx()
                val hipY = shoulderY + 64.dp.toPx()
                val footY = hipY + 76.dp.toPx()
                drawCircle(lineColor, headR, Offset(cx, headCY), style = Stroke(stroke, cap = StrokeCap.Round))
                drawLine(lineColor, Offset(cx, headCY + headR), Offset(cx, shoulderY), stroke, cap = StrokeCap.Round)
                drawLine(lineColor, Offset(cx - shoulderHalf, shoulderY), Offset(cx + shoulderHalf, shoulderY), stroke, cap = StrokeCap.Round)
                drawLine(lineColor, Offset(cx, shoulderY), Offset(cx, hipY), stroke, cap = StrokeCap.Round)
                drawLine(lineColor, Offset(cx - shoulderHalf, shoulderY), Offset(cx - shoulderHalf - 8.dp.toPx(), shoulderY + 46.dp.toPx()), stroke, cap = StrokeCap.Round)
                drawLine(lineColor, Offset(cx + shoulderHalf, shoulderY), Offset(cx + shoulderHalf + 8.dp.toPx(), shoulderY + 46.dp.toPx()), stroke, cap = StrokeCap.Round)
                drawLine(lineColor, Offset(cx - shoulderHalf * .72f, hipY), Offset(cx + shoulderHalf * .72f, hipY), stroke, cap = StrokeCap.Round)
                drawLine(lineColor, Offset(cx - 18.dp.toPx(), hipY), Offset(cx - 22.dp.toPx(), footY), stroke, cap = StrokeCap.Round)
                drawLine(lineColor, Offset(cx + 18.dp.toPx(), hipY), Offset(cx + 22.dp.toPx(), footY), stroke, cap = StrokeCap.Round)
                drawCircle(dotColor, 6.dp.toPx(), Offset(cx - shoulderHalf, shoulderY))
                drawCircle(dotColor, 6.dp.toPx(), Offset(cx, hipY - 8.dp.toPx()))
            }
            Text("肩", color = dotColor, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.TopStart).offset(x = 42.dp, y = 34.dp))
            Text("骨盆", color = dotColor, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.TopStart).offset(x = 106.dp, y = 108.dp))
        }
    }
}

@Composable
fun OverallScoreCard(score: Float) {
    val scoreColor = if (score >= 80) AppPalette.Success else AppPalette.Warning
    SurfaceCard(containerColor = MaterialTheme.colorScheme.primaryContainer) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("本次体态评分", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = .78f))
                Spacer(Modifier.height(UiTokens.SpaceSm))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(score.toInt().toString(), style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold, color = scoreColor)
                    Spacer(Modifier.width(6.dp))
                    Text("/ 100", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = .7f), modifier = Modifier.padding(bottom = 6.dp))
                }
                Spacer(Modifier.height(UiTokens.SpaceSm))
                StatusPill("状态良好", containerColor = scoreColor.copy(alpha = .15f), contentColor = scoreColor)
            }
            CircularScoreProgress(score)
        }
        Spacer(Modifier.height(UiTokens.SpaceMd))
        Text("整体姿态基础不错，当前重点是改善肩部平衡与骨盆控制。", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = .78f))
    }
}

@Composable
fun CircularScoreProgress(score: Float) {
    val progress = score.coerceIn(0f, 100f) / 100f
    val progressColor = if (score >= 80) AppPalette.Success else AppPalette.Warning
    Box(Modifier.size(112.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(progress = progress, modifier = Modifier.fillMaxSize(), color = progressColor, trackColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = .12f), strokeWidth = 9.dp)
        Icon(Icons.Default.CheckCircle, null, tint = progressColor, modifier = Modifier.size(26.dp))
    }
}

@Composable
fun PostureIssueCard(issue: PostureIssue) {
    val severityColor = when (issue.severity) {
        SeverityLevel.MILD -> AppPalette.Success
        SeverityLevel.MODERATE -> AppPalette.Warning
        SeverityLevel.SEVERE -> AppPalette.Danger
    }
    SurfaceCard(containerColor = MaterialTheme.colorScheme.surface) {
        Row(verticalAlignment = Alignment.Top) {
            Box(Modifier.size(36.dp).background(severityColor.copy(alpha = .13f), CircleShape), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Straighten, null, tint = severityColor, modifier = Modifier.size(19.dp))
            }
            Spacer(Modifier.width(UiTokens.SpaceMd))
            Column(modifier = Modifier.weight(1f)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(issue.type.displayName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    SeverityBadge(issue.severity)
                }
                Spacer(Modifier.height(6.dp))
                Text(issue.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                Text(issue.suggestion, style = MaterialTheme.typography.bodySmall, color = severityColor, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
fun SeverityBadge(severity: SeverityLevel) {
    val color = when (severity) {
        SeverityLevel.MILD -> AppPalette.Success
        SeverityLevel.MODERATE -> AppPalette.Warning
        SeverityLevel.SEVERE -> AppPalette.Danger
    }
    StatusPill(severity.displayName, containerColor = color.copy(alpha = .14f), contentColor = color)
}

@Composable
fun RecommendationCard(recommendation: String) {
    SurfaceCard(containerColor = MaterialTheme.colorScheme.surface) {
        Row(verticalAlignment = Alignment.Top) {
            Icon(Icons.Default.CheckCircle, null, tint = AppPalette.Success, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(UiTokens.SpaceMd))
            Text(recommendation, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun BookRehabilitationButton(navController: NavController) {
    PrimaryButton(text = "预约康复师，获得个性化方案", onClick = { navController.navigate(Screen.Booking.route) })
}

fun getMockIssues(): List<PostureIssue> = listOf(
    PostureIssue(PostureIssueType.HIGH_SHOULDER, SeverityLevel.MODERATE, "左肩比右肩高约1.5cm，可能与长期单肩背包有关", "肩部", "建议调整背包习惯，进行肩部平衡训练"),
    PostureIssue(PostureIssueType.ANTERIOR_PELVIC_TILT, SeverityLevel.MILD, "骨盆前倾角度略大，约12度（正常范围8-10度）", "骨盆", "加强核心肌群训练，拉伸髋屈肌"),
    PostureIssue(PostureIssueType.FORWARD_HEAD, SeverityLevel.MODERATE, "头部前倾约3cm，常见于长期使用电脑人群", "颈部", "调整电脑屏幕高度，进行颈部后缩训练"),
    PostureIssue(PostureIssueType.ROUND_SHOULDER, SeverityLevel.MILD, "双肩内旋角度偏大，胸肌紧张", "肩背部", "拉伸胸肌，强化背部肌群")
)

fun getMockRecommendations(): List<String> = listOf(
    "每天进行15分钟的颈部拉伸训练，缓解头前倾问题",
    "使用记忆棉腰垫改善坐姿，减少骨盆前倾",
    "每周进行3次核心肌群训练，增强腹部和背部力量",
    "避免长时间保持同一姿势，每45分钟起身活动"
)
