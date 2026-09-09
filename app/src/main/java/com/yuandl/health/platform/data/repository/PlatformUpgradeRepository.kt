package com.yuandl.health.platform.data.repository

import com.yuandl.health.platform.data.model.*

object PlatformUpgradeRepository {

    val servicePackages: List<ServicePackage>
        get() = listOf(
            ServicePackage(
                id = "pkg_trial",
                name = "元动·初筛",
                code = "TRIAL",
                targetSegments = listOf(UserSegment.values().toList().filter { it != UserSegment.UNDEFINED }).flatten(),
                description = "AI体态自测+疼痛初筛问卷+《个人体态报告》，零门槛了解您的身体状况",
                contentItems = listOf(
                    ServiceContentItem(ServiceContentType.AI_POSTURE_TEST, "AI体态自测", 1, "次", "正面+侧面拍照分析8大体态问题"),
                    ServiceContentItem(ServiceContentType.AI_POSTURE_TEST, "疼痛初筛问卷", 1, "份", "5维度疼痛评估与红旗征初筛")
                ),
                pricing = PackagePricing(
                    basePrice = 0.0,
                    billingCycle = BillingCycle.ONCE,
                    platformCommission = 0.0,
                    therapistRevenue = 0.0,
                    priceFeatures = listOf("永久免费", "无需绑定支付方式")
                ),
                conversionPath = listOf(
                    ConversionStep(1, "注册引导", "外部渠道", "完成注册", 0.75, "立即注册"),
                    ConversionStep(2, "AI自测", "首页入口", "完成体态自测", 0.65, "3分钟了解你的体态"),
                    ConversionStep(3, "报告查看", "自测结果", "查看报告详情", 0.9, "查看详细报告"),
                    ConversionStep(4, "预约转化", "报告页", "创建首次预约", 0.18, "预约康复师专业解读")
                )
            ),
            ServicePackage(
                id = "pkg_light",
                name = "元动·轻享",
                code = "LIGHT",
                targetSegments = listOf(UserSegment.C_POSTURE_CORRECTION),
                description = "月度线上体态矫正方案+4次视频指导+社群互助打卡",
                contentItems = listOf(
                    ServiceContentItem(ServiceContentType.AI_POSTURE_TEST, "月度AI体态对比", 1, "次/月", "追踪体态改善可视化"),
                    ServiceContentItem(ServiceContentType.VIDEO_GUIDANCE, "1对1视频指导", 4, "次/月", "康复师实时矫正动作质量"),
                    ServiceContentItem(ServiceContentType.COMMUNITY_CHECK_IN, "社群互助打卡", 30, "天", "21天体态挑战社群运营")
                ),
                pricing = PackagePricing(
                    basePrice = 199.0,
                    billingCycle = BillingCycle.MONTHLY,
                    platformCommission = 39.8,
                    therapistRevenue = 159.2,
                    discountForBulk = 169.0,
                    priceFeatures = listOf("199元/月", "季付享85折", "首次体验49元/周")
                ),
                conversionPath = listOf(
                    ConversionStep(1, "体态问题发现", "AI自测", "报告触达体态问题", 0.8, "查看我的体态分析"),
                    ConversionStep(2, "免费体验", "体态报告", "7天轻享体验", 0.35, "免费体验7天"),
                    ConversionStep(3, "订阅月卡", "体验到期", "购买月度方案", 0.25, "解锁全月跟练"),
                    ConversionStep(4, "续费", "月度完成", "续费或升级", 0.55, "续订月卡")
                )
            ),
            ServicePackage(
                id = "pkg_standard",
                name = "元动·标准",
                code = "STANDARD",
                targetSegments = listOf(UserSegment.A_SPORTS_ACTIVE, UserSegment.B_CHRONIC_PAIN),
                description = "1次全面线下评估+4次治疗/月+个性化康复方案+辅具专属折扣",
                contentItems = listOf(
                    ServiceContentItem(ServiceContentType.OFFLINE_EVALUATION, "全面线下评估", 1, "次", "SOAP结构化评估含ROM/肌力/特殊检查"),
                    ServiceContentItem(ServiceContentType.MANUAL_THERAPY, "手法松解治疗", 4, "次/月", "标准化手法松解+筋膜释放"),
                    ServiceContentItem(ServiceContentType.INSTRUMENT_THERAPY, "仪器理疗", 2, "次/月", "TENS/NMES/超声波等仪器治疗"),
                    ServiceContentItem(ServiceContentType.REHAB_TRAINING, "康复训练方案", 1, "套", "个性化居家训练视频方案"),
                    ServiceContentItem(ServiceContentType.AUXILIARY_RENTAL, "辅具折扣", 1, "项", "商城辅具9折专属优惠")
                ),
                pricing = PackagePricing(
                    basePrice = 1299.0,
                    billingCycle = BillingCycle.MONTHLY,
                    platformCommission = 259.8,
                    therapistRevenue = 1039.2,
                    discountForBulk = 1099.0,
                    priceFeatures = listOf("1299元/月", "季付1099元/月", "首次评估299元体验")
                ),
                conversionPath = listOf(
                    ConversionStep(1, "线上问诊", "在线咨询", "康复师初筛", 0.7, "免费在线咨询"),
                    ConversionStep(2, "到店评估", "预约", "完成首次评估", 0.6, "预约299元体验评估"),
                    ConversionStep(3, "方案签约", "评估后", "签约标准疗程", 0.5, "开启康复之旅"),
                    ConversionStep(4, "疗程续费", "月底到期", "续约/升级", 0.6, "继续康复计划")
                )
            ),
            ServicePackage(
                id = "pkg_post_surgery",
                name = "元动·术后",
                code = "POST_SURGERY",
                targetSegments = listOf(UserSegment.D_POST_SURGERY),
                description = "骨科术后分阶段10次治疗+24h康复师在线+居家训练视频库+辅具租赁包",
                contentItems = listOf(
                    ServiceContentItem(ServiceContentType.OFFLINE_EVALUATION, "术前预康复评估", 1, "次", "术前ROM/肌力基线建立"),
                    ServiceContentItem(ServiceContentType.MANUAL_THERAPY, "手法松解+关节松动", 10, "次/阶段", "分阶段手法治疗"),
                    ServiceContentItem(ServiceContentType.THERAPIST_ONLINE, "24h康复师在线", 1, "项", "紧急问题2h内响应"),
                    ServiceContentItem(ServiceContentType.REHAB_TRAINING, "居家训练视频方案", 1, "套", "分阶段视频训练库"),
                    ServiceContentItem(ServiceContentType.AUXILIARY_RENTAL, "辅具租赁包", 1, "套", "支具/拐杖/CPM等按需租赁")
                ),
                pricing = PackagePricing(
                    basePrice = 3999.0,
                    billingCycle = BillingCycle.PER_STAGE,
                    platformCommission = 599.85,
                    therapistRevenue = 3399.15,
                    priceFeatures = listOf("3999元/阶段(约8周)", "术前预康复1999元", "保险直付支持")
                ),
                conversionPath = listOf(
                    ConversionStep(1, "医院转诊", "医生推荐", "预约术前评估", 0.5, "了解术后康复方案"),
                    ConversionStep(2, "术前预康复", "预约", "完成术前基线", 0.7, "启动预康复"),
                    ConversionStep(3, "术后接力", "出院", "术后首次治疗", 0.8, "术后无缝接力"),
                    ConversionStep(4, "重返运动", "结案", "运动专项训练", 0.6, "重返运动/生活")
                )
            ),
            ServicePackage(
                id = "pkg_premium",
                name = "元动·无忧",
                code = "PREMIUM",
                targetSegments = listOf(UserSegment.B_CHRONIC_PAIN),
                description = "不限次到店治疗+专属高级康复师+MDT多学科会诊+疼痛日记AI分析",
                contentItems = listOf(
                    ServiceContentItem(ServiceContentType.MANUAL_THERAPY, "到店治疗", -1, "不限次/月", "不限次=灵活就医"),
                    ServiceContentItem(ServiceContentType.MDT_CONSULTATION, "MDT多学科会诊", 1, "次/月", "骨科+运动医学+物理治疗+营养"),
                    ServiceContentItem(ServiceContentType.PAIN_DIARY, "疼痛日记AI分析", 1, "项", "AI分析疼痛趋势+药效评估"),
                    ServiceContentItem(ServiceContentType.THERAPIST_ONLINE, "专属高级康复师", 1, "位", "L3以上康复师专属服务")
                ),
                pricing = PackagePricing(
                    basePrice = 2999.0,
                    billingCycle = BillingCycle.MONTHLY,
                    platformCommission = 449.85,
                    therapistRevenue = 2549.15,
                    priceFeatures = listOf("2999元/月不限次", "专属高级康复师", "含1次MDT会诊")
                ),
                conversionPath = listOf(
                    ConversionStep(1, "慢性疼痛触达", "线上问诊/社区", "无效→寻求深度方案", 0.4, "了解无忧计划"),
                    ConversionStep(2, "案例参考", "成功案例", "查看同类康复案例", 0.55, "看看TA们的故事"),
                    ConversionStep(3, "签约", "MDT评估后", "无忧计划签约", 0.35, "解锁不限次治疗"),
                    ConversionStep(4, "续费", "月度复评改善", "续约", 0.85, "继续无忧康复")
                )
            ),
            ServicePackage(
                id = "pkg_enterprise",
                name = "元动·企业",
                code = "ENTERPRISE",
                targetSegments = listOf(UserSegment.E_ENTERPRISE),
                description = "月度上门体态筛查+季度健康讲座+员工专属优惠通道+企业健康数据报告",
                contentItems = listOf(
                    ServiceContentItem(ServiceContentType.ONSITE_SCREENING, "上门体态筛查", 1, "次/月", "员工颈肩腰体态+工位人因评估"),
                    ServiceContentItem(ServiceContentType.HEALTH_LECTURE, "季度健康讲座", 1, "次/季", "主题：久坐防护/运动损伤/压力管理"),
                    ServiceContentItem(ServiceContentType.AI_POSTURE_TEST, "员工优惠通道", 1, "项", "个人服务包9折")
                ),
                pricing = PackagePricing(
                    basePrice = 299.0,
                    billingCycle = BillingCycle.MONTHLY,
                    platformCommission = 59.8,
                    therapistRevenue = 239.2,
                    discountForBulk = 249.0,
                    priceFeatures = listOf("299元/人/年起", "按企业规模阶梯定价", "≥100人专属方案")
                ),
                conversionPath = listOf(
                    ConversionStep(1, "企业BD", "商务拜访", "达成试讲意向", 0.3, "预约免费试讲"),
                    ConversionStep(2, "免费试讲", "上门讲座", "收集员工意向", 0.5, "报名体态筛查"),
                    ConversionStep(3, "企业签约", "试讲反馈", "合同签署", 0.4, "开启企业健康计划"),
                    ConversionStep(4, "C端渗透", "企业服务", "个人服务包购买", 0.05, "了解更多个人服务")
                )
            )
        )

