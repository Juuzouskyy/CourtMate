package com.example.courtmate.data.model

data class Payment(
    val id: String = "",
    val bookingId: String = "",
    val userId: String = "",
    val amount: Double = 0.0,
    val bankName: String = "BCA",
    val accountNumber: String = "1234567890",
    val transferProofUrl: String = "",
    val status: String = "pending", // pending, verified, rejected
    val createdAt: Long = System.currentTimeMillis()
)
