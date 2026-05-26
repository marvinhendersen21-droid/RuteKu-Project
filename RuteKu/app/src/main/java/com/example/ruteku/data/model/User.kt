package com.example.ruteku.data.model

data class User(
    val id: Int,
    val full_name: String,
    val username: String,
    val email: String,
    val phone: String?,
    val location: String?,
    val profile_photo: String?,
    val created_at: String?
)