    val demoServiceSubscriptions: List<UserSubscribedPackage>
        get() = listOf(
            UserSubscribedPackage(
                id = "sub_001", userId = "user_001", packageId = "pkg_trial",
                packageName = "元动·初筛", subscribedAt = "2025-01-15T10:00:00",
                expiryDate = "2099-12-31T23:59:59", price = 0.0, status = SubscribedStatus.ACTIVE
            ),
            UserSubscribedPackage(
                id = "sub_002", userId = "user_002", packageId = "pkg_standard",
                packageName = "元动·标准", subscribedAt = "2025-03-01T09:30:00",
                expiryDate = "2025-04-01T09:30:00", price = 1299.0,
                status = SubscribedStatus.ACTIVE, consumedQuota = mapOf("MANUAL_THERAPY" to 2),
                totalQuota = mapOf("MANUAL_THERAPY" to 4, "INSTRUMENT_THERAPY" to 2)
            )
        )

    val demoUserProfilesV2: List<UserProfileV2>
        get() = listOf(
            UserProfileV2(
                id = "user_001", name = "张三", avatarUrl = "", phone = "138****1234",
                age = 28, gender = Gender.MALE, userSegment = UserSegment.A_SPORTS_ACTIVE,
                exerciseProfile = ExerciseProfile(
                    exerciseType = listOf(ExerciseType.RUNNING, ExerciseType.FITNESS),
                    exerciseFrequency = ExerciseFrequency.FREQUENT, yearsOfExercise = 5
                ),
                injuryProfile = InjuryProfile(
                    primaryComplaint = "右膝前侧疼痛，跑步3km后加重",
                    injuryTypes = listOf(InjuryType.JOINT_PAIN, InjuryType.SPORTS_INJURY),
                    painDuration = PainDuration.SUBACUTE,
                    affectedBodyParts = listOf("右膝关节"),
                    previousTreatments = listOf("自行休息2周未改善", "曾外用扶他林")
                ),
                consumptionProfile = ConsumptionProfile(
                    monthlyBudget = MonthlyBudget.BUDGET_MEDIUM,
                    preferredPaymentMethod = PaymentMethod.WECHAT
                ),
                scenarioProfile = ScenarioProfile(
                    primaryScenario = UsageScenario.INJURY_EMERGENCY,
                    decisionFactors = listOf(DecisionFactor.PROFESSIONAL_CREDENTIAL, DecisionFactor.CONVENIENCE),
                    mediaPreferences = listOf(MediaChannel.XIAOHONGSHU, MediaChannel.KEEP),
                    referralSource = "小红书运动康复科普"
                ),
                stats = UserStatsV2(totalCheckIns = 45, continuousDays = 12, bookingsCount = 3,
                    communityPosts = 8, totalTreatmentHours = 6.0, painImprovementRate = 0.35)
            ),
            UserProfileV2(
                id = "user_002", name = "李四", avatarUrl = "", phone = "139****5678",
                age = 42, gender = Gender.FEMALE, userSegment = UserSegment.B_CHRONIC_PAIN,
                exerciseProfile = ExerciseProfile(
                    exerciseType = listOf(ExerciseType.SEDENTARY),
                    exerciseFrequency = ExerciseFrequency.NONE, yearsOfExercise = 0
                ),
                injuryProfile = InjuryProfile(
                    primaryComplaint = "颈肩部持续性酸痛，伴右上肢间歇性麻木，久坐后加重",
                    injuryTypes = listOf(InjuryType.NERVE_COMPRESSION, InjuryType.WORK_RELATED),
                    painDuration = PainDuration.CHRONIC,
                    affectedBodyParts = listOf("颈椎C5-C7", "右肩", "右上臂"),
                    previousTreatments = listOf("当地医院颈椎MRI提示C5-6椎间盘突出", "曾针灸+推拿3疗程，短期缓解"),
                    hasMedicalImaging = true
                ),
                consumptionProfile = ConsumptionProfile(
                    monthlyBudget = MonthlyBudget.BUDGET_HIGH,
                    preferredPaymentMethod = PaymentMethod.ALIPAY,
                    insuranceCoverage = true,
                    insuranceProvider = "平安健康险"
                ),
                scenarioProfile = ScenarioProfile(
                    primaryScenario = UsageScenario.DOCTOR_RECOMMENDATION,
                    decisionFactors = listOf(DecisionFactor.DOCTOR_RECOMMENDED, DecisionFactor.PROFESSIONAL_CREDENTIAL),
                    mediaPreferences = listOf(MediaChannel.BAIDU_SEARCH, MediaChannel.ZHIHU),
                    referralSource = "三甲医院骨科转介"
                ),
                stats = UserStatsV2(totalCheckIns = 22, continuousDays = 5, bookingsCount = 8,
                    communityPosts = 2, totalTreatmentHours = 14.0, painImprovementRate = 0.42)
            ),
            UserProfileV2(
                id = "user_003", name = "王五", avatarUrl = "", phone = "150****9012",
                age = 17, gender = Gender.MALE, userSegment = UserSegment.C_POSTURE_CORRECTION,
                exerciseProfile = ExerciseProfile(
                    exerciseType = listOf(ExerciseType.SEDENTARY),
                    exerciseFrequency = ExerciseFrequency.OCCASIONAL, yearsOfExercise = 1
                ),
                injuryProfile = InjuryProfile(
                    primaryComplaint = "高低肩+圆肩驼背，被同学说姿势难看",
                    injuryTypes = listOf(InjuryType.POSTURE_ISSUE),
                    painDuration = PainDuration.SUBACUTE,
                    affectedBodyParts = listOf("脊柱", "肩胛带"),
                    hasMedicalImaging = true
                ),
                consumptionProfile = ConsumptionProfile(
                    monthlyBudget = MonthlyBudget.BUDGET_LOW,
                    preferredPaymentMethod = PaymentMethod.WECHAT
                ),
                scenarioProfile = ScenarioProfile(
                    primaryScenario = UsageScenario.POSTURE_AWARENESS,
                    decisionFactors = listOf(DecisionFactor.PRICE, DecisionFactor.TRIAL_EXPERIENCE),
                    mediaPreferences = listOf(MediaChannel.DOUYIN, MediaChannel.XIAOHONGSHU),
                    referralSource = "抖音体态挑战话题"
                ),
                stats = UserStatsV2(totalCheckIns = 60, continuousDays = 28, bookingsCount = 2,
                    communityPosts = 15, postureScoreChange = 12.5)
            ),
            UserProfileV2(
                id = "user_004", name = "赵六", avatarUrl = "", phone = "186****3456",
                age = 55, gender = Gender.MALE, userSegment = UserSegment.D_POST_SURGERY,
                exerciseProfile = ExerciseProfile(
                    exerciseType = listOf(ExerciseType.FITNESS),
                    exerciseFrequency = ExerciseFrequency.REGULAR, yearsOfExercise = 15
                ),
                injuryProfile = InjuryProfile(
                    primaryComplaint = "右膝ACL重建术后8周，主动屈膝仅95°",
                    injuryTypes = listOf(InjuryType.POST_SURGICAL, InjuryType.LIGAMENT_SPRAIN),
                    painDuration = PainDuration.ACUTE,
                    affectedBodyParts = listOf("右膝关节"),
                    hasSurgeryHistory = true,
                    surgeryDetails = "2025-01-10 前交叉韧带自体腘绳肌腱重建术"
                ),
                consumptionProfile = ConsumptionProfile(
                    monthlyBudget = MonthlyBudget.BUDGET_PREMIUM,
                    preferredPaymentMethod = PaymentMethod.INSURANCE,
                    insuranceCoverage = true,
                    insuranceProvider = "太平洋保险"
                ),
                scenarioProfile = ScenarioProfile(
                    primaryScenario = UsageScenario.POST_SURGERY_CARE,
                    decisionFactors = listOf(DecisionFactor.DOCTOR_RECOMMENDED, DecisionFactor.PROFESSIONAL_CREDENTIAL),
                    mediaPreferences = listOf(MediaChannel.DOCTOR_REFERRAL),
                    referralSource = "手术主刀医生推荐"
                ),
                stats = UserStatsV2(totalCheckIns = 35, continuousDays = 25, bookingsCount = 12,
                    totalTreatmentHours = 20.0, painImprovementRate = 0.55)
            )
        )

