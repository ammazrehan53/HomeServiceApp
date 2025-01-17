package com.example.homeserviceapp.ui.booking

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.homeserviceapp.R
import com.example.homeserviceapp.databinding.FragmentBookingBinding

class BookingFragment : Fragment() {

    private var _binding: FragmentBookingBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: BookingViewModel
    private lateinit var bookingAdapter: BookingAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentBookingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(this).get(BookingViewModel::class.java)

        setupRecyclerView()
        observeViewModel()

        viewModel.loadBookings()
    }

    private fun setupRecyclerView() {
        bookingAdapter = BookingAdapter(
            isAdmin = false,
            onReviewClick = { booking ->
                try {
                    val bundle = Bundle().apply {
                        putString("serviceId", booking.serviceId)
                        putString("bookingId", booking.id)
                    }
                    findNavController().navigate(R.id.action_bookingFragment_to_reviewFragment, bundle)
                } catch (e: Exception) {
                    Log.e("BookingFragment", "Navigation error: ${e.message}")
                    Toast.makeText(requireContext(), "Error opening review page", Toast.LENGTH_SHORT).show()
                }
            }
        )
        binding.recyclerViewBookings.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = bookingAdapter
        }
    }

    private fun observeViewModel() {
        viewModel.bookings.observe(viewLifecycleOwner) { bookings ->
            bookingAdapter.submitList(bookings)
            updateUI(bookings.isEmpty())
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        viewModel.error.observe(viewLifecycleOwner) { errorMessage ->
            errorMessage?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_LONG).show()
                updateUI(true)
            }
        }
    }

    private fun updateUI(isEmpty: Boolean) {
        if (isEmpty) {
            binding.recyclerViewBookings.visibility = View.GONE
            binding.textViewNoBookings.visibility = View.VISIBLE
        } else {
            binding.recyclerViewBookings.visibility = View.VISIBLE
            binding.textViewNoBookings.visibility = View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

