package com.yuandl.health.platform.data.repository

import com.yuandl.health.platform.data.model.Order
import com.yuandl.health.platform.data.model.OrderStatus
import com.yuandl.health.platform.data.model.OrderType
import com.yuandl.health.platform.data.model.ProductCategory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * 商城业务本地 mock 仓库。
 *
 * 商品、购物车、订单均以内存态 [StateFlow] 维护，界面操作完整闭环；
 * 接真实后端时，仅需将本仓库的各个方法替换为网络实现，UI 层无需改动。
 */
object MallBusinessRepository {

    data class ProductItem(
        val id: String,
        val name: String,
        val category: ProductCategory,
        val price: Double,
        val rentPrice: Double?,
        val description: String,
        val imageUrl: String,
        val rating: Float,
        val inStock: Boolean
    )

    data class CartItem(
        val product: ProductItem,
        val quantity: Int,
        val isRent: Boolean
    )

    private val _products = MutableStateFlow(
        listOf(
            ProductItem("1", "专业筋膜枪", ProductCategory.MASSAGE_GUN, 599.0, 50.0, "深层肌肉放松，6档调节", "", 4.8f, true),
            ProductItem("2", "TENS理疗仪", ProductCategory.TENS_DEVICE, 899.0, 80.0, "脉冲电疗，缓解疼痛", "", 4.6f, true),
            ProductItem("3", "肌内效贴布", ProductCategory.KINESIOLOGY_TAPE, 69.0, null, "运动防护，肌肉支撑", "", 4.5f, true),
            ProductItem("4", "高密度泡沫轴", ProductCategory.FOAM_ROLLER, 129.0, 20.0, "肌肉放松，筋膜释放", "", 4.7f, true),
            ProductItem("5", "弹力带套装", ProductCategory.RESISTANCE_BAND, 89.0, 15.0, "5条装，不同阻力等级", "", 4.4f, true),
            ProductItem("6", "热敷理疗包", ProductCategory.HOT_PACK, 79.0, null, "微波加热，持久保温", "", 4.3f, false),
            ProductItem("7", "冷敷凝胶包", ProductCategory.COLD_PACK, 59.0, null, "速冷降温，消肿止痛", "", 4.5f, true),
            ProductItem("8", "护膝支撑带", ProductCategory.BRACE, 149.0, 25.0, "可调节，透气舒适", "", 4.6f, true)
        )
    )
    val products: StateFlow<List<ProductItem>> = _products.asStateFlow()

    private val _cart = MutableStateFlow<List<CartItem>>(emptyList())
    val cart: StateFlow<List<CartItem>> = _cart.asStateFlow()

    private val _orders = MutableStateFlow<List<Order>>(emptyList())
    val orders: StateFlow<List<Order>> = _orders.asStateFlow()

    /** 待结算清单：由「立即购买」或「购物车结算」填充，下单页只读。 */
    private val _checkoutItems = MutableStateFlow<List<CartItem>>(emptyList())
    val checkoutItems: StateFlow<List<CartItem>> = _checkoutItems.asStateFlow()

    /** 结算来源是否为购物车：决定下单后是否清空购物车。 */
    private var checkoutFromCart = false

    fun getProductById(id: String): ProductItem? = _products.value.find { it.id == id }

    /** 上传 / 创建商品（商城「发布商品」能力，当前供 mock 调用） */
    fun createProduct(
        name: String,
        category: ProductCategory,
        price: Double,
        rentPrice: Double?,
        description: String,
        inStock: Boolean = true
    ): ProductItem {
        val product = ProductItem(
            id = "p-${System.currentTimeMillis()}",
            name = name,
            category = category,
            price = price,
            rentPrice = rentPrice,
            description = description,
            imageUrl = "",
            rating = 5.0f,
            inStock = inStock
        )
        _products.value = listOf(product) + _products.value
        return product
    }

    /** 编辑商品 */
    fun updateProduct(product: ProductItem) {
        _products.value = _products.value.map { if (it.id == product.id) product else it }
    }

    /** 下架 / 删除商品 */
    fun deleteProduct(id: String) {
        _products.value = _products.value.filterNot { it.id == id }
        _cart.value = _cart.value.filterNot { it.product.id == id }
    }

    /** 商品上下架（库存开关） */
    fun setProductStock(id: String, inStock: Boolean) {
        _products.value = _products.value.map { if (it.id == id) it.copy(inStock = inStock) else it }
    }

