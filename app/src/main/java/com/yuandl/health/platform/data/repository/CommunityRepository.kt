package com.yuandl.health.platform.data.repository

import com.yuandl.health.platform.data.model.CommunityPost
import com.yuandl.health.platform.data.model.Comment
import com.yuandl.health.platform.data.network.RetrofitClient
import com.yuandl.health.platform.data.network.CommentRequest
import com.yuandl.health.platform.data.network.CreatePostRequest

object CommunityRepository {
    suspend fun getPosts(page: Int = 1, sortBy: String = "latest"): Result<List<CommunityPost>> {
        return try {
            val response = RetrofitClient.apiService.getCommunityPosts(page, sortBy)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("获取帖子列表失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createPost(
        title: String,
        content: String,
        images: List<String>? = null,
        tags: List<String>? = null
    ): Result<CommunityPost> {
        return try {
            val request = CreatePostRequest(title, content, images, tags)
            val response = RetrofitClient.apiService.createPost(request)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("发布失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addComment(postId: String, content: String): Result<Comment> {
        return try {
            val request = CommentRequest(content)
            val response = RetrofitClient.apiService.addComment(postId, request)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("评论失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
