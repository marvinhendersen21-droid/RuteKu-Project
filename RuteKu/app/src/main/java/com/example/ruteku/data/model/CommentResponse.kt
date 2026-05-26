package com.example.ruteku.data.model

data class CommentResponse(
    val success: Boolean,
    val message: String,
    val comments: List<PostComment>
)

