package com.example.homeserviceapp.data.repository

import com.example.homeserviceapp.data.modal.Post
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class PostRepository {
    private val db = FirebaseFirestore.getInstance()
    private val postsCollection = db.collection("posts")

    suspend fun getPosts(): List<Post> {
        return try {
            val snapshot = postsCollection.get().await()
            snapshot.toObjects(Post::class.java)
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun addPost(post: Post): Boolean {
        return try {
            val documentReference = postsCollection.add(post).await()
            val updatedPost = post.copy(id = documentReference.id)
            postsCollection.document(documentReference.id).set(updatedPost).await()
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun deletePost(postId: String): Boolean {
        return try {
            postsCollection.document(postId).delete().await()
            true
        } catch (e: Exception) {
            false
        }
    }
}