    val demoServicePriorityConfigs: List<ServicePriorityConfig>
        get() = listOf(
            ServicePriorityConfig("跑步膝/髌骨关节疼痛", ServicePriority.P0, 80.0, 2, "康复师：用户=1:80，每月2次随访"),
            ServicePriorityConfig("肩袖损伤", ServicePriority.P0, 80.0, 2, "康复师：用户=1:80，含肩关节专项评估"),
            ServicePriorityConfig("网球肘", ServicePriority.P1, 150.0, 1, "康复师：用户=1:150，标准化方案库覆盖"),
            ServicePriorityConfig("踝关节扭伤", ServicePriority.P1, 150.0, 1, "POLICE原则自动推送+辅具方案"),
            ServicePriorityConfig("CrossFit训练损伤", ServicePriority.P2, 300.0, 0, "AI自动方案+康复师按需介入"),
            ServicePriorityConfig("青少年脊柱侧弯", ServicePriority.P1, 150.0, 1, "校园筛查合作+Cobb角估算"),
            ServicePriorityConfig("产后体态恢复", ServicePriority.P1, 150.0, 1, "腹直肌分离专项+骨盆评估"),
            ServicePriorityConfig("ACL重建术后", ServicePriority.P1, 150.0, 2, "4阶段标准化方案+ROM量化模板"),
            ServicePriorityConfig("慢性颈源性头痛", ServicePriority.P0, 80.0, 1, "颈椎ROM+C1-C3节段评估")
        )

