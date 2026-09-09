package com.yuandl.health.platform.data.repository

import com.yuandl.health.platform.data.model.AuthSession
import com.yuandl.health.platform.data.model.Booking
import com.yuandl.health.platform.data.model.BookingStatus
import com.yuandl.health.platform.data.model.StoreApprovalStatus
import com.yuandl.health.platform.data.model.StoreInfo
import com.yuandl.health.platform.data.model.StoreRegistrationApplication
import com.yuandl.health.platform.data.model.StoreSnapshot
import com.yuandl.health.platform.data.model.TherapistAccountType
import com.yuandl.health.platform.data.model.TherapistDirectoryProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

object TherapistBusinessRepository {

    private val BOOKABLE_TIME_SLOTS = setOf(
        "09:00-09:30", "09:30-10:00", "10:00-10:30", "10:30-11:00", "11:00-11:30",
        "14:00-14:30", "14:30-15:00", "15:00-15:30", "15:30-16:00"
    )
    private val BOOKING_TIMESTAMP_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")

    private val stores = listOf(
        StoreInfo(
            id = "store-001",
            name = "元动力北京国贸康复中心",
            address = "北京市朝阳区建国门外大街18号国贸商城北区3层",
            businessHours = "周一至周日 09:00-21:00",
            phone = "010-66889911",
            trafficGuide = "地铁1号线/10号线国贸站 C 口步行 320 米，地下停车场 2 小时免费",
            distanceKm = 1.2,
            latitude = 39.9087,
            longitude = 116.4617,
            imageUrl = "https://coresg-normal.trae.ai/api/ide/v1/text_to_image?prompt=%E7%8E%B0%E4%BB%A3%E5%BA%B7%E5%A4%8D%E4%B8%AD%E5%BF%83%E5%AE%9E%E6%99%AF%E5%9B%BE%EF%BC%8C%E6%98%8E%E4%BA%AE%E6%8E%A5%E5%BE%85%E5%8C%BA%EF%BC%8C%E6%B2%BB%E7%96%97%E5%BA%8A%EF%BC%8C%E7%90%86%E7%96%97%E8%AE%BE%E5%A4%87%EF%BC%8C%E6%9C%A8%E8%B4%A8%E4%B8%8E%E8%93%9D%E7%99%BD%E8%89%B2%E8%AE%BE%E8%AE%A1%EF%BC%8C%E7%9C%9F%E5%AE%9E%E5%95%86%E4%B8%9A%E6%91%84%E5%BD%B1&image_size=landscape_16_9",
            serviceTypes = listOf("线下到店体验", "线下康复评估", "1对1康复指导")
        ),
        StoreInfo(
            id = "store-002",
            name = "元动力望京运动康复门店",
            address = "北京市朝阳区望京街10号院悠乐汇B座2层",
            businessHours = "周一至周日 10:00-20:30",
            phone = "010-88997766",
            trafficGuide = "地铁14号线望京南站 A 口步行 480 米，门店周边有公交站与共享单车点",
            distanceKm = 3.8,
            latitude = 39.9898,
            longitude = 116.4799,
            imageUrl = "https://coresg-normal.trae.ai/api/ide/v1/text_to_image?prompt=%E8%BF%90%E5%8A%A8%E5%BA%B7%E5%A4%8D%E9%97%A8%E5%BA%97%E5%AE%9E%E6%99%AF%E5%9B%BE%EF%BC%8C%E7%8E%BB%E7%92%83%E9%97%A8%E5%A4%B4%EF%BC%8C%E5%8A%9F%E8%83%BD%E8%AE%AD%E7%BB%83%E5%8C%BA%EF%BC%8C%E7%81%AF%E5%85%89%E6%98%8E%E4%BA%AE%EF%BC%8C%E7%9C%9F%E5%AE%9E%E7%85%A7%E7%89%87%E9%A3%8E%E6%A0%BC&image_size=landscape_16_9",
            serviceTypes = listOf("线下到店体验", "1对1康复指导")
        )
    )

