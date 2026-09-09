package com.yuandl.health.platform.data.model

data class AiCalibrationRecord(
    val id: String,
    val calibrationStage: CalibrationStage,
    val sampleCount: Int,
    val detectionMetrics: List<DetectionMetric>,
    val totalMetrics: CalibrationSummary,
    val validatedBy: String,
    val validatedAt: String
)

enum class CalibrationStage(val displayName: String) {
    ALPHA("Alpha内测"),
    BETA("Beta公测"),
    PROFESSIONAL("专业标定"),
    PRODUCTION("正式发布")
}

data class DetectionMetric(
    val postureIssueType: PostureIssueType,
    val sampleCount: Int,
    val recallRate: Double,
    val precisionRate: Double,
    val falsePositiveRate: Double,
    val severityAccuracy: Double,
    val angleErrorDegrees: Double
)

data class CalibrationSummary(
    val averageRecall: Double,
    val averagePrecision: Double,
    val averageFalsePositive: Double,
    val averageSeverityAccuracy: Double,
    val averageAngleError: Double,
    val overallGrade: String
)

data class RehabilitationDataCollection(
    val userId: String,
    val dataChannels: List<DataChannel>,
    val collectionCompleteness: Double,
    val lastSyncTime: String
)

data class DataChannel(
    val channelName: String,
    val dataType: String,
    val collectionFrequency: String,
    val fields: List<String>,
    val status: DataChannelStatus,
    val latestValue: String? = null
)

enum class DataChannelStatus(val displayName: String) {
    ACTIVE("正常采集"),
    PARTIAL("部分缺失"),
    STALE("数据过期"),
    INACTIVE("未激活")
}

data class ComplianceQualityAudit(
    val auditId: String,
    val auditType: AuditType,
    val targetId: String,
    val targetType: String,
    val score: Double,
    val findings: List<String>,
    val correctiveActions: List<String>,
    val auditedBy: String,
    val auditedAt: String
)

enum class AuditType(val displayName: String) {
    THERAPIST_QUALIFICATION("康复师资质"),
    TREATMENT_STANDARDIZATION("治疗方案同质化"),
    REDFLAG_SCREENING("红旗征筛查"),
    EVIDENCE_COMPLIANCE("循证依从性"),
    DATA_QUALITY("数据质量"),
    PATIENT_SAFETY("患者安全")
}

data class SportsMedicineAdvisor(
    val id: String,
    val name: String,
    val specialization: String,
    val hospitalAffiliation: String,
    val academicTitle: String,
    val yearsOfExperience: Int,
    val isAvailable: Boolean = true
)

data class MdtConsultation(
    val id: String,
    val caseId: String,
    val patientName: String,
    val participants: List<String>,
    val disciplines: List<MdtDiscipline>,
    val consultationDate: String,
    val findings: String,
    val consensusPlan: String,
    val status: MdtStatus
)

enum class MdtDiscipline(val displayName: String) {
    ORTHOPEDICS("骨科"),
    SPORTS_MEDICINE("运动医学"),
    PHYSICAL_THERAPY("物理治疗"),
    REHABILITATION("康复医学"),
    NUTRITION("营养学"),
    SPORTS_PSYCHOLOGY("运动心理学")
}

enum class MdtStatus(val displayName: String) {
    SCHEDULED("已排期"),
    IN_PROGRESS("进行中"),
    COMPLETED("已完成"),
    CANCELLED("已取消")
}