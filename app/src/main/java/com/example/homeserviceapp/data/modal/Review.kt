package com.example.homeserviceapp.data.modal

data class Review(
    val id: String = "",
    val userId: String = "",
    val serviceId: String = "",
    val bookingId: String = "",
    val rating: Float = 0f,
    val comment: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