    private val therapists = listOf(
        TherapistDirectoryProfile(
            id = "therapist-001",
            name = "刘康复师",
            title = "高级康复师",
            specialty = "运动康复、脊柱矫正",
            experience = 8,
            rating = 4.8f,
            fee = 200.0,
            avatarHex = "#1A73E8",
            serviceTypes = listOf("线下到店体验", "线下康复评估"),
            accountType = TherapistAccountType.STORE_BOUND,
            boundStoreIds = listOf("store-001")
        ),
        TherapistDirectoryProfile(
            id = "therapist-003",
            name = "王芳",
            title = "物理治疗师",
            specialty = "颈肩腰腿痛、产后康复",
            experience = 12,
            rating = 4.9f,
            fee = 280.0,
            avatarHex = "#34A853",
            serviceTypes = listOf("线下到店体验", "1对1康复指导"),
            accountType = TherapistAccountType.STORE_BOUND,
            boundStoreIds = listOf("store-001", "store-002")
        ),
        TherapistDirectoryProfile(
            id = "therapist-002",
            name = "周康复师",
            title = "康复师",
            specialty = "慢性疼痛缓解、居家康复指导",
            experience = 9,
            rating = 4.7f,
            fee = 188.0,
            avatarHex = "#EA4335",
            serviceTypes = listOf("线下到店体验", "1对1康复指导"),
            accountType = TherapistAccountType.INDEPENDENT,
            independentServiceAddress = "北京市朝阳区双井街道个人工作室 / 支持上门服务",
            independentServiceLabel = "个体工作室/上门服务"
        )
    )

    private val _storeApplications = MutableStateFlow(
        listOf(
            StoreRegistrationApplication(
                id = "store-001",
                storeName = "元动力北京国贸康复中心",
                operatorName = "元动力康复科技有限公司",
                businessLicenseNo = "91110000123456789A",
                medicalLicenseNo = "MED-2026-110105-0001",
                contactPhone = "010-66889911",
                address = "北京市朝阳区建国门外大街18号国贸商城北区3层",
                submittedAt = "2026-05-10 09:20",
                status = StoreApprovalStatus.APPROVED,
                boundTherapistIds = listOf("therapist-001", "therapist-003")
            )
        )
    )
    val storeApplications: StateFlow<List<StoreRegistrationApplication>> = _storeApplications.asStateFlow()

    private val _bookings = MutableStateFlow(
        listOf(
            Booking(
                id = "booking-001",
                userId = "user-001",
                userName = "张三",
                therapistId = "therapist-001",
                therapistName = "刘康复师",
                date = "2026-08-14",
                timeSlot = "10:00-10:30",
                serviceType = "线下康复评估",
                status = BookingStatus.PENDING,
                orderCode = "ORD52498123",
                store = stores.first().toSnapshot(),
                serviceLocationLabel = stores.first().name,
                notes = "希望安排评估后给出训练建议",
                createdAt = "2026-08-10 09:12",
                updatedAt = "2026-08-10 09:12"
            ),
            Booking(
                id = "booking-002",
                userId = "user-003",
                userName = "王五",
                therapistId = "therapist-002",
                therapistName = "周康复师",
                date = "2026-05-20",
                timeSlot = "15:00-15:30",
                serviceType = "1对1康复指导",
                status = BookingStatus.CONFIRMED,
                orderCode = "ORD52497770",
                store = null,
                serviceLocationLabel = "个体工作室/上门服务",
                notes = "希望安排下班后时段",
                createdAt = "2026-05-17 19:20",
                updatedAt = "2026-05-17 19:26"
            )
        )
    )
    val bookings: StateFlow<List<Booking>> = _bookings.asStateFlow()

    fun getStoresForService(serviceType: String): List<StoreInfo> {
        return stores.filter { serviceType in it.serviceTypes }
    }

    fun getStoresByIds(storeIds: List<String>): List<StoreInfo> {
        return stores.filter { it.id in storeIds }
    }

