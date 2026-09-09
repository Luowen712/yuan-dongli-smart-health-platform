package com.yuandl.health.platform.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.yuandl.health.platform.data.model.AuthSession
import com.yuandl.health.platform.data.model.UserRole
import com.yuandl.health.platform.data.session.SessionManager
import com.yuandl.health.platform.navigation.AppNavigation
import com.yuandl.health.platform.navigation.Screen
import com.yuandl.health.platform.ui.components.FloatingNavigationBar
import com.yuandl.health.platform.ui.components.NavigationItemSpec
import com.yuandl.health.platform.ui.components.UiTokens
import com.yuandl.health.platform.ui.screens.auth.LoginScreen
import com.yuandl.health.platform.ui.screens.auth.RegisterScreen
import com.yuandl.health.platform.ui.screens.therapist.TherapistMainScreen
import kotlinx.coroutines.launch

@Composable
fun MainScreen() {
    val coroutineScope = rememberCoroutineScope()
    val isReady by SessionManager.isReady.collectAsState()
    val session by SessionManager.sessionState.collectAsState()

    when {
        !isReady -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        session == null -> {
            val authNavController = rememberNavController()
            NavHost(
                navController = authNavController,
                startDestination = "login"
            ) {
                composable("login") {
                    LoginScreen(
                        onNavigateToRegister = { authNavController.navigate("register") }
                    )
                }
                composable("register") {
                    RegisterScreen(
                        onBackToLogin = { authNavController.popBackStack() },
                        onRegisterSuccess = { session ->
                            coroutineScope.launch { SessionManager.saveSession(session) }
                        }
                    )
                }
            }
        }
        session?.role == UserRole.THERAPIST -> TherapistMainScreen(
            session = session!!,
            onLogout = { coroutineScope.launch { SessionManager.clearSession() } }
        )
        else -> UserMainScreen(
            session = session!!,
            onLogout = { coroutineScope.launch { SessionManager.clearSession() } }
        )
    }
}

@Composable
private fun UserMainScreen(session: AuthSession, onLogout: () -> Unit) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: Screen.Home.route

    val items = listOf(
        NavigationItemSpec("首页", Icons.Default.Home, Screen.Home.route),
        NavigationItemSpec("评估", Icons.Default.SelfImprovement, Screen.PostureTest.route),
        NavigationItemSpec("预约", Icons.Default.CalendarMonth, Screen.Booking.route),
        NavigationItemSpec("发现", Icons.Default.Explore, Screen.Community.route),
        NavigationItemSpec("我的", Icons.Default.AccountCircle, Screen.Profile.route)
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
        Box(modifier = Modifier.padding(innerPadding)) {
            AppNavigation(navController = navController, session = session, onLogout = onLogout)
        }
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
        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
