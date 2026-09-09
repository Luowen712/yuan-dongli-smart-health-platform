package com.yuandl.health.platform.data.model

data class SopaConsultation(
    val id: String,
    val userId: String,
    val therapistId: String,
    val therapistName: String,
    val status: ConsultStatus = ConsultStatus.ACTIVE,
    val subjective: SubjectiveSection? = null,
    val objective: ObjectiveSection? = null,
    val assessment: AssessmentSection? = null,
    val plan: PlanSection? = null,
    val createdAt: String,
    val updatedAt: String = createdAt,
    val completedAt: String? = null
)

data class SubjectiveSection(
    val chiefComplaint: String,
    val painLevel: Int,
    val aggravatingFactors: String? = null,
    val relievingFactors: String? = null,
    val dailyPattern: String? = null,
    val pastHistory: String? = null,
    val currentMedications: String? = null
)

data class ObjectiveSection(
    val postureIssues: List<PostureIssue> = emptyList(),
    val romMeasurements: List<RomMeasurement> = emptyList(),
    val muscleStrength: List<MuscleStrengthGrade> = emptyList(),
    val specialTests: List<SpecialTest> = emptyList(),
    val gaitAnalysis: String? = null,
    val palpableFindings: String? = null
)

data class RomMeasurement(
    val joint: String,
    val movement: String,
    val activeRom: Int,
    val passiveRom: Int? = null,
    val normalRange: String,
    val painAtEndRange: Boolean = false
)

data class MuscleStrengthGrade(
    val muscleGroup: String,
    val leftGrade: Int,
    val rightGrade: Int,
    val gradeInterpretation: String
)

data class SpecialTest(
    val testName: String,
    val result: SpecialTestResult,
    val notes: String? = null
)

enum class SpecialTestResult(val displayName: String) {
    POSITIVE("阳性"),
    NEGATIVE("阴性"),
    INCONCLUSIVE("不确定"),
    NOT_PERFORMED("未执行")
}

data class AssessmentSection(
    val primaryDiagnosis: String,
    val differentialDiagnosis: List<String> = emptyList(),
    val redFlagScreening: RedFlagScreening = RedFlagScreening(),
    val severityLevel: SeverityLevel,
    val prognosis: String? = null,
    val needOfflineVisit: Boolean = false,
    val needUrgentReferral: Boolean = false
)

data class RedFlagScreening(
    val hasRedFlag: Boolean = false,
    val fractureConcern: Boolean = false,
    val infectionConcern: Boolean = false,
    val tumorConcern: Boolean = false,
    val caudaEquinaConcern: Boolean = false,
    val screeningNotes: String? = null
)

data class PlanSection(
    val immediateManagement: String,
    val homeExercisePlan: List<HomeExercise> = emptyList(),
    val auxiliaryDevice: List<String> = emptyList(),
    val followUpTiming: String? = null,
    val offlineTreatmentNeeded: Boolean = false,
    val referralTarget: String? = null
)

data class HomeExercise(
    val exerciseName: String,
    val sets: Int,
    val reps: Int,
    val frequency: String,
    val precautions: String? = null,
    val videoUrl: String? = null
)

data class TreatmentSession(
    val id: String,
    val userId: String,
    val therapistId: String,
    val therapistName: String,
    val sessionNumber: Int,
    val treatmentDate: String,
    val treatmentType: TreatmentType,
    val manualTechniques: List<ManualTechnique> = emptyList(),
    val instrumentParameters: InstrumentParameters? = null,
    val rehabExercises: List<RehabExercise> = emptyList(),
    val preTreatmentVas: Int,
    val postTreatmentVas: Int,
    val therapistNotes: String? = null,
    val userSignature: String? = null
)

enum class TreatmentType(val displayName: String) {
    MANUAL_THERAPY("手法松解"),
    INSTRUMENT_THERAPY("仪器治疗"),
    REHAB_TRAINING("康复训练"),
    COMBINED("综合治疗"),
    EVALUATION_ONLY("纯评估")
}

data class ManualTechnique(
    val techniqueName: String,
    val bodyRegion: String,
    val durationMinutes: Int,
    val intensity: TechniqueIntensity,
    val notes: String? = null
)

enum class TechniqueIntensity(val displayName: String) {
    LIGHT("轻度"),
    MODERATE("中度"),
    DEEP("深度")
}

data class InstrumentParameters(
    val equipmentType: String,
    val parameters: Map<String, String> = emptyMap(),
    val durationMinutes: Int,
    val tolerance: String? = null
)

data class RehabExercise(
    val exerciseName: String,
    val sets: Int,
    val reps: Int,
    val load: String? = null,
    val executionQuality: QualityRating = QualityRating.GOOD
)

