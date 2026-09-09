package com.yuandl.health.platform.data.model

data class UserJourneyNode(
    val nodeId: String,
    val nodeName: String,
    val stage: JourneyStage,
    val entryCriteria: String? = null,
    val exitCriteria: String? = null,
    val expectedDurationHours: Int = 0,
    val slaThresholds: Map<String, Int> = emptyMap(),
    val handoverNextNodes: List<String> = emptyList()
)

enum class JourneyStage(val displayName: String) {
    ACQUISITION("引流层"),
    SELF_TEST("自测层"),
    EVALUATION("评估层"),
    PLAN("方案层"),
    TREATMENT("治疗层"),
    TRACKING("跟踪层"),
    REASSESSMENT("复评层"),
    RETENTION("沉淀层")
}

data class ServiceNodeSpec(
    val nodeId: String,
    val nodeName: String,
    val currentStatus: NodeStatus,
    val specRequirements: String,
    val optimizationAction: String
)

enum class NodeStatus(val displayName: String) {
    OK("已就绪"),
    NEED_OPTIMIZATION("需优化"),
    MISSING("缺失")
}

data class MonitoringMetric(
    val metricId: String,
    val metricName: String,
    val journeyStage: String,
    val currentValue: Double,
    val normalRange: MetricRange,
    val yellowThreshold: Double,
    val redThreshold: Double,
    val alertLevel: AlertLevel = AlertLevel.NORMAL,
    val lastUpdated: String
)

data class MetricRange(
    val min: Double,
    val max: Double,
    val unit: String
)

enum class AlertLevel(val displayName: String, val colorHex: String) {
    NORMAL("正常", "#34A853"),
    YELLOW("黄色预警", "#FBBC04"),
    RED("红色预警", "#EA4335")
}

data class AnomalyAlert(
    val alertId: String,
    val metricId: String,
    val metricName: String,
    val currentValue: Double,
    val triggerThreshold: Double,
    val alertLevel: AlertLevel,
    val triggeredAt: String,
    val affectedUsers: List<String> = emptyList(),
    val recommendedAction: String,
    val isResolved: Boolean = false,
    val resolvedAt: String? = null
)

data class ServiceFunnelReport(
    val date: String,
    val totalRegistrations: Int,
    val selfTestCompleted: Int,
    val bookingCreated: Int,
    val inStoreVisit: Int,
    val treatmentSigned: Int,
    val complianceRate: Double,
    val conversionRates: Map<String, Double>
)

data class CommunityProgram(
    val id: String,
    val name: String,
    val type: CommunityProgramType,
    val frequency: String,
    val targetSegment: String,
    val maxParticipants: Int,
    val contentDesign: String,
    val kpis: CommunityKpi,
    val isActive: Boolean = true
)

enum class CommunityProgramType(val displayName: String) {
    CHALLENGE("体态/康复挑战"),
    WORKSHOP("线下工作坊"),
    STORY_SHARING("康复故事会"),
    HEALTH_DAY("企业健康日"),
    STAR_RECOGNITION("月度之星")
}

data class CommunityKpi(
    val completionRateTarget: Double,
    val conversionRateTarget: Double,
    val satisfactionTarget: Double,
    val interactionRateTarget: Double
)

data class CommunityGroup(
    val id: String,
    val name: String,
    val groupType: GroupType,
    val maxSize: Int,
    val currentSize: Int,
    val operationRules: String,
    val conversionGoal: String
)

enum class GroupType(val displayName: String) {
    NEW_USER_ONBOARDING("新用户引导群"),
    POSTURE_CHALLENGE("体态矫正打卡群"),
    SPORTS_INJURY("运动损伤交流群"),
    VIP_EXCLUSIVE("VIP专属群")
}

data class RetentionBenchmark(
    val metric: String,
    val currentBaseline: Double,
    val phase1Target: Double,
    val phase2Target: Double,
    val measurementMethod: String
)

data class ImplementationPhase(
    val phaseNumber: Int,
    val phaseName: String,
    val duration: String,
    val tasks: List<PhaseTask>,
    val deliverables: List<String>,
    val kpiTargets: Map<String, String>
)

data class PhaseTask(
    val taskId: String,
    val taskName: String,
    val responsibleTeam: String,
    val priority: Int,
    val dependencies: List<String> = emptyList()
)

data class ValidationChecklist(
    val validationType: ValidationType,
    val items: List<ValidationItem>
)

enum class ValidationType(val displayName: String) {
    USER_RESEARCH("用户调研验证"),
    PROCESS_TESTING("流程测试验证"),
    PROFESSIONAL_STANDARD("专业标准校验")
}

data class ValidationItem(
    val method: String,
    val sampleSize: String,
    val acceptanceCriteria: String,
    val status: ValidationItemStatus = ValidationItemStatus.PENDING,
    val result: String? = null
)

enum class ValidationItemStatus(val displayName: String) {
    PENDING("待验证"),
    IN_PROGRESS("验证中"),
    PASSED("已通过"),
    FAILED("未通过")
}

data class ServiceQualityScorecard(
    val totalScore: Double,
    val onlineConsultScore: Double,
    val offlineTreatmentScore: Double,
    val communityScore: Double,
    val aiAccuracyScore: Double,
    val complianceScore: Double,
    val npsScore: Int,
    val evaluationDate: String
)