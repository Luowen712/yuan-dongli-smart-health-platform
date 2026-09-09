package com.yuandl.health.platform.data.repository

import com.yuandl.health.platform.data.model.AuthSession
import com.yuandl.health.platform.data.model.LoginRequest
import com.yuandl.health.platform.data.model.TherapistAccountType
import com.yuandl.health.platform.data.model.UserRole
import kotlinx.coroutines.delay

object AuthRepository {
    private data class MockAccount(
        val userId: String,
        val username: String,
        val password: String,
        val displayName: String,
        val role: UserRole,
        val serviceUserIds: List<String> = emptyList(),
        val complianceGranted: Boolean = false,
        val therapistAccountType: TherapistAccountType? = null,
        val boundStoreIds: List<String> = emptyList()
    )

    private val mockAccounts = mutableListOf(
        MockAccount(
            userId = "user-001",
            username = "user_demo",
            password = "123456",
            displayName = "张三",
            role = UserRole.USER,
            complianceGranted = true
        ),
        MockAccount(
            userId = "user-002",
            username = "user_rehab",
            password = "123456",
            displayName = "李四",
            role = UserRole.USER,
            complianceGranted = true
        ),
        MockAccount(
            userId = "therapist-001",
            username = "therapist_demo",
            password = "123456",
            displayName = "刘康复师",
            role = UserRole.THERAPIST,
            serviceUserIds = listOf("user-001", "user-002"),
            complianceGranted = true,
            therapistAccountType = TherapistAccountType.STORE_BOUND,
            boundStoreIds = listOf("store-001")
        ),
        MockAccount(
            userId = "therapist-002",
            username = "therapist_solo",
            password = "123456",
            displayName = "周康复师",
            role = UserRole.THERAPIST,
            serviceUserIds = listOf("user-003"),
            complianceGranted = true,
            therapistAccountType = TherapistAccountType.INDEPENDENT
        )
    )

    suspend fun login(request: LoginRequest): Result<AuthSession> {
        delay(500)
        val account = mockAccounts.find { it.username == request.username }
            ?: return Result.failure(IllegalArgumentException("账号不存在，请检查后重试"))

        if (account.password != request.password) {
            return Result.failure(IllegalArgumentException("密码错误，请重新输入"))
        }

        // 未指定期望角色时，按账号自身身份自动识别并路由至对应工作台；
        // 指定时仍保留一致性校验，便于扩展（如独立的管理端通道）。
        request.selectedRole?.takeIf { it != account.role }?.let {
            return Result.failure(
                IllegalArgumentException("当前账号为${account.role.displayName}，无法按所选身份登录")
            )
        }

        return Result.success(
            AuthSession(
                userId = account.userId,
                username = account.username,
                displayName = account.displayName,
                role = account.role,
                accessToken = "mock-token-${account.userId}",
                serviceUserIds = account.serviceUserIds,
                complianceGranted = account.complianceGranted,
                therapistAccountType = if (account.role == UserRole.THERAPIST) {
                    account.therapistAccountType ?: if (account.boundStoreIds.isEmpty()) {
                        TherapistAccountType.INDEPENDENT
                    } else {
                        TherapistAccountType.STORE_BOUND
                    }
                } else {
                    null
                },
                boundStoreIds = account.boundStoreIds
            )
        )
    }

    /**
     * 注册（mock 闭环）：账号写入本地 mockAccounts 并直接返回登录态，注册即可用。
     * 康复师注册默认个体身份（boundStoreIds 为空 → INDEPENDENT），与登录侧识别规则一致。
     */
    suspend fun register(
        username: String,
        password: String,
        displayName: String,
        role: UserRole
    ): Result<AuthSession> {
        delay(700)
        if (mockAccounts.any { it.username == username }) {
            return Result.failure(IllegalArgumentException("该账号已被注册，请换一个试试"))
        }
        val userId = "reg-${System.currentTimeMillis()}"
        val account = MockAccount(
            userId = userId,
            username = username,
            password = password,
            displayName = displayName.ifBlank { username },
            role = role,
            complianceGranted = true
        )
        mockAccounts.add(account)
        return Result.success(
            AuthSession(
                userId = account.userId,
                username = account.username,
                displayName = account.displayName,
                role = account.role,
                accessToken = "mock-token-${account.userId}",
                serviceUserIds = account.serviceUserIds,
                complianceGranted = account.complianceGranted,
                therapistAccountType = if (account.role == UserRole.THERAPIST) {
                    TherapistAccountType.INDEPENDENT
                } else {
                    null
                },
                boundStoreIds = account.boundStoreIds
            )
        )
    }
}