enum class QualityRating(val displayName: String) {
    POOR("差"),
    FAIR("一般"),
    GOOD("良好"),
    EXCELLENT("优秀")
}

data class TherapistV2(
    val id: String,
    val name: String,
    val title: String,
    val specialty: String,
    val experience: Int,
    val rating: Float,
    val avatarUrl: String,
    val introduction: String,
    val consultationFee: Double,
    val qualificationLevel: TherapistQualificationLevel,
    val accountType: com.yuandl.health.platform.data.model.TherapistAccountType = com.yuandl.health.platform.data.model.TherapistAccountType.STORE_BOUND,
    val qualificationCertificates: List<String> = emptyList(),
    val specialtyAreas: List<String> = emptyList(),
    val yearsOfClinicalExperience: Int = 0,
    val publishedCases: Int = 0,
    val continuingEducationHours: Int = 0,
    val servicePermissions: List<String> = emptyList(),
    val boundStoreIds: List<String> = emptyList(),
    val independentServiceAddress: String? = null
)

enum class TherapistQualificationLevel(val displayName: String, val minYears: Int, val requirements: String) {
    L1_JUNIOR("初级康复师", 1, "康复治疗学本科+初级资格证+1年临床经验"),
    L2_INTERMEDIATE("中级康复师", 3, "L1基础+中级资格证+3年经验+2个专长方向"),
    L3_SENIOR("高级康复师", 5, "L2基础+高级资格证+5年经验+≥3篇专业案例"),
    MDT_SPECIALIST("MDT专家", 10, "L3基础+多学科认证+≥10篇专业案例+带教经验")
}

data class ClinicalPathway(
    val id: String,
    val injuryType: String,
    val pathwayName: String,
    val totalStages: Int,
    val stages: List<PathwayStage>,
    val mcids: List<McidThreshold>,
    val scientificReferences: List<ScientificReference>,
    val version: String,
    val lastReviewed: String
)

data class PathwayStage(
    val stageNumber: Int,
    val stageName: String,
    val durationWeeks: Int,
    val goals: List<String>,
    val inclusionCriteria: String,
    val manualTherapyPlan: String? = null,
    val exercisePlan: List<String> = emptyList(),
    val progressCriteria: String? = null,
    val outcomeAssessment: String? = null
)

data class McidThreshold(
    val assessmentTool: String,
    val mcidScore: Double,
    val description: String
)

data class ScientificReference(
    val title: String,
    val author: String,
    val year: Int,
    val evidenceLevel: EvidenceLevel,
    val source: String
)

enum class EvidenceLevel(val displayName: String, val description: String) {
    LEVEL_I("I级", "高质量Meta分析/随机对照试验"),
    LEVEL_II("II级", "单个RCT/高质量队列研究"),
    LEVEL_III("III级", "病例对照研究"),
    LEVEL_IV("IV级", "病例系列/专家意见")
}

data class EfficacyMilestone(
    val id: String,
    val userId: String,
    val milestoneType: EfficacyMilestoneType,
    val baselineValue: Double,
    val currentValue: Double,
    val targetValue: Double,
    val measurementDate: String,
    val assessmentStage: AssessmentStage,
    val improvementRate: Double,
    val meetsMcid: Boolean
)

enum class EfficacyMilestoneType(val displayName: String) {
    VAS_PAIN("VAS疼痛评分"),
    ODI("Oswestry功能障碍指数"),
    WOMAC("WOMAC骨关节炎指数"),
    DASH("DASH上肢功能评分"),
    IKDC("IKDC膝关节功能"),
    ROM("关节活动度"),
    MUSCLE_STRENGTH("肌力等级"),
    RETURN_TO_SPORT("重返运动"),
    QUALITY_OF_LIFE("生活质量SF-12")
}

enum class AssessmentStage(val displayName: String) {
    T0_INITIAL("初诊"),
    T1_2WEEKS("2周复评"),
    T2_4WEEKS("4周复评"),
    T3_8WEEKS("8周复评"),
    T4_12WEEKS("12周随访"),
    T5_24WEEKS("24周远期随访")
}

data class RehabDataPoint(
    val userId: String,
    val date: String,
    val painVas: Int,
    val activeRomDegrees: Double,
    val muscleStrengthGrade: Int,
    val functionScore: Double,
    val checkInCompleted: Boolean,
    val deviceUsageMinutes: Int,
    val subjectiveRpe: Int
)

data class TreatmentEfficacyReport(
    val userId: String,
    val pathwayId: String,
    val startDate: String,
    val currentStage: Int,
    val vasTrend: List<Int>,
    val romTrend: List<Double>,
    val functionTrend: List<Double>,
    val adherenceRate: Double,
    val overallImprovement: String,
    val recommendation: String
)