    fun getTherapistsForBooking(serviceType: String, storeId: String?): List<TherapistDirectoryProfile> {
        return therapists.filter { therapist ->
            serviceType in therapist.serviceTypes &&
                when (therapist.accountType) {
                    TherapistAccountType.STORE_BOUND -> storeId != null && storeId in therapist.boundStoreIds
                    TherapistAccountType.INDEPENDENT -> storeId == null
                }
        }
    }

    fun getTherapistProfile(therapistId: String): TherapistDirectoryProfile? {
        return therapists.find { it.id == therapistId }
    }

    fun getBookingsForUser(userId: String): List<Booking> {
        return _bookings.value.filter { it.userId == userId }.sortedByDescending { it.createdAt }
    }

    fun getBookingById(bookingId: String): Booking? {
        return _bookings.value.find { it.id == bookingId }
    }

    fun getBookingsForTherapist(therapistId: String): List<Booking> {
        return _bookings.value.filter { it.therapistId == therapistId }.sortedBy { "${it.date} ${it.timeSlot}" }
    }

    fun isTimeSlotAvailable(
        therapistId: String,
        date: String,
        timeSlot: String,
        excludeBookingId: String? = null
    ): Boolean = _bookings.value.none { booking ->
        booking.id != excludeBookingId &&
            booking.therapistId == therapistId &&
            booking.date == date &&
            booking.timeSlot == timeSlot &&
            booking.status != BookingStatus.CANCELLED
    }

    fun createBooking(
        session: AuthSession,
        serviceType: String,
        therapistId: String,
        date: String,
        timeSlot: String,
        notes: String?,
        storeId: String?
    ): Booking {
        val therapist = getTherapistProfile(therapistId)
            ?: throw IllegalArgumentException("\u672a\u627e\u5230\u5bf9\u5e94\u5eb7\u590d\u5e08")
        require(serviceType in therapist.serviceTypes) { "\u6240\u9009\u670d\u52a1\u4e0d\u5728\u5eb7\u590d\u5e08\u7684\u670d\u52a1\u8303\u56f4\u5185" }

        val appointmentDate = runCatching { LocalDate.parse(date) }
            .getOrElse { throw IllegalArgumentException("\u9884\u7ea6\u65e5\u671f\u683c\u5f0f\u4e0d\u6b63\u786e") }
        require(!appointmentDate.isBefore(LocalDate.now())) { "\u4e0d\u80fd\u9884\u7ea6\u8fc7\u53bb\u7684\u65e5\u671f" }
        require(timeSlot in BOOKABLE_TIME_SLOTS) { "\u6240\u9009\u65f6\u6bb5\u4e0d\u652f\u6301\u9884\u7ea6" }

        val store = storeId?.let { id ->
            stores.find { it.id == id } ?: throw IllegalArgumentException("\u672a\u627e\u5230\u6240\u9009\u95e8\u5e97")
        }
        when (therapist.accountType) {
            TherapistAccountType.STORE_BOUND -> {
                require(store != null) { "\u95e8\u5e97\u5eb7\u590d\u5e08\u5fc5\u987b\u9009\u62e9\u5230\u5e97\u95e8\u5e97" }
                require(serviceType in store.serviceTypes) { "\u8be5\u95e8\u5e97\u6682\u4e0d\u63d0\u4f9b\u6240\u9009\u670d\u52a1" }
                require(store.id in therapist.boundStoreIds) { "\u8be5\u5eb7\u590d\u5e08\u6682\u4e0d\u5728\u6240\u9009\u95e8\u5e97\u63d0\u4f9b\u670d\u52a1" }
            }
            TherapistAccountType.INDEPENDENT -> {
                require(store == null) { "\u4e2a\u4f53\u5eb7\u590d\u5e08\u4e0d\u80fd\u5173\u8054\u95e8\u5e97" }
            }
        }
        require(isTimeSlotAvailable(therapist.id, date, timeSlot)) { "\u8be5\u5eb7\u590d\u5e08\u5728\u6b64\u65e5\u671f\u548c\u65f6\u6bb5\u5df2\u6709\u9884\u7ea6" }

        val now = LocalDateTime.now().format(BOOKING_TIMESTAMP_FORMAT)
        val booking = Booking(
            id = "booking-${System.currentTimeMillis()}",
            userId = session.userId,
            userName = session.displayName,
            therapistId = therapist.id,
            therapistName = therapist.name,
            date = date,
            timeSlot = timeSlot,
            serviceType = serviceType,
            status = BookingStatus.PENDING,
            orderCode = "ORD${System.currentTimeMillis().toString().takeLast(8)}",
            store = store?.toSnapshot(),
            serviceLocationLabel = if (therapist.accountType == TherapistAccountType.STORE_BOUND) {
                store?.name.orEmpty()
            } else {
                therapist.independentServiceLabel.orEmpty()
            },
            notes = notes,
            createdAt = now,
            updatedAt = now
        )
        _bookings.value = listOf(booking) + _bookings.value
        return booking
    }

