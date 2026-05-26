package com.example.ruteku.data.model

data class ProfileStatsResponse(
    val success: Boolean,
    val message: String,
    val stats: ProfileStats?
)

data class ProfileStats(
    val active_reports: Int,
    val total_likes: Int,
    val contributor_score: Int
)