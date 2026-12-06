package com.example.courtmate.data.model

data class Schedule(
    val id: String = "",
    val courtId: String = "",
    val date: String = "", // e.g. "2026-11-20"
    val timeSlot: String = "", // e.g. "08:00 - 10:00"
    val isAvailable: Boolean = true,
    val price: Double = 100000.0
)