    fun confirmBooking(bookingId: String) {
        transitionBooking(bookingId, setOf(BookingStatus.PENDING, BookingStatus.RESCHEDULED)) {
            it.copy(status = BookingStatus.CONFIRMED, updatedAt = currentBookingTimestamp())
        }
    }

    fun rescheduleBooking(bookingId: String) {
        transitionBooking(bookingId, setOf(BookingStatus.CONFIRMED)) { booking ->
            val nextDate = LocalDate.parse(booking.date).plusDays(1).toString()
            booking.copy(
                date = nextDate,
                status = BookingStatus.RESCHEDULED,
                updatedAt = currentBookingTimestamp()
            )
        }
    }

    fun cancelBooking(bookingId: String) {
        transitionBooking(bookingId, setOf(BookingStatus.PENDING, BookingStatus.CONFIRMED, BookingStatus.RESCHEDULED)) {
            it.copy(status = BookingStatus.CANCELLED, updatedAt = currentBookingTimestamp())
        }
    }

    fun completeBooking(bookingId: String) {
        transitionBooking(bookingId, setOf(BookingStatus.CONFIRMED)) {
            it.copy(status = BookingStatus.COMPLETED, updatedAt = currentBookingTimestamp())
        }
    }

    fun submitStoreRegistration(
        session: AuthSession,
        storeName: String,
        address: String,
        businessLicenseNo: String,
        medicalLicenseNo: String,
        contactPhone: String
    ) {
        val record = StoreRegistrationApplication(
            id = "store-app-${System.currentTimeMillis()}",
            storeName = storeName,
            operatorName = session.displayName,
            businessLicenseNo = businessLicenseNo,
            medicalLicenseNo = medicalLicenseNo,
            contactPhone = contactPhone,
            address = address,
            submittedAt = currentBookingTimestamp(),
            status = StoreApprovalStatus.PENDING,
            boundTherapistIds = listOf(session.userId)
        )
        _storeApplications.value = listOf(record) + _storeApplications.value
    }

    private fun transitionBooking(
        bookingId: String,
        allowedFrom: Set<BookingStatus>,
        transform: (Booking) -> Booking
    ) {
        val booking = _bookings.value.find { it.id == bookingId }
            ?: throw IllegalArgumentException("\u672a\u627e\u5230\u9884\u7ea6\u8bb0\u5f55")
        require(booking.status in allowedFrom) { "\u5f53\u524d\u9884\u7ea6\u72b6\u6001\u4e0d\u652f\u6301\u6b64\u64cd\u4f5c" }
        _bookings.value = _bookings.value.map { current ->
            if (current.id == bookingId) transform(current) else current
        }
    }

    private fun currentBookingTimestamp(): String = LocalDateTime.now().format(BOOKING_TIMESTAMP_FORMAT)

    private fun StoreInfo.toSnapshot(): StoreSnapshot {
        return StoreSnapshot(
            id = id,
            name = name,
            address = address,
            businessHours = businessHours,
            phone = phone,
            trafficGuide = trafficGuide
        )
    }
}
