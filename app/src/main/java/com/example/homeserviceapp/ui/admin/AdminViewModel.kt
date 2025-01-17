package com.example.homeserviceapp.ui.admin

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.homeserviceapp.data.modal.Booking
import com.example.homeserviceapp.data.modal.Post
import com.example.homeserviceapp.data.modal.Service
import com.example.homeserviceapp.data.repository.BookingRepository
import com.example.homeserviceapp.data.repository.PostRepository
import com.example.homeserviceapp.data.repository.ServiceRepository
import kotlinx.coroutines.launch

class AdminViewModel : ViewModel() {
    private val serviceRepository = ServiceRepository()
    private val bookingRepository = BookingRepository()
    private val postRepository = PostRepository()

    private val _services = MutableLiveData<List<Service>>()
    val services: LiveData<List<Service>> = _services

    private val _bookings = MutableLiveData<List<Booking>>()
    val bookings: LiveData<List<Booking>> = _bookings

    private val _posts = MutableLiveData<List<Post>>()
    val posts: LiveData<List<Post>> = _posts

    private val _operationStatus = MutableLiveData<OperationStatus>()
    val operationStatus: LiveData<OperationStatus> = _operationStatus

    fun loadServices() {
        viewModelScope.launch {
            _services.value = serviceRepository.getServices()
        }
    }

    fun loadBookings() {
        viewModelScope.launch {
            _bookings.value = bookingRepository.getBookings(isAdmin = true)
        }
    }

    fun loadPosts() {
        viewModelScope.launch {
            _posts.value = postRepository.getPosts()
        }
    }

    fun addService(service: Service) {
        viewModelScope.launch {
            val result = serviceRepository.addService(service)
            _operationStatus.value = OperationStatus(result, if (result) "Service added successfully" else "Failed to add service")
            if (result) loadServices()
        }
    }

    fun updateService(service: Service) {
        viewModelScope.launch {
            val result = serviceRepository.updateService(service)
            _operationStatus.value = OperationStatus(result, if (result) "Service updated successfully" else "Failed to update service")
            if (result) loadServices()
        }
    }

    fun deleteService(serviceId: String) {
        viewModelScope.launch {
            val result = serviceRepository.deleteService(serviceId)
            _operationStatus.value = OperationStatus(result, if (result) "Service deleted successfully" else "Failed to delete service")
            if (result) loadServices()
        }
    }

    fun updateBookingStatus(bookingId: String, newStatus: String) {
        viewModelScope.launch {
            val result = bookingRepository.updateBookingStatus(bookingId, newStatus)
            _operationStatus.value = OperationStatus(result, if (result) "Booking status updated successfully" else "Failed to update booking status")
            if (result) loadBookings()
        }
    }

    fun addPost(post: Post) {
        viewModelScope.launch {
            val result = postRepository.addPost(post)
            _operationStatus.value = OperationStatus(result, if (result) "Post added successfully" else "Failed to add post")
            if (result) loadPosts()
        }
    }

    fun deletePost(postId: String) {
        viewModelScope.launch {
            val result = postRepository.deletePost(postId)
            _operationStatus.value = OperationStatus(result, if (result) "Post deleted successfully" else "Failed to delete post")
            if (result) loadPosts()
        }
    }
}

data class OperationStatus(val success: Boolean, val message: String)

