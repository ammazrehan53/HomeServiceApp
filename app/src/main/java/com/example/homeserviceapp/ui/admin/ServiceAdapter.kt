package com.example.homeserviceapp.ui.admin

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.homeserviceapp.data.modal.Service
import com.example.homeserviceapp.databinding.ItemServiceAdminBinding


class ServiceAdapter(
    private val onEditClick: (Service) -> Unit,
    private val onDeleteClick: (Service) -> Unit
) : ListAdapter<Service, ServiceAdapter.ServiceViewHolder>(ServiceDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ServiceViewHolder {
        val binding = ItemServiceAdminBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ServiceViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ServiceViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ServiceViewHolder(private val binding: ItemServiceAdminBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(service: Service) {
            binding.textViewServiceName.text = service.name
            binding.textViewServiceDescription.text = service.description
            binding.textViewServicePrice.text = "Price: $${service.price}"
            binding.buttonEdit.setOnClickListener { onEditClick(service) }
            binding.buttonDelete.setOnClickListener { onDeleteClick(service) }
        }
    }

    class ServiceDiffCallback : DiffUtil.ItemCallback<Service>() {
        override fun areItemsTheSame(oldItem: Service, newItem: Service): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Service, newItem: Service): Boolean {
            return oldItem == newItem
        }
    }
}

