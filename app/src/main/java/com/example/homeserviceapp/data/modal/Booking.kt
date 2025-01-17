package com.example.homeserviceapp.data.modal

import java.util.Date

data class Booking(
    val id: String = "",
    val userId: String = "",
    val serviceId: String = "",
    val serviceName: String = "",
    val date: Date = Date(),
    val status: String = "",
    val value: Double = 0.0
)

