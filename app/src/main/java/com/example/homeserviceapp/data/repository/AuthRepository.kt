package com.example.homeserviceapp.data.repository

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import com.example.homeserviceapp.data.modal.UserProfile

class AuthRepository {
    private val TAG = "AuthRepository"
    private val firebaseAuth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()
    private val adminEmail = "ammazrehan12@gmail.com"

    suspend fun login(email: String, password: String): Result<UserProfile> {
        return try {
            val authResult = firebaseAuth.signInWithEmailAndPassword(email, password).await()
            val user = authResult.user
            if (user != null) {
                Log.d(TAG, "User authenticated successfully with ID: ${user.uid}")
                val isAdmin = email == adminEmail
                val userProfile = if (isAdmin) {
                    UserProfile(id = user.uid, name = "Admin", email = email, isAdmin = true)
                } else {
                    getUserProfile(user.uid)
                }
                if (userProfile != null) {
                    Log.d(TAG, "User profile retrieved - isAdmin: ${userProfile.isAdmin}")
                    Result.success(userProfile)
                } else {
                    Log.e(TAG, "User profile not found for ID: ${user.uid}")
                    Result.failure(Exception("User profile not found"))
                }
            } else {
                Log.e(TAG, "Authentication failed - user is null")
                Result.failure(Exception("Authentication failed"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Login error: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun signup(email: String, password: String, name: String): Result<Boolean> {
        return try {
            val authResult = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
            val user = authResult.user
            if (user != null) {
                val userProfile = UserProfile(id = user.uid, name = name, email = email, isAdmin = false)
                firestore.collection("users").document(user.uid).set(userProfile).await()
                Result.success(true)
            } else {
                Result.failure(Exception("User creation failed"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Signup error: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun resetPassword(email: String): Result<Unit> {
        return try {
            firebaseAuth.sendPasswordResetEmail(email).await()
            Log.d(TAG, "Password reset email sent to $email")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Password reset error: ${e.message}", e)
            Result.failure(e)
        }
    }

    private suspend fun getUserProfile(userId: String): UserProfile? {
        return try {
            val documentSnapshot = firestore.collection("users").document(userId).get().await()
            documentSnapshot.toObject(UserProfile::class.java)
        } catch (e: Exception) {
            Log.e(TAG, "Error getting user profile: ${e.message}", e)
            null
        }
    }

    fun getAdminEmail(): String {
        return adminEmail
    }
}

