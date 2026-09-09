package com.yuandl.health.platform.data.model

enum class StoreApprovalStatus(val displayName: String) {
    PENDING("待审核"),
    APPROVED("已通过"),
    REJECTED("已驳回")
}

data class TherapistDirectoryProfile(
    val id: String,
    val name: String,
    val title: String,
    val specialty: String,
    val experience: Int,
    val rating: Float,
    val fee: Double,
    val avatarHex: String,
    val serviceTypes: List<String>,
    val accountType: TherapistAccountType,
    val boundStoreIds: List<String> = emptyList(),
    val independentServiceAddress: String? = null,
    val independentServiceLabel: String? = null
)

data class StoreRegistrationApplication(
    val id: String,
    val storeName: String,
    val operatorName: String,
    val businessLicenseNo: String,
    val medicalLicenseNo: String,
    val contactPhone: String,
    val address: String,
    val submittedAt: String,
    val status: StoreApprovalStatus,
    val boundTherapistIds: List<String> = emptyList()
)

data class TherapistPermissionProfile(
    val identityLabel: String,
    val dataAccessScope: String,
    val orderPermission: String,
    val settlementPermission: String
)

data class ServedUser(
    val id: String,
    val name: String,
    val rehabStage: String,
    val painLevel: Int,
    val romScore: Int,
    val adherenceRate: Int,
    val orderStatus: String
)

data class AssessmentReportSummary(
    val userId: String,
    val userName: String,
    val channel: String,
    val reportDate: String,
    val painTrend: List<Int>,
    val romTrend: List<Int>
)

data class MonitoringAlert(
    val userName: String,
    val message: String,
    val level: String
)

data class WeeklyMonitoringReport(
    val weekLabel: String,
    val completionRate: Int,
    val adherenceRate: Int,
    val symptomImprovement: String
)

data class RehabSuggestionRecord(
    val title: String,
    val type: String,
    val publishTime: String,
    val targetUserName: String
)

data class AppointmentTask(
    val id: String,
    val userName: String,
    val serviceType: String,
    val scheduleTime: String,
    val status: String
)

data class ProductGuidance(
    val userName: String,
    val productName: String,
    val guidanceStatus: String,
    val orderStatus: String
)

data class AfterSalesLog(
    val userName: String,
    val issueType: String,
    val progress: String,
    val updatedAt: String
)

data class PricingRule(
    val serviceName: String,
    val targetGroup: String,
    val price: String,
    val commissionRate: String
)

data class CommissionSummary(
    val monthlyGross: String,
    val platformCommission: String,
    val netIncome: String
)

data class DigitalOverview(
    val bookings: Int,
    val plans: Int,
    val followUps: Int,
    val evaluations: Int,
    val ratings: Double
)

data class ComplianceMetric(
    val consentedUsers: Int,
    val storedIndicators: List<String>,
    val usageScope: String
)
