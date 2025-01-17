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
import android.widget.EditText
import com.example.homeserviceapp.R
import com.example.homeserviceapp.data.modal.Service
import com.example.homeserviceapp.databinding.FragmentManageServicesBinding

class ManageServicesFragment : Fragment() {
    private var _binding: FragmentManageServicesBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: AdminViewModel
    private lateinit var serviceAdapter: ServiceAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentManageServicesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(requireActivity()).get(AdminViewModel::class.java)

        setupRecyclerView()
        setupListeners()
        observeViewModel()

        viewModel.loadServices()
    }

    private fun setupRecyclerView() {
        serviceAdapter = ServiceAdapter(
            onEditClick = { service -> showEditServiceDialog(service) },
            onDeleteClick = { service -> showDeleteServiceDialog(service) }
        )
        binding.recyclerViewServices.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = serviceAdapter
        }
    }

    private fun setupListeners() {
        binding.buttonAddService.setOnClickListener {
            val name = binding.editTextServiceName.text.toString()
            val description = binding.editTextServiceDescription.text.toString()
            val price = binding.editTextServicePrice.text.toString().toDoubleOrNull() ?: 0.0

            if (name.isNotBlank() && description.isNotBlank()) {
                val newService = Service("", name, description, price)
                viewModel.addService(newService)
                clearServiceInputFields()
            } else {
                Toast.makeText(requireContext(), "Please fill all service fields", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun observeViewModel() {
        viewModel.services.observe(viewLifecycleOwner) { services ->
            serviceAdapter.submitList(services)
        }

        viewModel.operationStatus.observe(viewLifecycleOwner) { status ->
            Toast.makeText(requireContext(), status.message, Toast.LENGTH_SHORT).show()
        }
    }

    private fun showEditServiceDialog(service: Service) {
        val builder = AlertDialog.Builder(requireContext())
        val inflater = layoutInflater
        val dialogView = inflater.inflate(R.layout.dialog_edit_service, null)
        builder.setView(dialogView)

        val editTextName = dialogView.findViewById<EditText>(R.id.editTextServiceName)
        val editTextDescription = dialogView.findViewById<EditText>(R.id.editTextServiceDescription)
        val editTextPrice = dialogView.findViewById<EditText>(R.id.editTextServicePrice)

        editTextName.setText(service.name)
        editTextDescription.setText(service.description)
        editTextPrice.setText(service.price.toString())

        builder.setPositiveButton("Update") { _, _ ->
            val updatedName = editTextName.text.toString()
            val updatedDescription = editTextDescription.text.toString()
            val updatedPrice = editTextPrice.text.toString().toDoubleOrNull() ?: 0.0
            val updatedService = service.copy(name = updatedName, description = updatedDescription, price = updatedPrice)
            viewModel.updateService(updatedService)
        }
        builder.setNegativeButton("Cancel", null)
        builder.show()
    }

    private fun showDeleteServiceDialog(service: Service) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Service")
            .setMessage("Are you sure you want to delete this service?")
            .setPositiveButton("Delete") { _, _ ->
                viewModel.deleteService(service.id)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun clearServiceInputFields() {
        binding.editTextServiceName.text.clear()
        binding.editTextServiceDescription.text.clear()
        binding.editTextServicePrice.text.clear()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

