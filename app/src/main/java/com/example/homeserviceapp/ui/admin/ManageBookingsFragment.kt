package com.example.homeserviceapp.ui.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.homeserviceapp.databinding.FragmentManageBookingsBinding
import com.example.homeserviceapp.ui.booking.BookingAdapter

class ManageBookingsFragment : Fragment() {
    private var _binding: FragmentManageBookingsBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: AdminViewModel
    private lateinit var bookingAdapter: BookingAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentManageBookingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(requireActivity()).get(AdminViewModel::class.java)

        setupRecyclerView()
        observeViewModel()

        viewModel.loadBookings()
    }

    private fun setupRecyclerView() {
        bookingAdapter = BookingAdapter(
            isAdmin = true,
            onStatusChange = { booking, newStatus ->
                viewModel.updateBookingStatus(booking.id, newStatus)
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
            binding.textViewNoBookings.visibility = if (bookings.isEmpty()) View.VISIBLE else View.GONE
            binding.recyclerViewBookings.visibility = if (bookings.isEmpty()) View.GONE else View.VISIBLE
        }

        viewModel.operationStatus.observe(viewLifecycleOwner) { status ->
            Toast.makeText(requireContext(), status.message, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

