package com.example.homeserviceapp.data.modal

data class UserProfile(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val mobile: String = "",
    val isAdmin: Boolean = false
) {
    // Required empty constructor for Firestore
    constructor() : this("", "", "", "", false)
}

