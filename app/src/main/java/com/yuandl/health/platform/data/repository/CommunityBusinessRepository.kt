package com.yuandl.health.platform.data.repository

import com.yuandl.health.platform.data.model.Comment
import com.yuandl.health.platform.data.model.CommunityPost
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * 社区本地 mock 仓库：帖子增删、点赞/取消点赞、评论。
 * 帖子数据初始为空，由界面发布或预置 mock 数据写入。
 */
object CommunityBusinessRepository {

    private val _posts = MutableStateFlow<List<CommunityPost>>(emptyList())
    val posts: StateFlow<List<CommunityPost>> = _posts.asStateFlow()

    fun seedPosts(initial: List<CommunityPost>) {
        if (_posts.value.isEmpty()) _posts.value = initial
    }

    fun publishPost(post: CommunityPost) {
        _posts.value = listOf(post) + _posts.value
    }

    fun deletePost(postId: String) {
        _posts.value = _posts.value.filterNot { it.id == postId }
    }

    /** 点赞 / 取消点赞，返回操作后的 isLiked 状态 */
    fun toggleLike(postId: String, userId: String): Boolean {
        var liked = false
        _posts.value = _posts.value.map { post ->
            if (post.id == postId) {
                val next = !post.isLiked
                liked = next
                post.copy(isLiked = next, likes = if (next) post.likes + 1 else (post.likes - 1).coerceAtLeast(0))
            } else post
        }
        return liked
    }

    fun addComment(postId: String, comment: Comment) {
        _posts.value = _posts.value.map { post ->
            if (post.id == postId) post.copy(comments = post.comments + comment) else post
        }
    }

    fun getComments(postId: String): List<Comment> =
        _posts.value.find { it.id == postId }?.comments ?: emptyList()
}
