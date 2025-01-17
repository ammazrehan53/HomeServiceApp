package com.example.homeserviceapp.ui.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.homeserviceapp.databinding.FragmentAdminHomeBinding
import com.example.homeserviceapp.ui.admin.AdminViewModel


class AdminHomeFragment : Fragment() {
    private var _binding: FragmentAdminHomeBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: AdminViewModel

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAdminHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(requireActivity()).get(AdminViewModel::class.java)

        observeViewModel()

        viewModel.loadServices()
        viewModel.loadBookings()
        viewModel.loadPosts()
    }

    private fun observeViewModel() {
        viewModel.services.observe(viewLifecycleOwner) { services ->
            binding.textViewServiceCount.text = "Total Services: ${services.size}"
            if (services.isNotEmpty()) {
                val averageRating = services.sumOf { it.rating } / services.size.toDouble()
                binding.textViewServiceAvgRating.text = "Average Service Rating: %.2f".format(averageRating)

                val mostPopularService = services.maxByOrNull { it.bookingCount }
                binding.textViewMostPopularService.text = "Most Popular Service: ${mostPopularService?.name ?: "N/A"}"
            } else {
                binding.textViewServiceAvgRating.text = "Average Service Rating: N/A"
                binding.textViewMostPopularService.text = "Most Popular Service: N/A"
            }
        }

        viewModel.bookings.observe(viewLifecycleOwner) { bookings ->
            binding.textViewBookingCount.text = "Total Bookings: ${bookings.size}"
            if (bookings.isNotEmpty()) {
                val averageBookingValue = bookings.sumOf { it.value } / bookings.size.toDouble()
                binding.textViewBookingAvgValue.text = "Average Booking Value: $%.2f".format(averageBookingValue)

                val highestBookingValue = bookings.maxOfOrNull { it.value }
                binding.textViewHighestBookingValue.text = "Highest Booking Value: $%.2f".format(highestBookingValue ?: 0.0)
            } else {
                binding.textViewBookingAvgValue.text = "Average Booking Value: N/A"
                binding.textViewHighestBookingValue.text = "Highest Booking Value: N/A"
            }
        }

        viewModel.posts.observe(viewLifecycleOwner) { posts ->
            binding.textViewPostCount.text = "Total Posts: ${posts.size}"
            if (posts.isNotEmpty()) {
                val averageLikes = posts.sumOf { it.likes }.toDouble() / posts.size
                binding.textViewPostAvgLikes.text = "Average Post Likes: %.2f".format(averageLikes)

                val mostLikedPost = posts.maxByOrNull { it.likes }
                binding.textViewMostLikedPost.text = "Most Liked Post: ${mostLikedPost?.title ?: "N/A"}"
            } else {
                binding.textViewPostAvgLikes.text = "Average Post Likes: N/A"
                binding.textViewMostLikedPost.text = "Most Liked Post: N/A"
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

