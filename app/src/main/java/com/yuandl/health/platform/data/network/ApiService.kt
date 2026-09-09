package com.yuandl.health.platform.data.network

import com.yuandl.health.platform.data.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    @Multipart
    @POST("api/posture/analyze")
    suspend fun analyzePosture(
        @Part frontImage: MultipartBody.Part,
        @Part sideImage: MultipartBody.Part
    ): Response<PostureAnalysisResponse>

    @GET("api/therapists")
    suspend fun getTherapists(
        @Query("specialty") specialty: String? = null,
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 20
    ): Response<List<Therapist>>

    @GET("api/therapists/{id}/availability")
    suspend fun getTherapistAvailability(
        @Path("id") therapistId: String,
        @Query("date") date: String
    ): Response<List<TherapistAvailability>>

    @POST("api/bookings")
    suspend fun createBooking(
        @Body booking: BookingRequest
    ): Response<Booking>

    @GET("api/bookings/user")
    suspend fun getUserBookings(
        @Query("status") status: String? = null
    ): Response<List<Booking>>

    @GET("api/products")
    suspend fun getProducts(
        @Query("category") category: String? = null,
        @Query("page") page: Int = 1
    ): Response<List<Product>>

    @GET("api/products/{id}")
    suspend fun getProductDetail(
        @Path("id") productId: String
    ): Response<Product>

    @POST("api/orders")
    suspend fun createOrder(
        @Body order: OrderRequest
    ): Response<Order>

    @GET("api/orders/user")
    suspend fun getUserOrders(): Response<List<Order>>

    @GET("api/community/posts")
    suspend fun getCommunityPosts(
        @Query("page") page: Int = 1,
        @Query("sortBy") sortBy: String = "latest"
    ): Response<List<CommunityPost>>

    @POST("api/community/posts")
    suspend fun createPost(
        @Body post: CreatePostRequest
    ): Response<CommunityPost>

    @POST("api/community/posts/{postId}/comments")
    suspend fun addComment(
        @Path("postId") postId: String,
        @Body comment: CommentRequest
    ): Response<Comment>

    @POST("api/pain/record")
    suspend fun recordPain(
        @Body painRecord: PainRecordRequest
    ): Response<PainRecord>

    @GET("api/pain/records")
    suspend fun getPainRecords(
        @Query("startDate") startDate: String? = null,
        @Query("endDate") endDate: String? = null
    ): Response<List<PainRecord>>

    @POST("api/rehab/checkin")
    suspend fun rehabCheckIn(
        @Body checkIn: RehabCheckInRequest
    ): Response<RehabCheckInRecord>

    @GET("api/rehab/checkins")
    suspend fun getCheckInRecords(
        @Query("startDate") startDate: String? = null
    ): Response<List<RehabCheckInRecord>>

    @POST("api/consult/session")
    suspend fun createConsultSession(
        @Body request: ConsultRequest
    ): Response<ConsultSession>

    @POST("api/consult/message")
    suspend fun sendConsultMessage(
        @Body message: ConsultMessageRequest
    ): Response<ConsultMessage>

    @GET("api/user/profile")
    suspend fun getUserProfile(): Response<UserProfile>
}

data class BookingRequest(
    val therapistId: String,
    val date: String,
    val timeSlot: String,
    val serviceType: String,
    val notes: String? = null
)

data class PostureAnalysisResponse(
    val success: Boolean,
    val result: PostureAnalysisResult?,
    val message: String? = null
)

data class OrderRequest(
    val productId: String,
    val quantity: Int,
    val orderType: String,
    val address: String
)

data class PainRecordRequest(
    val level: Int,
    val bodyPart: String,
    val description: String? = null,
    val timestamp: String
)

data class RehabCheckInRequest(
    val exerciseId: String,
    val duration: Int,
    val notes: String? = null
)

data class CreatePostRequest(
    val title: String,
    val content: String,
    val images: List<String>? = null,
    val tags: List<String>? = null
)

data class CommentRequest(
    val content: String
)

data class ConsultRequest(
    val therapistId: String,
    val symptom: String,
    val urgency: String
)

data class ConsultMessageRequest(
    val sessionId: String,
    val content: String,
    val messageType: String
)
