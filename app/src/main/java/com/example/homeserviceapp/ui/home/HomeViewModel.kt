package com.example.homeserviceapp.ui.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.homeserviceapp.data.modal.Booking
import com.example.homeserviceapp.data.modal.Service
import com.example.homeserviceapp.data.repository.BookingRepository
import com.example.homeserviceapp.data.repository.ServiceRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import java.util.*

class HomeViewModel : ViewModel() {
    private val serviceRepository = ServiceRepository()
    private val bookingRepository = BookingRepository()

    private val _services = MutableLiveData<List<Service>>()
    val services: LiveData<List<Service>> = _services

    private val _bookingStatus = MutableLiveData<BookingStatus>()
    val bookingStatus: LiveData<BookingStatus> = _bookingStatus

    fun loadServices() {
        viewModelScope.launch {
            _services.value = serviceRepository.getServices()
        }
    }

    fun bookService(service: Service) {
        viewModelScope.launch {
            val currentUser = FirebaseAuth.getInstance().currentUser
            if (currentUser != null) {
                val booking = Booking(
                    id = "",
                    userId = currentUser.uid,
                    serviceId = service.id,
                    serviceName = service.name,
                    date = Date(),
                    status = "Pending",
                    value = service.price
                )
                val result = bookingRepository.addBooking(booking)
                _bookingStatus.value = if (result) {
                    BookingStatus(true, "Booking successful")
                } else {
                    BookingStatus(false, "Booking failed")
                }
            } else {
                _bookingStatus.value = BookingStatus(false, "User not logged in")
            }
        }
    }
}

data class BookingStatus(val success: Boolean, val message: String)

