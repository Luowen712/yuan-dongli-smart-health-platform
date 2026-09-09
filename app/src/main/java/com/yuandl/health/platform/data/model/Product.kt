package com.yuandl.health.platform.data.model

data class Product(
    val id: String,
    val name: String,
    val category: ProductCategory,
    val price: Double,
    val rentPrice: Double?,
    val description: String,
    val imageUrl: String,
    val images: List<String>,
    val specifications: Map<String, String>,
    val inStock: Boolean,
    val rating: Float
)

enum class ProductCategory(val displayName: String) {
    MASSAGE_GUN("筋膜枪"),
    TENS_DEVICE("TENS理疗仪"),
    KINESIOLOGY_TAPE("肌内效贴布"),
    FOAM_ROLLER("泡沫轴"),
    RESISTANCE_BAND("弹力带"),
    HOT_PACK("热敷包"),
    COLD_PACK("冷敷包"),
    BRACE("护具")
}
