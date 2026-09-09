package com.yuandl.health.platform.data.repository

import com.yuandl.health.platform.data.model.AuthSession
import com.yuandl.health.platform.data.model.AfterSalesLog
import com.yuandl.health.platform.data.model.AppointmentTask
import com.yuandl.health.platform.data.model.AssessmentReportSummary
import com.yuandl.health.platform.data.model.CommissionSummary
import com.yuandl.health.platform.data.model.ComplianceMetric
import com.yuandl.health.platform.data.model.DigitalOverview
import com.yuandl.health.platform.data.model.MonitoringAlert
import com.yuandl.health.platform.data.model.PricingRule
import com.yuandl.health.platform.data.model.ProductGuidance
import com.yuandl.health.platform.data.model.RehabSuggestionRecord
import com.yuandl.health.platform.data.model.ServedUser
import com.yuandl.health.platform.data.model.StoreRegistrationApplication
import com.yuandl.health.platform.data.model.TherapistPermissionProfile
import com.yuandl.health.platform.data.model.WeeklyMonitoringReport

object TherapistPortalRepository {
    private val servedUsers = listOf(
        ServedUser("user-001", "张三", "疼痛缓解期", 3, 72, 86, "已发货"),
        ServedUser("user-002", "李四", "功能恢复期", 2, 81, 92, "待签收"),
        ServedUser("user-003", "王五", "姿态矫正期", 4, 63, 58, "无需器材")
    )

    fun getServedUsers(boundUserIds: List<String>): List<ServedUser> {
        // 未绑定任何服务用户时返回空，避免新账号看到全量 mock 数据（数据隔离）
        return servedUsers.filter { it.id in boundUserIds }
    }

    fun getAssessmentReports(boundUserIds: List<String>): List<AssessmentReportSummary> {
        return listOf(
            AssessmentReportSummary("user-001", "张三", "线上评估", "2026-05-15", listOf(6, 5, 4, 3), listOf(48, 55, 63, 72)),
            AssessmentReportSummary("user-002", "李四", "线下评估", "2026-05-13", listOf(5, 4, 3, 2), listOf(60, 67, 74, 81))
        ).filter { it.userId in boundUserIds }
    }

    fun getMonitoringAlerts(boundUserIds: List<String>): List<MonitoringAlert> {
        val userNames = getServedUsers(boundUserIds).map { it.name }.toSet()
        return listOf(
            MonitoringAlert("张三", "连续3天未完成康复打卡，建议立即随访", "高"),
            MonitoringAlert("李四", "症状反馈中出现夜间疼痛加重，建议复评", "中")
        ).filter { it.userName in userNames }
    }

    fun getWeeklyReports(): List<WeeklyMonitoringReport> {
        return listOf(
            WeeklyMonitoringReport("第1周", 88, 84, "疼痛评分下降 22%"),
            WeeklyMonitoringReport("第2周", 91, 89, "关节活动度提升 11%"),
            WeeklyMonitoringReport("第3周", 85, 86, "训练依从度稳定")
        )
    }

    fun getSuggestionRecords(boundUserIds: List<String>): List<RehabSuggestionRecord> {
        val users = getServedUsers(boundUserIds).associateBy { it.name }
        return listOf(
            RehabSuggestionRecord("肩颈疼痛居家训练计划", "文字方案", "2026-05-16 09:30", "张三"),
            RehabSuggestionRecord("髋膝联合稳定训练", "视频指导", "2026-05-14 18:20", "李四")
        ).filter { users.containsKey(it.targetUserName) }
    }

    fun getAppointments(boundUserIds: List<String>): List<AppointmentTask> {
        val users = getServedUsers(boundUserIds).associateBy { it.name }
        return TherapistBusinessRepository.bookings.value.map {
            AppointmentTask(
                id = it.id,
                userName = it.userName,
                serviceType = it.serviceType,
                scheduleTime = "${it.date} ${it.timeSlot}",
                status = it.status.displayName
            )
        }.filter { users.containsKey(it.userName) }
    }

    fun getProductGuidance(boundUserIds: List<String>): List<ProductGuidance> {
        val users = getServedUsers(boundUserIds).associateBy { it.name }
        return listOf(
            ProductGuidance("张三", "TENS低频脉冲理疗仪", "已推荐并发送使用说明", "已发货"),
            ProductGuidance("李四", "筋膜枪", "待答疑", "待签收")
        ).filter { users.containsKey(it.userName) }
    }

    fun getAfterSalesLogs(boundUserIds: List<String>): List<AfterSalesLog> {
        val users = getServedUsers(boundUserIds).associateBy { it.name }
        return listOf(
            AfterSalesLog("张三", "配送延迟", "平台已协调仓配", "2026-05-17 11:20"),
            AfterSalesLog("李四", "服务改期", "已重新排班确认", "2026-05-16 16:10")
        ).filter { users.containsKey(it.userName) }
    }

    fun getPricingRules(): List<PricingRule> {
        return listOf(
            PricingRule("线下康复评估", "初诊用户", "￥299/次", "18%"),
            PricingRule("1对1康复指导", "复训用户", "￥499/次", "20%"),
            PricingRule("慢性疼痛缓解课程", "企业健康福利", "￥1299/套", "22%"),
            PricingRule("运动损伤防护课程", "运动爱好者", "￥899/套", "16%")
        )
    }

    fun getCommissionSummary(): CommissionSummary {
        return CommissionSummary("￥58,000", "￥10,960", "￥47,040")
    }

    fun getPermissionProfile(_session: AuthSession): TherapistPermissionProfile {
        // 门店康复师与个体康复师本质同属"康复师"身份，业务能力一致，
        // 界面不区分展示两种经营形态，仅保留账号级数据差异。
        return TherapistPermissionProfile(
            identityLabel = "康复师",
            dataAccessScope = "可查看本人服务用户与订单数据，数据访问受权限隔离保护",
            orderPermission = "可管理预约排班、服务履约与订单状态变更",
            settlementPermission = "按平台结算规则参与收益分账，可查看个人服务收益"
        )
    }

    fun getStoreApplications(session: AuthSession): List<StoreRegistrationApplication> {
        return TherapistBusinessRepository.storeApplications.value.filter { application ->
            session.boundStoreIds.any { it in application.boundTherapistIds || it == application.id } ||
                application.boundTherapistIds.contains(session.userId)
        }
    }

    fun getDigitalOverview(): DigitalOverview {
        return DigitalOverview(
            bookings = TherapistBusinessRepository.bookings.value.size,
            plans = 24,
            followUps = 16,
            evaluations = 29,
            ratings = 4.8
        )
    }

    fun getComplianceMetric(boundUserIds: List<String>): ComplianceMetric {
        return ComplianceMetric(
            consentedUsers = getServedUsers(boundUserIds).size,
            storedIndicators = listOf("疼痛等级", "关节活动度", "动作打卡", "复训情况"),
            usageScope = "服务优化、课程包设计、运营复盘"
        )
    }
}