    fun addToCart(product: ProductItem, isRent: Boolean) {
        val existing = _cart.value.find { it.product.id == product.id && it.isRent == isRent }
        _cart.value = if (existing != null) {
            _cart.value.map {
                if (it.product.id == product.id && it.isRent == isRent) it.copy(quantity = it.quantity + 1) else it
            }
        } else {
            _cart.value + CartItem(product, 1, isRent)
        }
    }

    fun removeFromCart(productId: String, isRent: Boolean) {
        _cart.value = _cart.value.filterNot { it.product.id == productId && it.isRent == isRent }
    }

    fun updateCartQuantity(productId: String, isRent: Boolean, quantity: Int) {
        if (quantity <= 0) {
            removeFromCart(productId, isRent)
            return
        }
        _cart.value = _cart.value.map {
            if (it.product.id == productId && it.isRent == isRent) it.copy(quantity = quantity) else it
        }
    }

    fun clearCart() {
        _cart.value = emptyList()
    }

    fun cartTotalCount(): Int = _cart.value.sumOf { it.quantity }

    fun cartTotalAmount(): Double = _cart.value.sumOf { item ->
        val unit = if (item.isRent) item.product.rentPrice ?: item.product.price else item.product.price
        unit * item.quantity
    }

    /** 购物车结算下单 */
    fun createOrder(address: String): Order {
        val items = _cart.value
        if (items.isEmpty()) throw IllegalArgumentException("购物车为空")
        val order = Order(
            id = "ord-${System.currentTimeMillis()}",
            productId = items.first().product.id,
            productName = if (items.size == 1) items.first().product.name else "${items.size} 件商品",
            productImage = "",
            quantity = cartTotalCount(),
            totalAmount = cartTotalAmount(),
            orderType = if (items.any { it.isRent }) OrderType.RENTAL else OrderType.PURCHASE,
            status = OrderStatus.PAID,
            address = address,
            createdAt = currentTimestamp()
        )
        _orders.value = listOf(order) + _orders.value
        clearCart()
        return order
    }

    /** 「立即购买」：单个商品直接进入结算清单（不触碰购物车）。 */
    fun startBuyNow(product: ProductItem, isRent: Boolean) {
        checkoutFromCart = false
        _checkoutItems.value = listOf(CartItem(product, 1, isRent))
    }

    /** 「购物车结算」：整单购物车快照进结算清单。 */
    fun startCartCheckout() {
        checkoutFromCart = true
        _checkoutItems.value = _cart.value.toList()
    }

    fun checkoutTotalCount(): Int = _checkoutItems.value.sumOf { it.quantity }

    fun checkoutTotalAmount(): Double = _checkoutItems.value.sumOf { item ->
        val unit = if (item.isRent) item.product.rentPrice ?: item.product.price else item.product.price
        unit * item.quantity
    }

    /** 结算清单下单：来源为购物车时同步清空购物车。 */
    fun createCheckoutOrder(
        address: String,
        paymentMethod: String = "微信支付",
        userId: String = ""
    ): Order {
        val items = _checkoutItems.value
        if (items.isEmpty()) throw IllegalArgumentException("结算清单为空")
        val order = Order(
            id = "ord-${System.currentTimeMillis()}",
            userId = userId,
            productId = items.first().product.id,
            productName = if (items.size == 1) items.first().product.name else "${items.size} 件商品",
            productImage = "",
            quantity = checkoutTotalCount(),
            totalAmount = checkoutTotalAmount(),
            orderType = if (items.any { it.isRent }) OrderType.RENTAL else OrderType.PURCHASE,
            status = OrderStatus.PAID,
            address = address,
            createdAt = currentTimestamp(),
            paymentMethod = paymentMethod
        )
        _orders.value = listOf(order) + _orders.value
        if (checkoutFromCart) clearCart()
        _checkoutItems.value = emptyList()
        return order
    }

    /** 取消订单 */
    fun cancelOrder(orderId: String) {
        _orders.value = _orders.value.map {
            if (it.id == orderId) it.copy(status = OrderStatus.CANCELLED) else it
        }
    }

    /** 确认收货 */
    fun confirmReceipt(orderId: String) {
        _orders.value = _orders.value.map {
            if (it.id == orderId) it.copy(status = OrderStatus.COMPLETED) else it
        }
    }

    private val timestampFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")

    private fun currentTimestamp(): String = LocalDateTime.now().format(timestampFormat)
}
