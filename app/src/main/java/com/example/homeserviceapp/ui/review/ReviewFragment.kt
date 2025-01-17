package com.example.homeserviceapp.ui.review

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.homeserviceapp.data.modal.Review
import com.example.homeserviceapp.databinding.FragmentReviewBinding
import com.google.firebase.auth.FirebaseAuth

class ReviewFragment : Fragment() {

    private var _binding: FragmentReviewBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: ReviewViewModel
    private lateinit var reviewAdapter: ReviewAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        Log.d("ReviewFragment", "onCreateView called")
        _binding = FragmentReviewBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        Log.d("ReviewFragment", "onViewCreated called")
        viewModel = ViewModelProvider(this).get(ReviewViewModel::class.java)

        setupRecyclerView()
        observeViewModel()

        arguments?.getString("serviceId")?.let { serviceId ->
            Log.d("ReviewFragment", "Loading reviews for serviceId: $serviceId")
            viewModel.loadReviewsForService(serviceId)
        }

        arguments?.getString("bookingId")?.let { bookingId ->
            Log.d("ReviewFragment", "Getting review for bookingId: $bookingId")
            viewModel.getReviewForBooking(bookingId)
        }

        binding.buttonSubmitReview.setOnClickListener {
            submitReview()
        }
    }

    private fun setupRecyclerView() {
        reviewAdapter = ReviewAdapter()
        binding.recyclerViewReviews.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = reviewAdapter
        }
    }

    private fun observeViewModel() {
        viewModel.reviews.observe(viewLifecycleOwner) { reviews ->
            Log.d("ReviewFragment", "Received ${reviews.size} reviews")
            reviewAdapter.submitList(reviews)
            updateUI(reviews.isEmpty())

            val bookingId = arguments?.getString("bookingId")
            val userReview = reviews.find { it.bookingId == bookingId }
            if (userReview != null) {
                Log.d("ReviewFragment", "User has already submitted a review for this booking")
                binding.ratingBarReview.rating = userReview.rating
                binding.editTextReviewComment.setText(userReview.comment)
                binding.buttonSubmitReview.isEnabled = false
                binding.buttonSubmitReview.text = "Review Submitted"
            } else {
                binding.buttonSubmitReview.isEnabled = true
                binding.buttonSubmitReview.text = "Submit Review"
            }
        }

        viewModel.operationStatus.observe(viewLifecycleOwner) { success ->
            if (success) {
                Toast.makeText(requireContext(), "Review submitted successfully", Toast.LENGTH_SHORT).show()
                clearInputFields()
                arguments?.getString("serviceId")?.let { serviceId ->
                    viewModel.loadReviewsForService(serviceId)
                }
            } else {
                Toast.makeText(requireContext(), "Failed to submit review", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun submitReview() {
        val rating = binding.ratingBarReview.rating
        val comment = binding.editTextReviewComment.text.toString()
        val serviceId = arguments?.getString("serviceId")
        val bookingId = arguments?.getString("bookingId")
        val userId = FirebaseAuth.getInstance().currentUser?.uid

        if (serviceId == null || bookingId == null || userId == null) {
            Log.e("ReviewFragment", "Missing required data for review submission")
            Toast.makeText(requireContext(), "Error: Missing required data", Toast.LENGTH_SHORT).show()
            return
        }

        val review = Review(
            userId = userId,
            serviceId = serviceId,
            bookingId = bookingId,
            rating = rating,
            comment = comment
        )

        Log.d("ReviewFragment", "Submitting review: $review")
        viewModel.addReview(review)
    }

    private fun updateUI(isEmpty: Boolean) {
        if (isEmpty) {
            binding.recyclerViewReviews.visibility = View.GONE
            binding.textViewNoReviews.visibility = View.VISIBLE
        } else {
            binding.recyclerViewReviews.visibility = View.VISIBLE
            binding.textViewNoReviews.visibility = View.GONE
        }
    }

    private fun clearInputFields() {
        binding.ratingBarReview.rating = 0f
        binding.editTextReviewComment.text.clear()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

