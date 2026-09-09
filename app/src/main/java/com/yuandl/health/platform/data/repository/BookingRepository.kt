package com.yuandl.health.platform.data.repository

import com.yuandl.health.platform.data.model.Booking
import com.yuandl.health.platform.data.model.Therapist
import com.yuandl.health.platform.data.model.TherapistAvailability
import com.yuandl.health.platform.data.network.RetrofitClient
import com.yuandl.health.platform.data.network.BookingRequest

object BookingRepository {
    suspend fun getTherapists(specialty: String? = null): Result<List<Therapist>> {
        return try {
            val response = RetrofitClient.apiService.getTherapists(specialty = specialty)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("获取康复师列表失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getTherapistAvailability(therapistId: String, date: String): Result<List<TherapistAvailability>> {
        return try {
            val response = RetrofitClient.apiService.getTherapistAvailability(therapistId, date)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("获取可预约时间失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createBooking(
        therapistId: String,
        date: String,
        timeSlot: String,
        serviceType: String,
        notes: String? = null
    ): Result<Booking> {
        return try {
            val request = BookingRequest(therapistId, date, timeSlot, serviceType, notes)
            val response = RetrofitClient.apiService.createBooking(request)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("预约失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getUserBookings(status: String? = null): Result<List<Booking>> {
        return try {
            val response = RetrofitClient.apiService.getUserBookings(status)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("获取预约列表失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
