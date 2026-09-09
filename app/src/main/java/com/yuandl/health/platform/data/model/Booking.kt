package com.yuandl.health.platform.data.model

data class Booking(
    val id: String,
    val userId: String = "",
    val userName: String = "",
    val therapistId: String,
    val therapistName: String,
    val date: String,
    val timeSlot: String,
    val serviceType: String,
    val status: BookingStatus,
    val orderCode: String = "",
    val store: StoreSnapshot? = null,
    val serviceLocationLabel: String = "",
    val notes: String? = null,
    val createdAt: String,
    val updatedAt: String = createdAt
)

data class StoreInfo(
    val id: String,
    val name: String,
    val address: String,
    val businessHours: String,
    val phone: String,
    val trafficGuide: String,
    val distanceKm: Double,
    val latitude: Double,
    val longitude: Double,
    val imageUrl: String,
    val serviceTypes: List<String>
)

data class StoreSnapshot(
    val id: String,
    val name: String,
    val address: String,
    val businessHours: String,
    val phone: String,
    val trafficGuide: String
)

enum class BookingStatus(val displayName: String) {
    PENDING("待确认"),
    CONFIRMED("已确认"),
    RESCHEDULED("已改期"),
    COMPLETED("已完成"),
    CANCELLED("已取消")
}
