package com.example.courtmate.data.model

data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val password: String = "123456",
    val role: String = "customer", // "customer" or "admin"
    val phone: String = "",
    val bio: String = "",
    val avatarUrl: String = ""
)
