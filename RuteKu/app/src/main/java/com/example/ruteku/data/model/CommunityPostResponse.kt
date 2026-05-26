package com.example.ruteku.data.model

data class CommunityPostResponse(
    val success: Boolean,
    val message: String,
    val posts: List<CommunityPost>
)

data class CommunityPost(
    val id: Int,
    val user_id: Int,
    val full_name: String,
    val username: String?,
    val email: String?,
    val category: String,
    val location: String,
    val content: String,
    val image_url: String?,
    val images: List<String>?,
    val like_count: Int,
    val comment_count: Int,
    val share_count: Int,
    val created_at: String,
    val is_liked: Int
)