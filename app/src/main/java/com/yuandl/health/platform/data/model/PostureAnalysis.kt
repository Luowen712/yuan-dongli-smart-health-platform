package com.yuandl.health.platform.data.model

data class PostureAnalysisResult(
    val overallScore: Float,
    val issues: List<PostureIssue>,
    val recommendations: List<String>,
    val timestamp: String
)

data class PostureIssue(
    val type: PostureIssueType,
    val severity: SeverityLevel,
    val description: String,
    val affectedArea: String,
    val suggestion: String
)

enum class PostureIssueType(val displayName: String) {
    HIGH_SHOULDER("高低肩"),
    ANTERIOR_PELVIC_TILT("骨盆前倾"),
    FORWARD_HEAD("头前倾"),
    ROUND_SHOULDER("圆肩"),
    SCOLIOSIS("脊柱侧弯"),
    KNOCK_KNEES("膝外翻"),
    BOW_LEGS("膝内翻"),
    FLAT_FOOT("扁平足")
}

enum class SeverityLevel(val displayName: String, val colorHex: String) {
    MILD("轻度", "#34A853"),
    MODERATE("中度", "#FBBC04"),
    SEVERE("重度", "#EA4335")
}
