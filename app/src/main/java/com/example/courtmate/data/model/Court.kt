package com.example.courtmate.data.model

data class Court(
    val id: String = "",
    val name: String = "",
    val type: String = "Vinyl",
    val pricePerHour: Double = 0.0,
    val description: String = "",
    val imageUrl: String = "",
    val isOpen: Boolean = true,
    val rating: Double = 4.8,
    val reviewCount: Int = 0,
    val facilities: List<String> = emptyList()
)
