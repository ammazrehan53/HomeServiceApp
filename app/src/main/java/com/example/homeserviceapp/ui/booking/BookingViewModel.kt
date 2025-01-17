package com.example.homeserviceapp.ui.booking

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.homeserviceapp.data.modal.Booking
import com.example.homeserviceapp.data.repository.BookingRepository
import kotlinx.coroutines.launch

class BookingViewModel : ViewModel() {
    private val bookingRepository = BookingRepository()

    private val _bookings = MutableLiveData<List<Booking>>()
    val bookings: LiveData<List<Booking>> = _bookings

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    fun loadBookings() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val result = bookingRepository.getBookings()
                _bookings.value = result
            } catch (e: Exception) {
                _error.value = "Failed to load bookings: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
}