    val demoRetentionBenchmarks: List<RetentionBenchmark>
        get() = listOf(
            RetentionBenchmark("次日留存率", 0.0, 0.45, 0.55, "APP打开事件计数"),
            RetentionBenchmark("7日留存率", 0.0, 0.30, 0.40, "7日内≥1次活跃事件"),
            RetentionBenchmark("30日留存率", 0.0, 0.20, 0.30, "30日内≥3次活跃事件"),
            RetentionBenchmark("康复日记月打卡率(≥7天/月)", 0.0, 0.50, 0.65, "月打卡天数≥7"),
            RetentionBenchmark("社区月活跃发帖率", 0.0, 0.15, 0.25, "月发帖/评论≥1次"),
            RetentionBenchmark("付费用户月复购率", 0.0, 0.40, 0.55, "月度二次消费")
        )

    val demoMonitoringFunnel: ServiceFunnelReport
        get() = ServiceFunnelReport(
            date = "2025-05",
            totalRegistrations = 1250,
            selfTestCompleted = 780,
            bookingCreated = 235,
            inStoreVisit = 168,
            treatmentSigned = 98,
            complianceRate = 0.62,
            conversionRates = mapOf(
                "注册→自测" to 0.624,
                "自测→预约" to 0.301,
                "预约→到店" to 0.715,
                "到店→签约" to 0.583
            )
        )

