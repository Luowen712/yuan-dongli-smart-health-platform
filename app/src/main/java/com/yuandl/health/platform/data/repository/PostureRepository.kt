package com.yuandl.health.platform.data.repository

import com.yuandl.health.platform.data.model.PostureAnalysisResult
import com.yuandl.health.platform.data.network.RetrofitClient
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File

object PostureRepository {
    suspend fun analyzePosture(frontImageFile: File, sideImageFile: File): Result<PostureAnalysisResult> {
        return try {
            val frontRequestBody = frontImageFile.asRequestBody("image/jpeg".toMediaTypeOrNull())
            val sideRequestBody = sideImageFile.asRequestBody("image/jpeg".toMediaTypeOrNull())

            val frontPart = MultipartBody.Part.createFormData(
                "frontImage",
                frontImageFile.name,
                frontRequestBody
            )
            val sidePart = MultipartBody.Part.createFormData(
                "sideImage",
                sideImageFile.name,
                sideRequestBody
            )

            val response = RetrofitClient.apiService.analyzePosture(frontPart, sidePart)
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(response.body()!!.result!!)
            } else {
                Result.failure(Exception(response.body()?.message ?: "分析失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
