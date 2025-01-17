package com.example.homeserviceapp.ui.profile

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.homeserviceapp.data.modal.UserProfile
import com.example.homeserviceapp.data.repository.UserRepository
import kotlinx.coroutines.launch

class ProfileViewModel : ViewModel() {
    private val repository = UserRepository()

    private val _userProfile = MutableLiveData<UserProfile>()
    val userProfile: LiveData<UserProfile> = _userProfile

    private val _updateResult = MutableLiveData<Boolean>()
    val updateResult: LiveData<Boolean> = _updateResult

    fun getUserProfile() {
        viewModelScope.launch {
            val profile = repository.getUserProfile()
            _userProfile.value = profile ?: UserProfile()
        }
    }

    fun updateProfile(name: String, email: String) {
        viewModelScope.launch {
            val currentProfile = _userProfile.value ?: return@launch
            val updatedProfile = currentProfile.copy(name = name, email = email)
            val result = repository.updateUserProfile(updatedProfile)
            _updateResult.value = result
            if (result) {
                _userProfile.value = updatedProfile
            }
        }
    }
}

