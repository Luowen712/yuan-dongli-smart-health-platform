package com.yuandl.health.platform.data.model

data class PainRecord(
    val id: String,
    val level: Int,
    val bodyPart: String,
    val description: String? = null,
    val timestamp: String
)

enum class PainLevel(val value: Int, val displayName: String, val colorHex: String) {
    NONE(0, "无痛", "#34A853"),
    MILD(1, "轻度", "#8BC34A"),
    MODERATE(2, "中度", "#FBBC04"),
    SEVERE(3, "重度", "#FF9800"),
    EXTREME(4, "剧痛", "#EA4335")
}
