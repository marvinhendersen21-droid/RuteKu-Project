package com.example.ruteku.data.model

data class RouteSearchResponse(
    val success: Boolean,
    val message: String,
    val route: RouteResult?
)

data class RouteResult(
    val origin: String,
    val destination: String,
    val estimated_time_minute: Int,
    val transit_count: Int,
    val segments: List<RouteSegment>,
    val steps: List<String>
)

data class RouteSegment(
    val segment_type: String,
    val transport_type: String,
    val line_id: Int?,
    val line_name: String?,
    val direction: String?,
    val color: String?,
    val from: String,
    val to: String,
    val stops: List<RouteStop>?,
    val polyline: List<RoutePoint>,
    val instruction: String,
    val distance_meter: Int?,
    val walking_time_minute: Int?
)

data class RouteStop(
    val id: Int,
    val name: String,
    val type: String,
    val lat: Double,
    val lng: Double,
    val stop_order: Int
)

data class RoutePoint(
    val lat: Double,
    val lng: Double
)