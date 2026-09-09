package com.yuandl.health.platform.data.model

data class Therapist(
    val id: String,
    val name: String,
    val title: String,
    val specialty: String,
    val experience: Int,
    val rating: Float,
    val avatarUrl: String,
    val introduction: String,
    val consultationFee: Double
)

data class TherapistAvailability(
    val therapistId: String,
    val date: String,
    val timeSlots: List<TimeSlot>
)

data class TimeSlot(
    val startTime: String,
    val endTime: String,
    val isAvailable: Boolean
)