    val demoCommunityPrograms: List<CommunityProgram>
        get() = listOf(
            CommunityProgram(
                id = "cp_001", name = "21天体态挑战", type = CommunityProgramType.CHALLENGE,
                frequency = "每月1期", targetSegment = "C_POSTURE_CORRECTION",
                maxParticipants = 200, contentDesign = "每日AI体态自测+康复师矫正动作指导+前后对比照激励",
                kpis = CommunityKpi(0.60, 0.20, 0.85, 0.10)
            ),
            CommunityProgram(
                id = "cp_002", name = "周末康复工坊", type = CommunityProgramType.WORKSHOP,
                frequency = "每2周1次", targetSegment = "A_SPORTS_ACTIVE",
                maxParticipants = 30, contentDesign = "泡沫轴放松/运动贴扎/跑姿分析/筋膜枪使用教学",
                kpis = CommunityKpi(0.85, 0.25, 0.90, 0.15)
            ),
            CommunityProgram(
                id = "cp_003", name = "康复故事会", type = CommunityProgramType.STORY_SHARING,
                frequency = "每周1次", targetSegment = "B_CHRONIC_PAIN + D_POST_SURGERY",
                maxParticipants = 100, contentDesign = "康复成功案例分享+康复师在线答疑+互动抽奖",
                kpis = CommunityKpi(0.0, 0.15, 0.80, 0.10)
            )
        )

