package com.example.homeserviceapp.ui.review

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.homeserviceapp.data.modal.Review
import com.example.homeserviceapp.data.repository.BookingRepository
import kotlinx.coroutines.launch

class ReviewViewModel : ViewModel() {
    private val bookingRepository = BookingRepository()

    private val _reviews = MutableLiveData<List<Review>>()
    val reviews: LiveData<List<Review>> = _reviews

    private val _operationStatus = MutableLiveData<Boolean>()
    val operationStatus: LiveData<Boolean> = _operationStatus

    fun loadReviewsForService(serviceId: String) {
        viewModelScope.launch {
            try {
                _reviews.value = bookingRepository.getReviewsForService(serviceId)
            } catch (e: Exception) {
                Log.e("ReviewViewModel", "Error loading reviews: ${e.message}")
                _reviews.value = emptyList()
            }
        }
    }

    fun addReview(review: Review) {
        viewModelScope.launch {
            try {
                _operationStatus.value = bookingRepository.addReview(review)
            } catch (e: Exception) {
                Log.e("ReviewViewModel", "Error adding review: ${e.message}")
                _operationStatus.value = false
            }
        }
    }

    fun getReviewForBooking(bookingId: String) {
        viewModelScope.launch {
            try {
                val review = bookingRepository.getReviewForBooking(bookingId)
                _reviews.value = listOfNotNull(review)
            } catch (e: Exception) {
                Log.e("ReviewViewModel", "Error getting review for booking: ${e.message}")
                _reviews.value = emptyList()
            }
        }
    }
}

