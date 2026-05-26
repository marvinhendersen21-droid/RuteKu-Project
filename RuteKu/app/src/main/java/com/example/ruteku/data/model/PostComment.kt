package com.example.ruteku.data.model

data class PostComment(
    val id: Int,
    val post_id: Int?,
    val user_id: Int,
    val full_name: String,
    val username: String?,
    val comment: String,
    val profile_photo: String?,
    val created_at: String?
)