package com.yuandl.health.platform.data.model

data class UserProfile(
    val id: String,
    val name: String,
    val avatarUrl: String,
    val phone: String,
    val email: String? = null,
    val age: Int? = null,
    val gender: Gender? = null,
    val stats: UserStats
)

data class UserStats(
    val totalCheckIns: Int,
    val continuousDays: Int,
    val bookingsCount: Int,
    val communityPosts: Int
)

enum class Gender(val displayName: String) {
    MALE("男"),
    FEMALE("女")
}

data class RehabCheckInRecord(
    val id: String,
    val exerciseId: String,
    val exerciseName: String,
    val duration: Int,
    val notes: String? = null,
    val createdAt: String
)

data class ConsultSession(
    val id: String,
    val therapistId: String,
    val therapistName: String,
    val symptom: String,
    val status: ConsultStatus,
    val createdAt: String
)

data class ConsultMessage(
    val id: String,
    val sessionId: String,
    val senderId: String,
    val senderName: String,
    val content: String,
    val messageType: MessageType,
    val timestamp: String
)

enum class ConsultStatus(val displayName: String) {
    ACTIVE("进行中"),
    COMPLETED("已完成"),
    CLOSED("已关闭")
}

enum class MessageType(val displayName: String) {
    TEXT("文本"),
    IMAGE("图片"),
    FILE("文件")
}
