package com.yuandl.health.platform.ui.screens.dashboard
import com.yuandl.health.platform.ui.theme.AppPalette

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.yuandl.health.platform.data.model.*
import com.yuandl.health.platform.data.repository.PlatformUpgradeRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EfficacyDashboardScreen(navController: NavController) {
    val funnel = PlatformUpgradeRepository.demoMonitoringFunnel
    val benchmarks = PlatformUpgradeRepository.demoRetentionBenchmarks
    val user = PlatformUpgradeRepository.demoUserProfilesV2.first()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("康复进展", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "返回")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { HealthSummaryCard(user) }
            item { ActivityFunnelCard(funnel) }
            item { RetentionBenchmarkCard(benchmarks) }
        }
    }
}

@Composable
private fun HealthSummaryCard(user: UserProfileV2) {
    Card(shape = RoundedCornerShape(16.dp), elevation = CardDefaults.cardElevation(2.dp)) {
        Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Favorite, null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Text("健康数据总览", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            }
            Spacer(Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                HealthStat("疼痛改善", "${(user.stats.painImprovementRate * 100).toInt()}%", AppPalette.Success)
                HealthStat("累计打卡", "${user.stats.totalCheckIns}天", AppPalette.Info)
                HealthStat("治疗时长", "${user.stats.totalTreatmentHours.toInt()}h", AppPalette.Warning)
                HealthStat("体态改善", "+${user.stats.postureScoreChange}%", AppPalette.Purple)
            }
        }
    }
}

@Composable
private fun HealthStat(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge, color = color)
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ActivityFunnelCard(funnel: ServiceFunnelReport) {
    Card(shape = RoundedCornerShape(16.dp), elevation = CardDefaults.cardElevation(2.dp)) {
        Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.BarChart, null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Text("活动参与漏斗 ${funnel.date}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            }
            Spacer(Modifier.height(16.dp))
            val steps = listOf(
                "注册" to funnel.totalRegistrations, "自测" to funnel.selfTestCompleted,
                "预约" to funnel.bookingCreated, "到店" to funnel.inStoreVisit, "持续" to funnel.treatmentSigned
            )
            val maxVal = steps.maxOf { it.second }.toFloat()
            steps.forEach { (label, count) ->
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Text(label, modifier = Modifier.width(40.dp), style = MaterialTheme.typography.bodyMedium)
                    LinearProgressIndicator(
                        progress = count.toFloat() / maxVal,
                        modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(count.toString(), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(12.dp))
            funnel.conversionRates.forEach { (desc, rate) ->
                Text("$desc：${(rate * 100).toInt()}%", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun RetentionBenchmarkCard(benchmarks: List<RetentionBenchmark>) {
    Card(shape = RoundedCornerShape(16.dp), elevation = CardDefaults.cardElevation(2.dp)) {
        Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Star, null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Text("用户活跃度基准", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            }
            Spacer(Modifier.height(12.dp))
            benchmarks.forEach { b ->
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(b.metric, style = MaterialTheme.typography.bodyMedium)
                        Text("目标：${(b.phase2Target * 100).toInt()}%", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    }
                    LinearProgressIndicator(
                        progress = b.phase1Target.toFloat() / b.phase2Target.toFloat(),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                    )
                }
            }
        }
    }
}