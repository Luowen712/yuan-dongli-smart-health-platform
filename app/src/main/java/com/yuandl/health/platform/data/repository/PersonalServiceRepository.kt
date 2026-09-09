package com.yuandl.health.platform.data.repository

import com.yuandl.health.platform.data.model.PainRecord
import com.yuandl.health.platform.data.model.RehabCheckInRecord
import com.yuandl.health.platform.data.network.RetrofitClient
import com.yuandl.health.platform.data.network.PainRecordRequest
import com.yuandl.health.platform.data.network.RehabCheckInRequest

object PersonalServiceRepository {
    suspend fun recordPain(
        level: Int,
        bodyPart: String,
        description: String? = null
    ): Result<PainRecord> {
        return try {
            val timestamp = java.time.LocalDateTime.now().toString()
            val request = PainRecordRequest(level, bodyPart, description, timestamp)
            val response = RetrofitClient.apiService.recordPain(request)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("记录疼痛等级失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getPainRecords(startDate: String? = null, endDate: String? = null): Result<List<PainRecord>> {
        return try {
            val response = RetrofitClient.apiService.getPainRecords(startDate, endDate)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("获取疼痛记录失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun rehabCheckIn(
        exerciseId: String,
        duration: Int,
        notes: String? = null
    ): Result<RehabCheckInRecord> {
        return try {
            val request = RehabCheckInRequest(exerciseId, duration, notes)
            val response = RetrofitClient.apiService.rehabCheckIn(request)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("打卡失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getCheckInRecords(startDate: String? = null): Result<List<RehabCheckInRecord>> {
        return try {
            val response = RetrofitClient.apiService.getCheckInRecords(startDate)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("获取打卡记录失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