    val demoCommunityGroups: List<CommunityGroup>
        get() = listOf(
            CommunityGroup("cg_001", "新用户引导计划", GroupType.NEW_USER_ONBOARDING,
                200, 85, "注册7天内每日1条科普+周末AI自测提醒", "7日内自测完成率≥70%→预约转化≥15%"),
            CommunityGroup("cg_002", "体态矫正21天挑战", GroupType.POSTURE_CHALLENGE,
                100, 62, "每日打卡提醒+每周体态对比+每周1次集中答疑", "月卡续费率≥55%"),
            CommunityGroup("cg_003", "跑者膝康复交流", GroupType.SPORTS_INJURY,
                200, 134, "每日1条训练知识+每周1次专家直播+群友经验分享", "月度转化率≥12%"),
            CommunityGroup("cg_004", "VIP无忧计划", GroupType.VIP_EXCLUSIVE,
                50, 23, "康复师每日在线+治疗进度跟进+专属福利推送", "次月留存≥85%")
        )

    val demoImplementationPlan: List<ImplementationPhase>
        get() = listOf(
            ImplementationPhase(
                phaseNumber = 1, phaseName = "基础夯实期", duration = "第1-2月",
                tasks = listOf(
                    PhaseTask("t1", "AI体态标定Alpha启动", "技术+康复", 1),
                    PhaseTask("t2", "服务SOP文档制定", "康复医疗顾问", 1),
                    PhaseTask("t3", "用户调研问卷部署", "产品+运营", 1),
                    PhaseTask("t4", "康复师资质审核", "医疗质控", 1),
                    PhaseTask("t5", "全链路数据埋点", "技术+数据", 2),
                    PhaseTask("t6", "辅具供应商对接", "运营+商务", 2)
                ),
                deliverables = listOf("SOP操作手册v1.0", "首批500份有效问卷", "康复师定级报告", "供应合同"),
                kpiTargets = mapOf("线上问诊响应" to "≤30min", "预约到店履约率" to "≥75%")
            ),
            ImplementationPhase(
                phaseNumber = 2, phaseName = "流程优化期", duration = "第3-4月",
                tasks = listOf(
                    PhaseTask("t7", "线上问诊SOAP上线", "产品+康复", 1, listOf("t2")),
                    PhaseTask("t8", "3家门店流程测试", "运营+门店", 1),
                    PhaseTask("t9", "21天体态挑战首发", "运营", 1),
                    PhaseTask("t10", "AI Beta500例验证", "技术+康复", 1, listOf("t1")),
                    PhaseTask("t11", "2家企业试点", "商务", 2)
                ),
                deliverables = listOf("线上问诊效率报告", "门店体验评分≥4.5", "社区活跃度报告"),
                kpiTargets = mapOf("注册→自测" to "+20%", "预约→到店" to "≥85%")
            ),
            ImplementationPhase(
                phaseNumber = 3, phaseName = "规模增长期", duration = "第5-6月",
                tasks = listOf(
                    PhaseTask("t12", "疗效数据闭环", "康复+数据", 1, listOf("t5")),
                    PhaseTask("t13", "AI正式标定发布", "技术+康复", 1, listOf("t10")),
                    PhaseTask("t14", "MDT会诊首10例", "康复医疗顾问", 1),
                    PhaseTask("t15", "差异化服务包上线", "产品+运营", 1, listOf("t2")),
                    PhaseTask("t16", "NPS常态化运营", "运营+产品", 1, listOf("t8"))
                ),
                deliverables = listOf("疗效数据白皮书", "AI准确率白皮书", "MDT案例集", "NPS月度报告"),
                kpiTargets = mapOf("VAS改善率" to "≥75%", "NPS" to "≥50", "MAU" to "+100%")
            )
        )

