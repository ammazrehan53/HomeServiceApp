package com.example.homeserviceapp.data.modal

data class Service(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val price: Double = 0.0,
    val rating: Double = 0.0,
    val bookingCount: Int = 0
)

