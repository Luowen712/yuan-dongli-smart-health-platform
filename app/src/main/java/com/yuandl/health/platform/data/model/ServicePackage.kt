package com.yuandl.health.platform.data.model

data class ServicePackage(
    val id: String,
    val name: String,
    val code: String,
    val targetSegments: List<UserSegment>,
    val description: String,
    val contentItems: List<ServiceContentItem>,
    val pricing: PackagePricing,
    val eligibilityCriteria: String? = null,
    val conversionPath: List<ConversionStep>,
    val isActive: Boolean = true
)

data class ServiceContentItem(
    val type: ServiceContentType,
    val name: String,
    val quantity: Int,
    val unit: String,
    val description: String
)

enum class ServiceContentType(val displayName: String) {
    AI_POSTURE_TEST("AI体态自测"),
    ONLINE_CONSULT("线上问诊"),
    OFFLINE_EVALUATION("线下评估"),
    MANUAL_THERAPY("手法治疗"),
    INSTRUMENT_THERAPY("仪器治疗"),
    REHAB_TRAINING("康复训练"),
    VIDEO_GUIDANCE("视频指导"),
    COMMUNITY_CHECK_IN("社群打卡"),
    THERAPIST_ONLINE("康复师在线"),
    AUXILIARY_RENTAL("辅具租赁"),
    MDT_CONSULTATION("多学科会诊"),
    PAIN_DIARY("疼痛日记"),
    HEALTH_LECTURE("健康讲座"),
    ONSITE_SCREENING("上门筛查")
}

data class PackagePricing(
    val basePrice: Double,
    val billingCycle: BillingCycle,
    val platformCommission: Double,
    val therapistRevenue: Double,
    val promotionalPrice: Double? = null,
    val discountForBulk: Double? = null,
    val insuranceReimbursable: Boolean = false,
    val priceFeatures: List<String> = emptyList()
)

enum class BillingCycle(val displayName: String) {
    ONCE("单次"),
    MONTHLY("月付"),
    QUARTERLY("季付"),
    PER_STAGE("按阶段")
}

data class ConversionStep(
    val stepOrder: Int,
    val stepName: String,
    val entryPoint: String,
    val targetAction: String,
    val expectedConversionRate: Double,
    val keyCTAText: String
)

data class UserSubscribedPackage(
    val id: String,
    val userId: String,
    val packageId: String,
    val packageName: String,
    val subscribedAt: String,
    val expiryDate: String,
    val price: Double,
    val status: SubscribedStatus,
    val currentStage: Int = 1,
    val totalStages: Int = 1,
    val consumedQuota: Map<String, Int> = emptyMap(),
    val totalQuota: Map<String, Int> = emptyMap()
)

enum class SubscribedStatus(val displayName: String) {
    ACTIVE("生效中"),
    EXPIRED("已到期"),
    PAUSED("已暂停"),
    COMPLETED("已完成"),
    CANCELLED("已取消")
}

enum class ServicePriority(val displayName: String, val description: String) {
    P0("核心级", "高频发生+高付费意愿+差异化优势"),
    P1("重要级", "中频发生+可标准化+辅具联动"),
    P2("补充级", "低频发生+内容驱动+社区沉淀")
}

data class ServicePriorityConfig(
    val scenario: String,
    val priority: ServicePriority,
    val therapistUserRatio: Double,
    val monthlyFollowUp: Int,
    val resourceAllocation: String
)