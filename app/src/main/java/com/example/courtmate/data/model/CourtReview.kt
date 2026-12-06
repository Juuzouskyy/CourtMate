package com.example.courtmate.data.model

data class CourtReview(
    val id: String = "",
    val courtId: String = "",
    val userId: String = "",
    val userName: String = "",
    val rating: Float = 5.0f,
    val comment: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
