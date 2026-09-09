package com.yuandl.health.platform.ui.screens.therapist

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.MedicalInformation
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.ReportGmailerrorred
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.VideoCall
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.yuandl.health.platform.data.model.AuthSession
import com.yuandl.health.platform.data.model.Booking
import com.yuandl.health.platform.data.model.UserRole
import com.yuandl.health.platform.data.repository.TherapistBusinessRepository
import com.yuandl.health.platform.data.repository.TherapistPortalRepository
import com.yuandl.health.platform.navigation.Screen
import com.yuandl.health.platform.ui.components.FloatingNavigationBar
import com.yuandl.health.platform.ui.components.IconContainer
import com.yuandl.health.platform.ui.components.NavigationItemSpec
import com.yuandl.health.platform.ui.components.PressScale
import com.yuandl.health.platform.ui.components.SectionHeader
import com.yuandl.health.platform.ui.components.SurfaceCard
import com.yuandl.health.platform.ui.components.UiTokens
import com.yuandl.health.platform.ui.components.rememberPressState

@Composable
fun TherapistMainScreen(
    session: AuthSession,
    onLogout: () -> Unit
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: Screen.TherapistHome.route

    val items = listOf(
        NavigationItemSpec("工作台", Icons.Default.LocalHospital, Screen.TherapistHome.route),
        NavigationItemSpec("监测", Icons.Default.MonitorHeart, Screen.TherapistMonitoring.route),
        NavigationItemSpec("预约", Icons.Default.Schedule, Screen.TherapistSchedule.route),
        NavigationItemSpec("经营", Icons.Default.Payments, Screen.TherapistOperations.route),
        NavigationItemSpec("我的", Icons.Default.AccountCircle, Screen.TherapistProfile.route)
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            FloatingNavigationBar(
                items = items,
                currentRoute = currentRoute,
                onNavigate = { route -> navigateTo(navController, route) }
            )
        }
    ) { innerPadding ->
        TherapistNavigation(
            navController = navController,
            session = session,
            onLogout = onLogout,
            innerPadding = innerPadding
        )
    }
}

@Composable
private fun TherapistNavigation(
    navController: NavHostController,
    session: AuthSession,
    onLogout: () -> Unit,
    innerPadding: PaddingValues
) {
    NavHost(
        navController = navController,
        startDestination = Screen.TherapistHome.route,
        modifier = Modifier.padding(innerPadding),
        enterTransition = { fadeIn(animationSpec = tween(250)) },
        exitTransition = { fadeOut(animationSpec = tween(200)) },
        popEnterTransition = { fadeIn(animationSpec = tween(250)) },
        popExitTransition = { fadeOut(animationSpec = tween(200)) }
    ) {
        composable(Screen.TherapistHome.route) {
            TherapistHomeScreen(session, navController)
        }
        composable(Screen.TherapistMonitoring.route) {
            RoleProtectedContent(session, UserRole.THERAPIST) {
                TherapistMonitoringScreen(session)
            }
        }
        composable(Screen.TherapistSchedule.route) {
            RoleProtectedContent(session, UserRole.THERAPIST) {
                TherapistScheduleScreen(session)
            }
        }
        composable(Screen.TherapistOperations.route) {
            RoleProtectedContent(session, UserRole.THERAPIST) {
                TherapistOperationsScreen(session)
            }
        }
        composable(Screen.TherapistProfile.route) {
            RoleProtectedContent(session, UserRole.THERAPIST) {
                TherapistProfileScreen(session, onLogout)
            }
        }
        composable(Screen.TherapistAssessments.route) {
            RoleProtectedContent(session, UserRole.THERAPIST) {
                TherapistAssessmentsScreen(session, navController)
            }
        }
        composable(Screen.TherapistRecommendations.route) {
            RoleProtectedContent(session, UserRole.THERAPIST) {
                TherapistRecommendationsScreen(session, navController)
            }
        }
        composable(Screen.TherapistMallGuidance.route) {
            RoleProtectedContent(session, UserRole.THERAPIST) {
                TherapistMallGuidanceScreen(session, navController)
            }
        }
        composable(Screen.TherapistAfterSales.route) {
            RoleProtectedContent(session, UserRole.THERAPIST) {
                TherapistAfterSalesScreen(session, navController)
            }
        }
        composable(Screen.TherapistStoreRegistration.route) {
            RoleProtectedContent(session, UserRole.THERAPIST) {
                TherapistStoreRegistrationScreen(session, navController)
            }
        }
    }
}

