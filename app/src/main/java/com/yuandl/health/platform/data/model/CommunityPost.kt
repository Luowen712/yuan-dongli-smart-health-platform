package com.yuandl.health.platform.data.model

data class CommunityPost(
    val id: String,
    val authorId: String,
    val authorName: String,
    val authorAvatar: String,
    val title: String,
    val content: String,
    val images: List<String>,
    val location: String = "",
    val tags: List<String>,
    val likes: Int,
    val comments: List<Comment>,
    val isLiked: Boolean,
    val createdAt: String
)

data class Comment(
    val id: String,
    val authorId: String,
    val authorName: String,
    val authorAvatar: String,
    val content: String,
    val createdAt: String
)
