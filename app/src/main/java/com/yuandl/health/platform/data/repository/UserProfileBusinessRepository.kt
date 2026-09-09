package com.yuandl.health.platform.data.repository

import com.yuandl.health.platform.data.model.Gender
import com.yuandl.health.platform.data.model.UserProfile
import com.yuandl.health.platform.data.model.UserStats
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * 用户资料本地 mock 仓库：读取 / 更新资料 / 更新头像。
 */
object UserProfileBusinessRepository {

    private val _profile = MutableStateFlow<UserProfile?>(
        UserProfile(
            id = "user-001",
            name = "张三",
            avatarUrl = "",
            phone = "138****0000",
            email = "zhangsan@example.com",
            age = 32,
            gender = Gender.MALE,
            stats = UserStats(totalCheckIns = 45, continuousDays = 18, bookingsCount = 6, communityPosts = 3)
        )
    )
    val profile: StateFlow<UserProfile?> = _profile.asStateFlow()

    fun getProfile(): UserProfile? = _profile.value

    fun updateProfile(
        name: String,
        phone: String,
        email: String?,
        age: Int?,
        gender: Gender?
    ): UserProfile? {
        val current = _profile.value ?: return null
        val updated = current.copy(name = name, phone = phone, email = email, age = age, gender = gender)
        _profile.value = updated
        return updated
    }

    fun updateAvatar(avatarUrl: String): UserProfile? {
        val current = _profile.value ?: return null
        val updated = current.copy(avatarUrl = avatarUrl)
        _profile.value = updated
        return updated
    }
}
