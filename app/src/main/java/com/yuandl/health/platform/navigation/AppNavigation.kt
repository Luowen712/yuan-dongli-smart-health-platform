package com.yuandl.health.platform.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.yuandl.health.platform.data.model.AuthSession
import com.yuandl.health.platform.ui.screens.booking.BookingDetailScreen
import com.yuandl.health.platform.ui.screens.booking.BookingHistoryScreen
import com.yuandl.health.platform.ui.screens.booking.BookingScreen
import com.yuandl.health.platform.ui.screens.community.CommunityScreen
import com.yuandl.health.platform.ui.screens.consult.OnlineConsultScreen
import com.yuandl.health.platform.ui.screens.dashboard.EfficacyDashboardScreen
import com.yuandl.health.platform.ui.screens.home.HomeScreen
import com.yuandl.health.platform.ui.screens.mall.CartScreen
import com.yuandl.health.platform.ui.screens.mall.CheckoutScreen
import com.yuandl.health.platform.ui.screens.mall.MallScreen
import com.yuandl.health.platform.ui.screens.mall.OrderDetailScreen
import com.yuandl.health.platform.ui.screens.mall.OrderListScreen
import com.yuandl.health.platform.ui.screens.mall.ProductDetailScreen
import com.yuandl.health.platform.ui.screens.personal.PersonalServiceScreen
import com.yuandl.health.platform.ui.screens.posture.PostureReportScreen
import com.yuandl.health.platform.ui.screens.posture.PostureTestScreen
import com.yuandl.health.platform.ui.screens.profile.ProfileScreenV2

private val enterTransition = fadeIn(animationSpec = tween(250))
private val exitTransition = fadeOut(animationSpec = tween(200))

@Composable
fun AppNavigation(
    navController: NavHostController,
    session: AuthSession,
    onLogout: () -> Unit
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route,
        enterTransition = { enterTransition },
        exitTransition = { exitTransition },
        popEnterTransition = { enterTransition },
        popExitTransition = { exitTransition }
    ) {
        composable(Screen.Home.route) { HomeScreen(navController) }
        composable(Screen.PostureTest.route) { PostureTestScreen(navController) }
        composable(Screen.PostureReport.route) { PostureReportScreen(navController) }
        composable(Screen.PainRecord.route) { PersonalServiceScreen(navController, initialTab = 0) }
        composable(Screen.RehabilitationCheckIn.route) { PersonalServiceScreen(navController, initialTab = 2) }
        composable(Screen.Booking.route) { BookingScreen(navController, session) }
        composable(Screen.BookingHistory.route) { BookingHistoryScreen(navController, session) }
        composable(
            route = Screen.BookingDetail.route,
            arguments = listOf(navArgument("bookingId") { type = NavType.StringType })
        ) { entry ->
            BookingDetailScreen(
                navController = navController,
                bookingId = entry.arguments?.getString("bookingId").orEmpty(),
                session = session
            )
        }
        composable(Screen.Mall.route) { MallScreen(navController) }
        composable(
            route = Screen.ProductDetail.route,
            arguments = listOf(navArgument("productId") { type = NavType.StringType })
        ) { entry ->
            ProductDetailScreen(
                navController = navController,
                productId = entry.arguments?.getString("productId").orEmpty()
            )
        }
        composable(Screen.Cart.route) { CartScreen(navController) }
        composable(Screen.Checkout.route) { CheckoutScreen(navController, session.userId) }
        composable(Screen.OrderList.route) { OrderListScreen(navController, session.userId) }
        composable(
            route = Screen.OrderDetail.route,
            arguments = listOf(navArgument("orderId") { type = NavType.StringType })
        ) { entry ->
            OrderDetailScreen(
                navController = navController,
                orderId = entry.arguments?.getString("orderId").orEmpty(),
                userId = session.userId
            )
        }
        composable(Screen.OnlineConsult.route) { OnlineConsultScreen(navController) }
        composable(Screen.Community.route) { CommunityScreen(navController) }
        composable(Screen.Profile.route) {
            ProfileScreenV2(navController = navController, session = session, onLogout = onLogout)
        }
        composable(Screen.EfficacyDashboard.route) { EfficacyDashboardScreen(navController) }
    }
}
