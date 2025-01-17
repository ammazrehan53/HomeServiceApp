package com.example.homeserviceapp.data.repository

import com.example.homeserviceapp.data.modal.UserProfile
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class UserRepository {
    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()
    private val usersCollection = firestore.collection("users")

    suspend fun getUserProfile(): UserProfile? {
        val currentUser = auth.currentUser ?: return null
        return try {
            val document = usersCollection.document(currentUser.uid).get().await()
            document.toObject(UserProfile::class.java)
        } catch (e: Exception) {
            null
        }
    }

    suspend fun updateUserProfile(userProfile: UserProfile): Boolean {
        return try {
            usersCollection.document(userProfile.id).set(userProfile).await()
            true
        } catch (e: Exception) {
            false
        }
    }
}

