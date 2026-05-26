package com.example.ruteku.data.model

data class ContributorResponse(
    val success: Boolean,
    val message: String,
    val contributors: List<Contributor>
)

data class Contributor(
    val id: Int,
    val full_name: String,
    val username: String?,
    val email: String?,
    val total_posts: Int,
    val total_likes_received: Int,
    val total_comments: Int,
    val contribution_score: Int
)