package com.yuandl.health.platform.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object PostureTest : Screen("posture_test")
    object PostureReport : Screen("posture_report")
    object PainRecord : Screen("pain_record")
    object RehabilitationCheckIn : Screen("rehab_check_in")
    object Booking : Screen("booking")
    object BookingHistory : Screen("booking_history")
    object BookingDetail : Screen("booking_detail/{bookingId}") {
        fun createRoute(bookingId: String) = "booking_detail/$bookingId"
    }
    object Mall : Screen("mall")
    object ProductDetail : Screen("product_detail/{productId}") {
        fun createRoute(productId: String) = "product_detail/$productId"
    }
    object Cart : Screen("cart")
    object Checkout : Screen("checkout")
    object OrderList : Screen("order_list")
    object OrderDetail : Screen("order_detail/{orderId}") {
        fun createRoute(orderId: String) = "order_detail/$orderId"
    }
    object OnlineConsult : Screen("online_consult")
    object Community : Screen("community")
    object Profile : Screen("profile")
    object TherapistHome : Screen("therapist_home")
    object TherapistMonitoring : Screen("therapist_monitoring")
    object TherapistSchedule : Screen("therapist_schedule")
    object TherapistOperations : Screen("therapist_operations")
    object TherapistProfile : Screen("therapist_profile")
    object TherapistAssessments : Screen("therapist_assessments")
    object TherapistRecommendations : Screen("therapist_recommendations")
    object TherapistMallGuidance : Screen("therapist_mall_guidance")
    object TherapistAfterSales : Screen("therapist_after_sales")
    object TherapistStoreRegistration : Screen("therapist_store_registration")
    object EfficacyDashboard : Screen("efficacy_dashboard")
}
