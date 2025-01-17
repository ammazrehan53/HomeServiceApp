package com.example.homeserviceapp.ui.auth

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.homeserviceapp.data.repository.AuthRepository
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {
    private val TAG = "AuthViewModel"
    private val authRepository = AuthRepository()

    private val _authResult = MutableLiveData<AuthResult>()
    val authResult: LiveData<AuthResult> = _authResult

    private val _adminEmail = MutableLiveData<String>()
    val adminEmail: LiveData<String> = _adminEmail

    init {
        _adminEmail.value = authRepository.getAdminEmail()
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            try {
                Log.d(TAG, "Attempting login - email: $email")
                val result = authRepository.login(email, password)
                result.fold(
                    onSuccess = { userProfile ->
                        Log.d(TAG, "Login successful - userProfile.isAdmin: ${userProfile.isAdmin}")
                        when {
                            userProfile.isAdmin -> {
                                Log.d(TAG, "Admin login successful")
                                _authResult.postValue(AuthResult.AdminSuccess)
                            }
                            else -> {
                                Log.d(TAG, "User login successful")
                                _authResult.postValue(AuthResult.UserSuccess)
                            }
                        }
                    },
                    onFailure = { e ->
                        Log.e(TAG, "Login failed: ${e.message}", e)
                        _authResult.postValue(AuthResult.Error(e.message ?: "Login failed"))
                    }
                )
            } catch (e: Exception) {
                Log.e(TAG, "Login error: ${e.message}", e)
                _authResult.postValue(AuthResult.Error(e.message ?: "An unexpected error occurred"))
            }
        }
    }

    fun signup(name: String, email: String, password: String) {
        viewModelScope.launch {
            try {
                Log.d(TAG, "Attempting signup - email: $email")
                val result = authRepository.signup(email, password, name)
                result.fold(
                    onSuccess = {
                        Log.d(TAG, "Signup successful")
                        _authResult.postValue(AuthResult.UserSuccess)
                    },
                    onFailure = { e ->
                        Log.e(TAG, "Signup failed: ${e.message}", e)
                        _authResult.postValue(AuthResult.Error(e.message ?: "Signup failed"))
                    }
                )
            } catch (e: Exception) {
                Log.e(TAG, "Signup error: ${e.message}", e)
                _authResult.postValue(AuthResult.Error(e.message ?: "An unexpected error occurred"))
            }
        }
    }

    fun resetPassword(email: String) {
        viewModelScope.launch {
            try {
                Log.d(TAG, "Attempting password reset for email: $email")
                val result = authRepository.resetPassword(email)
                result.fold(
                    onSuccess = {
                        Log.d(TAG, "Password reset email sent successfully")
                        _authResult.postValue(AuthResult.ResetSuccess)
                    },
                    onFailure = { e ->
                        Log.e(TAG, "Password reset failed: ${e.message}", e)
                        _authResult.postValue(AuthResult.Error(e.message ?: "Password reset failed"))
                    }
                )
            } catch (e: Exception) {
                Log.e(TAG, "Password reset error: ${e.message}", e)
                _authResult.postValue(AuthResult.Error(e.message ?: "An unexpected error occurred"))
            }
        }
    }
}

sealed class AuthResult {
    object AdminSuccess : AuthResult()
    object UserSuccess : AuthResult()
    object ResetSuccess : AuthResult()
    data class Error(val message: String) : AuthResult()
}