@Composable
private fun RoleProtectedContent(
    session: AuthSession,
    requiredRole: UserRole,
    content: @Composable () -> Unit
) {
    if (session.role == requiredRole) {
        content()
    } else {
        AccessDeniedScreen(requiredRole)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TherapistHomeScreen(
    session: AuthSession,
    navController: NavHostController
) {
    val servedUsers = TherapistPortalRepository.getServedUsers(session.serviceUserIds)
    val alerts = TherapistPortalRepository.getMonitoringAlerts(session.serviceUserIds)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("康复师工作台", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                actions = {
                    IconButton(onClick = { navController.navigate(Screen.TherapistProfile.route) }) {
                        Icon(
                            Icons.Default.AccountCircle,
                            contentDescription = "康复师中心",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = UiTokens.ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(UiTokens.SectionSpacing)
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            SummaryHeader(
                title = "欢迎回来，${session.displayName}",
                subtitle = "服务用户 ${servedUsers.size} 人 · 重点预警 ${alerts.size} 条"
            )

            OverviewMetricRow(
                metrics = listOf(
                    "本周评估" to "12份",
                    "待处理预约" to "8项",
                    "商城指导" to "6单"
                )
            )

            SectionHeader(title = "核心模块")

            ModuleEntryCard("评估结果查看", "筛选/导出用户评估报告与趋势变化", Icons.Default.Analytics) {
                navController.navigate(Screen.TherapistAssessments.route)
            }

            ModuleEntryCard("个性化建议生成", "模板化+自定义康复指导方案推送", Icons.Outlined.EditNote) {
                navController.navigate(Screen.TherapistRecommendations.route)
            }

            ModuleEntryCard("门店注册与审核", "提交门店主体资质，审核通过后绑定所属康复师", Icons.Default.Inventory2) {
                navController.navigate(Screen.TherapistStoreRegistration.route)
            }

            ModuleEntryCard("商城使用指导", "推荐器械并查看订单状态，辅助答疑", Icons.Default.ShoppingBag) {
                navController.navigate(Screen.TherapistMallGuidance.route)
            }

            ModuleEntryCard("售后跟进保障", "随访提醒、纠纷协调与处理日志", Icons.Default.SupportAgent) {
                navController.navigate(Screen.TherapistAfterSales.route)
            }

            AlertPanel(alerts = alerts)

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TherapistMonitoringScreen(session: AuthSession) {
    val servedUsers = TherapistPortalRepository.getServedUsers(session.serviceUserIds)
    val weeklyReports = TherapistPortalRepository.getWeeklyReports()
    val alerts = TherapistPortalRepository.getMonitoringAlerts(session.serviceUserIds)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("康复监测看板", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = UiTokens.ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(UiTokens.SectionSpacing)
        ) {
            item { SummaryHeader("实时同步监测", "自动汇总打卡完成率、训练依从度与症状反馈") }
            items(servedUsers) { user ->
                DataCard(
                    title = user.name,
                    subtitle = "${user.rehabStage} | 疼痛等级 ${user.painLevel} | 关节活动度 ${user.romScore}",
                    trailing = "依从度 ${user.adherenceRate}%"
                )
            }
            item { SectionHeader(title = "康复阶段周报") }
            items(weeklyReports) { report ->
                DataCard(
                    title = report.weekLabel,
                    subtitle = "打卡完成率 ${report.completionRate}% · 训练依从度 ${report.adherenceRate}%",
                    trailing = report.symptomImprovement
                )
            }
            item { AlertPanel(alerts) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TherapistAssessmentsScreen(
    session: AuthSession,
    navController: NavHostController
) {
    val reports = TherapistPortalRepository.getAssessmentReports(session.serviceUserIds)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("评估结果查看", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回", tint = MaterialTheme.colorScheme.onSurface)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = UiTokens.ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(UiTokens.SectionSpacing)
        ) {
            item { SummaryHeader("可视化评估面板", "支持按用户、渠道、时间筛选并导出报告") }
            item {
                OverviewMetricRow(
                    metrics = listOf("线上评估" to "7份", "线下评估" to "5份", "支持导出" to "PDF/CSV")
                )
            }
            items(reports) { report ->
                DataCard(
                    title = "${report.userName} · ${report.channel}",
                    subtitle = "疼痛趋势 ${report.painTrend.joinToString(" > ")}",
                    trailing = "ROM ${report.romTrend.joinToString(" > ")}"
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TherapistRecommendationsScreen(
    session: AuthSession,
    navController: NavHostController
) {
    val records = TherapistPortalRepository.getSuggestionRecords(session.serviceUserIds)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("个性化康复建议", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回", tint = MaterialTheme.colorScheme.onSurface)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = UiTokens.ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(UiTokens.SectionSpacing)
        ) {
            item { SummaryHeader("模板化+自定义建议工具", "支持文字、视频指导方案生成与推送留痕") }
            item {
                ModuleEntryCard("建议模板库", "慢性疼痛、术后康复、运动损伤、体态矫正", Icons.Default.MedicalInformation) {}
            }
            items(records) { record ->
                DataCard(
                    title = record.title,
                    subtitle = "${record.targetUserName} · ${record.type}",
                    trailing = record.publishTime
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TherapistScheduleScreen(session: AuthSession) {
    val syncedBookings by TherapistBusinessRepository.bookings.collectAsState()
    val appointments = syncedBookings.filter { it.therapistId == session.userId }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("预约与线上评估", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = UiTokens.ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(UiTokens.SectionSpacing)
        ) {
            item {
                SummaryHeader(
                    "预约排班处理",
                    "与普通用户端预约状态双向同步，可在线确认、改期、取消并即时回传。"
                )
            }
            item {
                ModuleEntryCard("线上评估连线工具", "音视频进入、实时记录疼痛和 ROM 指标", Icons.Default.VideoCall) {}
            }
            if (appointments.isEmpty()) {
                item {
                    DataCard("暂无待处理预约", "当前没有分配到该账号的预约订单", "已同步")
                }
            } else {
                items(appointments) { booking ->
                    TherapistBookingCard(
                        booking = booking,
                        onConfirm = { TherapistBusinessRepository.confirmBooking(booking.id) },
                        onReschedule = { TherapistBusinessRepository.rescheduleBooking(booking.id) },
                        onCancel = { TherapistBusinessRepository.cancelBooking(booking.id) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TherapistMallGuidanceScreen(
    session: AuthSession,
    navController: NavHostController
) {
    val guidanceList = TherapistPortalRepository.getProductGuidance(session.serviceUserIds)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("商城使用指导", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回", tint = MaterialTheme.colorScheme.onSurface)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = UiTokens.ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(UiTokens.SectionSpacing)
        ) {
            item { SummaryHeader("康复器械服务入口", "支持器材推荐、订单同步与使用答疑") }
            items(guidanceList) { item ->
                DataCard(
                    title = "${item.userName} · ${item.productName}",
                    subtitle = item.guidanceStatus,
                    trailing = item.orderStatus
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TherapistAfterSalesScreen(
    session: AuthSession,
    navController: NavHostController
) {
    val logs = TherapistPortalRepository.getAfterSalesLogs(session.serviceUserIds)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("售后跟进与保障", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回", tint = MaterialTheme.colorScheme.onSurface)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = UiTokens.ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(UiTokens.SectionSpacing)
        ) {
            item { SummaryHeader("服务随访与纠纷协调", "自动推送跟进任务并记录完整处理日志") }
            items(logs) { log ->
                DataCard(
                    title = "${log.userName} · ${log.issueType}",
                    subtitle = log.progress,
                    trailing = log.updatedAt
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TherapistOperationsScreen(session: AuthSession) {
    val pricingRules = TherapistPortalRepository.getPricingRules()
    val commission = TherapistPortalRepository.getCommissionSummary()
    val digitalOverview = TherapistPortalRepository.getDigitalOverview()
    val complianceMetric = TherapistPortalRepository.getComplianceMetric(session.serviceUserIds)
    val permissionProfile = TherapistPortalRepository.getPermissionProfile(session)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("商业化与数字化管理", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = UiTokens.ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(UiTokens.SectionSpacing)
        ) {
            item { SummaryHeader("平台经营中台", "定价、抽成、服务流程与合规数据应用一体化") }
            item {
                DataCard(
                    title = "当前收益权限",
                    subtitle = permissionProfile.settlementPermission,
                    trailing = "已开通"
                )
            }
            item {
                OverviewMetricRow(
                    metrics = listOf(
                        "毛收入" to commission.monthlyGross,
                        "平台抽成" to commission.platformCommission,
                        "净收入" to commission.netIncome
                    )
                )
            }
            item { SectionHeader(title = "服务商业化体系") }
            items(pricingRules) { rule ->
                DataCard(
                    title = rule.serviceName,
                    subtitle = "${rule.targetGroup} · ${rule.price}",
                    trailing = "抽成 ${rule.commissionRate}"
                )
            }
            item { SectionHeader(title = "数字化管理系统") }
            item {
                OverviewMetricRow(
                    metrics = listOf(
                        "预约排班" to digitalOverview.bookings.toString(),
                        "康复计划" to digitalOverview.plans.toString(),
                        "随访提醒" to digitalOverview.followUps.toString()
                    )
                )
            }
            item {
                DataCard(
                    title = "服务评价",
                    subtitle = "电子评估 ${digitalOverview.evaluations} 份，平均评分 ${digitalOverview.ratings}",
                    trailing = "自动提醒已开启"
                )
            }
            item { SectionHeader(title = "合规化数据应用") }
            item {
                DataCard(
                    title = "授权用户数 ${complianceMetric.consentedUsers}",
                    subtitle = complianceMetric.storedIndicators.joinToString("、"),
                    trailing = complianceMetric.usageScope
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TherapistProfileScreen(
    session: AuthSession,
    onLogout: () -> Unit
) {
    var showLogoutDialog by remember { mutableStateOf(false) }
    val boundStores = TherapistBusinessRepository.getStoresByIds(session.boundStoreIds)
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("康复师中心", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                SummaryHeader(
                    title = session.displayName,
                    subtitle = "账号：${session.username} · 已绑定服务用户 ${session.serviceUserIds.size} 人"
                )
            }
            item { DataCard("权限隔离", "数据访问范围与操作权限控制", "已启用") }
            item { DataCard("订单管理", "查看与管理服务用户的预约订单", "管理") }
            item {
                DataCard(
                    "门店绑定",
                    if (boundStores.isEmpty()) "尚未绑定门店，可正常接收与管理预约订单。" else boundStores.joinToString("、") { it.name },
                    if (boundStores.isEmpty()) "未绑定" else "已绑定 ${boundStores.size} 家"
                )
            }
            item { DataCard("数据授权", if (session.complianceGranted) "已获得用户授权，可用于服务优化分析" else "未获得授权", "合规校验") }
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = { showLogoutDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Icon(Icons.Default.Logout, contentDescription = null)
                    Spacer(modifier = Modifier.size(8.dp))
                    Text("退出登录")
                }
            }
            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("确认退出") },
            text = { Text("确定要退出登录吗？") },
            confirmButton = {
                TextButton(onClick = {
                    showLogoutDialog = false
                    onLogout()
                }) {
                    Text("确定", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("取消")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TherapistStoreRegistrationScreen(
    session: AuthSession,
    navController: NavHostController
) {
    val applications by TherapistBusinessRepository.storeApplications.collectAsState()
    var storeName by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var businessLicenseNo by remember { mutableStateOf("") }
    var medicalLicenseNo by remember { mutableStateOf("") }
    var contactPhone by remember { mutableStateOf("") }
    val myApplications = applications.filter { it.boundTherapistIds.contains(session.userId) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("门店注册与审核", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回", tint = MaterialTheme.colorScheme.onSurface)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = UiTokens.ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(UiTokens.SectionSpacing)
        ) {
            item {
                SummaryHeader(
                    "门店主体注册通道",
                    "提交门店主体资质申请，审核通过后绑定所属康复师，可继续提交新增门店或查看审核进度。"
                )
            }
            item {
                OutlinedTextField(value = storeName, onValueChange = { storeName = it }, label = { Text("门店名称") }, modifier = Modifier.fillMaxWidth())
            }
            item {
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("门店地址") }, modifier = Modifier.fillMaxWidth())
            }
            item {
                OutlinedTextField(value = businessLicenseNo, onValueChange = { businessLicenseNo = it }, label = { Text("营业执照号") }, modifier = Modifier.fillMaxWidth())
            }
            item {
                OutlinedTextField(value = medicalLicenseNo, onValueChange = { medicalLicenseNo = it }, label = { Text("医疗/康复资质编号") }, modifier = Modifier.fillMaxWidth())
            }
            item {
                OutlinedTextField(value = contactPhone, onValueChange = { contactPhone = it }, label = { Text("联系电话") }, modifier = Modifier.fillMaxWidth())
            }
            item {
                Button(
                    onClick = {
                        TherapistBusinessRepository.submitStoreRegistration(
                            session = session,
                            storeName = storeName,
                            address = address,
                            businessLicenseNo = businessLicenseNo,
                            medicalLicenseNo = medicalLicenseNo,
                            contactPhone = contactPhone
                        )
                        storeName = ""
                        address = ""
                        businessLicenseNo = ""
                        medicalLicenseNo = ""
                        contactPhone = ""
                    },
                    enabled = storeName.isNotBlank() &&
                        address.isNotBlank() &&
                        businessLicenseNo.isNotBlank() &&
                        medicalLicenseNo.isNotBlank() &&
                        contactPhone.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("提交实名认证与准入审核")
                }
            }
            item {
                SectionHeader(title = "我的门店注册记录")
            }
            if (myApplications.isEmpty()) {
                item {
                    DataCard("暂无注册记录", "提交门店资料后，这里会显示审核状态与已绑定康复师情况。", "待提交")
                }
            } else {
                items(myApplications) { application ->
                    DataCard(
                        title = application.storeName,
                        subtitle = "${application.address} · 资质 ${application.businessLicenseNo}",
                        trailing = application.status.displayName
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryHeader(title: String, subtitle: String) {
    SurfaceCard(
        shape = RoundedCornerShape(20.dp),
        containerColor = MaterialTheme.colorScheme.primaryContainer
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(subtitle, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f))
        }
    }
}

@Composable
private fun OverviewMetricRow(metrics: List<Pair<String, String>>) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        metrics.forEach { metric ->
            SurfaceCard(
                modifier = Modifier.weight(1f),
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(UiTokens.CardRadiusSmall)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(metric.second, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(metric.first, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun ModuleEntryCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    val pressed = rememberPressState()
    SurfaceCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.surface,
        onClick = { pressed.value = true; onClick() }
    ) {
        PressScale(pressed = pressed.value) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconContainer(icon = icon)
                Spacer(modifier = Modifier.size(12.dp))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                }
                Icon(Icons.Default.ChevronRight, contentDescription = null)
            }
        }
    }
}

@Composable
private fun DataCard(title: String, subtitle: String, trailing: String) {
    SurfaceCard(containerColor = MaterialTheme.colorScheme.surface) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(trailing, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun TherapistBookingCard(
    booking: Booking,
    onConfirm: () -> Unit,
    onReschedule: () -> Unit,
    onCancel: () -> Unit
) {
    SurfaceCard(containerColor = MaterialTheme.colorScheme.surface) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("${booking.userName} · ${booking.serviceType}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("${booking.date} ${booking.timeSlot} · ${booking.serviceLocationLabel}")
            Text("状态：${booking.status.displayName}", color = MaterialTheme.colorScheme.primary)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = onConfirm, enabled = booking.status == com.yuandl.health.platform.data.model.BookingStatus.PENDING) {
                    Text("确认")
                }
                TextButton(
                    onClick = onReschedule,
                    enabled = booking.status != com.yuandl.health.platform.data.model.BookingStatus.CANCELLED
                ) {
                    Text("改期")
                }
                TextButton(
                    onClick = onCancel,
                    enabled = booking.status != com.yuandl.health.platform.data.model.BookingStatus.CANCELLED
                ) {
                    Text("取消")
                }
            }
        }
    }
}

@Composable
private fun AlertPanel(alerts: List<com.yuandl.health.platform.data.model.MonitoringAlert>) {
    SurfaceCard(containerColor = MaterialTheme.colorScheme.errorContainer) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.ReportGmailerrorred, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                Spacer(modifier = Modifier.size(8.dp))
                Text("异常提醒", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            if (alerts.isEmpty()) {
                Text("当前暂无异常提醒")
            } else {
                alerts.forEachIndexed { index, alert ->
                    Text("${alert.level}风险 · ${alert.userName}：${alert.message}")
                    if (index < alerts.lastIndex) {
                        Divider()
                    }
                }
            }
        }
    }
}

@Composable
private fun AccessDeniedScreen(requiredRole: UserRole) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("当前账号无权访问此页面，仅 ${requiredRole.displayName} 可使用。")
    }
}

private fun navigateTo(navController: NavHostController, route: String) {
    val currentRoute = navController.currentBackStackEntry?.destination?.route
    if (currentRoute == route) return

    val targetInBackStack = navController.currentBackStack.value.any {
        it.destination.route == route
    }

    // 目标 tab 根已存在于返回栈中（例如在它的子页面里点底部导航）：
    // 直接弹回该 tab 根即可，避免 popUpTo + restoreState 把子页面错误恢复回来
    if (targetInBackStack) {
        navController.popBackStack(route, inclusive = false)
        return
    }

    navController.navigate(route) {
        popUpTo(navController.graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}
