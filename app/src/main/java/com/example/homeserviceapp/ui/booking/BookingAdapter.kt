package com.example.homeserviceapp.ui.booking

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupMenu
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.homeserviceapp.R
import com.example.homeserviceapp.data.modal.Booking
import com.example.homeserviceapp.databinding.ItemBookingBinding
import com.example.homeserviceapp.databinding.ItemBookingUserBinding
import java.text.SimpleDateFormat
import java.util.*

class BookingAdapter(
    private val isAdmin: Boolean = false,
    private val onStatusChange: ((Booking, String) -> Unit)? = null,
    private val onReviewClick: ((Booking) -> Unit)? = null
) : ListAdapter<Booking, RecyclerView.ViewHolder>(BookingDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (isAdmin) {
            val binding = ItemBookingBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            AdminBookingViewHolder(binding)
        } else {
            val binding = ItemBookingUserBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            UserBookingViewHolder(binding)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val booking = getItem(position)
        when (holder) {
            is AdminBookingViewHolder -> holder.bind(booking)
            is UserBookingViewHolder -> holder.bind(booking)
        }
    }

    inner class AdminBookingViewHolder(private val binding: ItemBookingBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(booking: Booking) {
            binding.textViewServiceName.text = booking.serviceName
            binding.textViewBookingDate.text = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(booking.date)
            binding.textViewBookingStatus.text = booking.status

            binding.textViewBookingStatus.setOnClickListener { view ->
                showStatusChangePopup(view, booking)
            }
        }

        private fun showStatusChangePopup(view: View, booking: Booking) {
            val popup = PopupMenu(view.context, view)
            popup.menuInflater.inflate(R.menu.booking_status_menu, popup.menu)
            popup.setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    R.id.status_pending -> onStatusChange?.invoke(booking, "Pending")
                    R.id.status_confirmed -> onStatusChange?.invoke(booking, "Confirmed")
                    R.id.status_completed -> onStatusChange?.invoke(booking, "Completed")
                    R.id.status_cancelled -> onStatusChange?.invoke(booking, "Cancelled")
                }
                true
            }
            popup.show()
        }
    }

    inner class UserBookingViewHolder(private val binding: ItemBookingUserBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(booking: Booking) {
            binding.textViewServiceName.text = booking.serviceName
            binding.textViewBookingDate.text = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(booking.date)
            binding.textViewBookingStatus.text = booking.status

            binding.buttonReview.setOnClickListener { onReviewClick?.invoke(booking) }
        }
    }

    class BookingDiffCallback : DiffUtil.ItemCallback<Booking>() {
        override fun areItemsTheSame(oldItem: Booking, newItem: Booking): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Booking, newItem: Booking): Boolean {
            return oldItem == newItem
        }
    }
}

