package com.example.homeserviceapp.ui.main

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.homeserviceapp.data.modal.Post
import com.example.homeserviceapp.data.repository.PostRepository

import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {
    private val postRepository = PostRepository()

    private val _posts = MutableLiveData<List<Post>>()
    val posts: LiveData<List<Post>> = _posts

    fun loadPosts() {
        viewModelScope.launch {
            _posts.value = postRepository.getPosts()
        }
    }
}

