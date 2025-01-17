package com.example.homeserviceapp.data.repository

import com.example.homeserviceapp.data.modal.Service
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class ServiceRepository {
    private val db = FirebaseFirestore.getInstance()
    private val servicesCollection = db.collection("services")

    suspend fun getServices(): List<Service> {
        return try {
            val snapshot = servicesCollection.get().await()
            snapshot.toObjects(Service::class.java)
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun addService(service: Service): Boolean {
        return try {
            val documentReference = servicesCollection.add(service).await()
            val updatedService = service.copy(id = documentReference.id)
            servicesCollection.document(documentReference.id).set(updatedService).await()
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun updateService(service: Service): Boolean {
        return try {
            servicesCollection.document(service.id).set(service).await()
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun deleteService(serviceId: String): Boolean {
        return try {
            servicesCollection.document(serviceId).delete().await()
            true
        } catch (e: Exception) {
            false
        }
    }
}

