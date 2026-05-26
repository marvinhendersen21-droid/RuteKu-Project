package com.example.ruteku.data.model

data class FavoriteRouteResponse(
    val success: Boolean,
    val message: String,
    val favorites: List<FavoriteRoute>
)

data class FavoriteRoute(
    val id: Int,
    val user_id: Int,
    val origin: String,
    val destination: String,
    val estimated_time_minute: Int,
    val transit_count: Int,
    val transport_summary: String?,
    val route_json: String?,
    val created_at: String?
)