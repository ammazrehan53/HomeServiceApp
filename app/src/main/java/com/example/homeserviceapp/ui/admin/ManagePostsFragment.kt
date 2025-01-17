package com.example.homeserviceapp.ui.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import android.app.AlertDialog
import com.example.homeserviceapp.data.modal.Post
import com.example.homeserviceapp.databinding.FragmentManagePostsBinding

class ManagePostsFragment : Fragment() {
    private var _binding: FragmentManagePostsBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: AdminViewModel
    private lateinit var postAdapter: PostAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentManagePostsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(requireActivity()).get(AdminViewModel::class.java)

        setupRecyclerView()
        setupListeners()
        observeViewModel()

        viewModel.loadPosts()
    }

    private fun setupRecyclerView() {
        postAdapter = PostAdapter(
            onDeleteClick = { post -> showDeletePostDialog(post) }
        )
        binding.recyclerViewPosts.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = postAdapter
            setHasFixedSize(true)
        }
    }

    private fun setupListeners() {
        binding.buttonAddPost.setOnClickListener {
            val title = binding.editTextPostTitle.text.toString()
            val content = binding.editTextPostContent.text.toString()

            if (title.isNotBlank() && content.isNotBlank()) {
                val newPost = Post("", title, content)
                viewModel.addPost(newPost)
                clearPostInputFields()
            } else {
                Toast.makeText(requireContext(), "Please fill all post fields", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun observeViewModel() {
        viewModel.posts.observe(viewLifecycleOwner) { posts ->
            postAdapter.submitList(posts)
        }

        viewModel.operationStatus.observe(viewLifecycleOwner) { status ->
            Toast.makeText(requireContext(), status.message, Toast.LENGTH_SHORT).show()
        }
    }

    private fun showDeletePostDialog(post: Post) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Post")
            .setMessage("Are you sure you want to delete this post?")
            .setPositiveButton("Delete") { _, _ ->
                viewModel.deletePost(post.id)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun clearPostInputFields() {
        binding.editTextPostTitle.text.clear()
        binding.editTextPostContent.text.clear()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

