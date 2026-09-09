package com.yuandl.health.platform.data.model

enum class UserRole(val displayName: String) {
    USER("普通用户"),
    THERAPIST("康复师")
}

enum class TherapistAccountType(val displayName: String) {
    STORE_BOUND("康复师"),
    INDEPENDENT("康复师")
}

data class AuthSession(
    val userId: String,
    val username: String,
    val displayName: String,
    val role: UserRole,
    val accessToken: String,
    val serviceUserIds: List<String> = emptyList(),
    val complianceGranted: Boolean = false,
    val therapistAccountType: TherapistAccountType? = null,
    val boundStoreIds: List<String> = emptyList()
)

data class LoginRequest(
    val username: String,
    val password: String,
    /**
     * 期望登录的角色。为空时由服务端根据账号自动识别身份并路由至对应工作台，
     * 登录界面不再要求用户手动选择身份。
     */
    val selectedRole: UserRole? = null
)