    val demoValidationChecklist: List<ValidationChecklist>
        get() = listOf(
            ValidationChecklist(
                ValidationType.USER_RESEARCH,
                listOf(
                    ValidationItem("焦点小组(A/B/C/D四类用户×4场)", "≥30人", "服务包理解度≥80%,购买意向≥60%"),
                    ValidationItem("PSM价格敏感度在线问卷", "≥300份", "确定各服务包最优价格点"),
                    ValidationItem("SUS可用性测试", "≥20人", "SUS得分≥70,关键路径完成率≥90%"),
                    ValidationItem("竞品神秘顾客调研", "≥5家", "输出竞品对比矩阵,差异化≥3项")
                )
            ),
            ValidationChecklist(
                ValidationType.PROCESS_TESTING,
                listOf(
                    ValidationItem("模拟用户线上问诊50次", "50次", "首次响应≤15min达标≥90%,SOAP完成率100%"),
                    ValidationItem("种子用户42人全流程走通", "≥50人", "转化漏斗无断点,跳转成功率100%"),
                    ValidationItem("3家门店各5次神秘顾客", "15次", "SOP执行率≥95%,满意度≥4.5/5"),
                    ValidationItem("辅具租赁全链路10单", "10单", "物流≤48h,归还≤3步,损耗≤5%"),
                    ValidationItem("康复师端5人×5案例工作流", "5人×5案例", "单案例日均管理≤15min,错误率≤3%")
                )
            ),
            ValidationChecklist(
                ValidationType.PROFESSIONAL_STANDARD,
                listOf(
                    ValidationItem("AI vs.康复师双盲金标准对比", "≥200例", "检出率≥90%,严重度分级准确率≥80%"),
                    ValidationItem("临床路径专家评审(3位副高+)", "≥10种损伤", "专家评审通过率≥90%"),
                    ValidationItem("康复师资质卫健委系统核查", "全量", "资质合规率100%"),
                    ValidationItem("治疗方案证据等级标注审查", "全量模板", "I-II级证据占比≥60%"),
                    ValidationItem("红旗征双筛模拟(20+20)", "40例", "AI敏感度≥95%,康复师复核≥98%")
                )
            )
        )
}