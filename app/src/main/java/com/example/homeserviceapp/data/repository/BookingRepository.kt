package com.example.homeserviceapp.data.repository

import com.example.homeserviceapp.data.modal.Booking
import com.example.homeserviceapp.data.modal.Review
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class BookingRepository {
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val bookingsCollection = db.collection("bookings")
    private val reviewsCollection = db.collection("reviews")

    suspend fun getBookings(isAdmin: Boolean = false): List<Booking> {
        return try {
            val currentUser = auth.currentUser ?: throw Exception("User not logged in")
            val query = if (isAdmin) {
                bookingsCollection
            } else {
                bookingsCollection.whereEqualTo("userId", currentUser.uid)
            }
            val snapshot = query.get().await()
            snapshot.toObjects(Booking::class.java)
        } catch (e: Exception) {
            throw e
        }
    }

    suspend fun addBooking(booking: Booking): Boolean {
        return try {
            val documentReference = bookingsCollection.add(booking).await()
            val updatedBooking = booking.copy(id = documentReference.id)
            bookingsCollection.document(documentReference.id).set(updatedBooking).await()
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun updateBookingStatus(bookingId: String, newStatus: String): Boolean {
        return try {
            bookingsCollection.document(bookingId).update("status", newStatus).await()
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun addReview(review: Review): Boolean {
        return try {
            val documentReference = reviewsCollection.add(review).await()
            val updatedReview = review.copy(id = documentReference.id)
            reviewsCollection.document(documentReference.id).set(updatedReview).await()
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun getReviewsForService(serviceId: String): List<Review> {
        return try {
            val snapshot = reviewsCollection.whereEqualTo("serviceId", serviceId).get().await()
            snapshot.toObjects(Review::class.java)
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getReviewForBooking(bookingId: String): Review? {
        return try {
            val snapshot = reviewsCollection.whereEqualTo("bookingId", bookingId).limit(1).get().await()
            snapshot.documents.firstOrNull()?.toObject(Review::class.java)
        } catch (e: Exception) {
            null
        }
    }
}

