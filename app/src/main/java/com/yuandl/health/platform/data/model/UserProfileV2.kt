package com.yuandl.health.platform.data.model

data class UserProfileV2(
    val id: String,
    val name: String,
    val avatarUrl: String,
    val phone: String,
    val email: String? = null,
    val age: Int? = null,
    val gender: Gender? = null,
    val userSegment: UserSegment = UserSegment.UNDEFINED,
    val exerciseProfile: ExerciseProfile = ExerciseProfile(),
    val injuryProfile: InjuryProfile = InjuryProfile(),
    val consumptionProfile: ConsumptionProfile = ConsumptionProfile(),
    val scenarioProfile: ScenarioProfile = ScenarioProfile(),
    val stats: UserStatsV2 = UserStatsV2()
)

enum class UserSegment(val displayName: String) {
    UNDEFINED("未分类"),
    A_SPORTS_ACTIVE("运动活跃人群"),
    B_CHRONIC_PAIN("慢性疼痛人群"),
    C_POSTURE_CORRECTION("体态矫正需求人群"),
    D_POST_SURGERY("术后康复人群"),
    E_ENTERPRISE("企业健康管理")
}

data class ExerciseProfile(
    val exerciseType: List<ExerciseType> = emptyList(),
    val exerciseFrequency: ExerciseFrequency = ExerciseFrequency.NONE,
    val yearsOfExercise: Int = 0
)

enum class ExerciseType(val displayName: String) {
    RUNNING("跑步"),
    BALL_GAMES("球类运动"),
    FITNESS("健身/力量训练"),
    OUTDOOR("户外运动"),
    SWIMMING("游泳"),
    YOGA_PILATES("瑜伽/普拉提"),
    COMBAT("搏击/武术"),
    SEDENTARY("久坐少动"),
    OTHER("其他")
}

enum class ExerciseFrequency(val displayName: String, val timesPerWeek: String) {
    NONE("不运动", "0次/周"),
    OCCASIONAL("偶尔", "≤1次/周"),
    REGULAR("规律", "2-3次/周"),
    FREQUENT("频繁", "4-5次/周"),
    INTENSIVE("高强度", "≥6次/周")
}

data class InjuryProfile(
    val primaryComplaint: String = "",
    val injuryTypes: List<InjuryType> = emptyList(),
    val painDuration: PainDuration = PainDuration.ACUTE,
    val affectedBodyParts: List<String> = emptyList(),
    val previousTreatments: List<String> = emptyList(),
    val hasMedicalImaging: Boolean = false,
    val hasSurgeryHistory: Boolean = false,
    val surgeryDetails: String? = null
)

enum class InjuryType(val displayName: String) {
    MUSCLE_STRAIN("肌肉拉伤"),
    LIGAMENT_SPRAIN("韧带扭伤"),
    TENDON_INJURY("肌腱损伤"),
    JOINT_PAIN("关节疼痛"),
    NERVE_COMPRESSION("神经压迫"),
    POSTURE_ISSUE("体态问题"),
    POST_SURGICAL("术后康复"),
    CHRONIC_PAIN_SYNDROME("慢性疼痛综合征"),
    SPORTS_INJURY("运动损伤"),
    WORK_RELATED("职业劳损")
}

enum class PainDuration(val displayName: String) {
    ACUTE("急性（<2周）"),
    SUBACUTE("亚急性（2-12周）"),
    CHRONIC("慢性（>3个月）")
}

data class ConsumptionProfile(
    val monthlyBudget: MonthlyBudget = MonthlyBudget.UNDEFINED,
    val preferredPaymentMethod: PaymentMethod = PaymentMethod.UNDEFINED,
    val insuranceCoverage: Boolean = false,
    val insuranceProvider: String? = null
)

enum class MonthlyBudget(val displayName: String, val rangeDesc: String) {
    UNDEFINED("未填写", ""),
    BUDGET_LOW("基础预算", "≤500元/月"),
    BUDGET_MEDIUM("中等预算", "500-2000元/月"),
    BUDGET_HIGH("较高预算", "2000-5000元/月"),
    BUDGET_PREMIUM("高端预算", "≥5000元/月")
}

enum class PaymentMethod(val displayName: String) {
    UNDEFINED("未选择"),
    WECHAT("微信支付"),
    ALIPAY("支付宝"),
    INSURANCE("保险直付"),
    ENTERPRISE("企业结算"),
    SELF_PAY("自费")
}

data class ScenarioProfile(
    val primaryScenario: UsageScenario = UsageScenario.UNDEFINED,
    val decisionFactors: List<DecisionFactor> = emptyList(),
    val mediaPreferences: List<MediaChannel> = emptyList(),
    val referralSource: String? = null
)

enum class UsageScenario(val displayName: String) {
    UNDEFINED("未选择"),
    INJURY_EMERGENCY("损伤应急处理"),
    PAIN_RELIEF("疼痛缓解"),
    POSTURE_AWARENESS("体态自查发现"),
    PERFORMANCE_OPTIMIZATION("运动表现优化"),
    POST_SURGERY_CARE("术后康复接力"),
    DOCTOR_RECOMMENDATION("医生推荐"),
    PREVENTIVE_CARE("预防性健康管理"),
    ENTERPRISE_BENEFIT("企业福利")
}

enum class DecisionFactor(val displayName: String) {
    PROFESSIONAL_CREDENTIAL("专业资质"),
    CONVENIENCE("便捷性"),
    PRICE("价格"),
    WORD_OF_MOUTH("口碑推荐"),
    ONLINE_REVIEW("在线评价"),
    TRIAL_EXPERIENCE("试用体验"),
    DOCTOR_RECOMMENDED("医生推荐"),
    BRAND_TRUST("品牌信任")
}

enum class MediaChannel(val displayName: String) {
    DOUYIN("抖音"),
    XIAOHONGSHU("小红书"),
    KEEP("Keep/运动APP"),
    WECHAT_MOMENTS("微信朋友圈"),
    BAIDU_SEARCH("百度搜索"),
    ZHIHU("知乎"),
    DIANPING("大众点评"),
    WECHAT_GROUP("微信群"),
    DOCTOR_REFERRAL("医生转介"),
    FRIEND_REFERRAL("亲友推荐")
}

data class UserStatsV2(
    val totalCheckIns: Int = 0,
    val continuousDays: Int = 0,
    val bookingsCount: Int = 0,
    val communityPosts: Int = 0,
    val totalTreatmentHours: Double = 0.0,
    val painImprovementRate: Double = 0.0,
    val postureScoreChange: Double = 0.0,
    val npsScore: Int = 0
)