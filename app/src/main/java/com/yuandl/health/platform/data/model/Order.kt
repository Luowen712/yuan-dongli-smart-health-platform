package com.yuandl.health.platform.data.model

data class Order(
    val id: String,
    val userId: String = "",
    val productId: String,
    val productName: String,
    val productImage: String,
    val quantity: Int,
    val totalAmount: Double,
    val orderType: OrderType,
    val status: OrderStatus,
    val address: String,
    val trackingNumber: String? = null,
    val createdAt: String,
    val paymentMethod: String = "微信支付"
)

enum class OrderType(val displayName: String) {
    PURCHASE("购买"),
    RENTAL("租赁")
}

enum class OrderStatus(val displayName: String) {
    PENDING_PAYMENT("待支付"),
    PAID("已支付"),
    PROCESSING("处理中"),
    SHIPPED("已发货"),
    DELIVERED("已送达"),
    COMPLETED("已完成"),
    CANCELLED("已取消")
}
