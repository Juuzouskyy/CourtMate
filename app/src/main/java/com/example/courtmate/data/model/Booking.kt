package com.example.courtmate.data.model

data class Booking(
    val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val courtId: String = "",
    val courtName: String = "",
    val date: String = "",
    val timeSlot: String = "",
    val totalPrice: Double = 0.0,
    val status: String = "pending_payment", // pending_payment, waiting_verification, confirmed, rejected, cancelled, completed
    val createdAt: Long = System.currentTimeMillis()
)
