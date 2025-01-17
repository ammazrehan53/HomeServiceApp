package com.example.homeserviceapp.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.homeserviceapp.ui.main.MainActivity
import com.example.homeserviceapp.databinding.ActivitySignupBinding

class SignupActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySignupBinding
    private lateinit var viewModel: AuthViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySignupBinding.inflate(layoutInflater)
        setContentView(binding.root)



        viewModel = ViewModelProvider(this).get(AuthViewModel::class.java)


        binding.buttonSignup.setOnClickListener {
            if (validateFields()) {
                val name = binding.editTextName.text.toString()
                val email = binding.editTextEmail.text.toString()
                val password = binding.editTextPassword.text.toString()

                viewModel.signup(name, email, password)
            }
        }

        binding.textViewLogin.setOnClickListener {
            finish()
        }

        viewModel.authResult.observe(this) { result ->
            when (result) {

                is AuthResult.UserSuccess -> {
                    Toast.makeText(this, "User account created successfully", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                }
                is AuthResult.Error -> {
                    Toast.makeText(this, result.message, Toast.LENGTH_SHORT).show()
                }
                else -> {}
            }
        }
    }

    private fun validateFields(): Boolean {
        var isValid = true
        if (binding.editTextName.text.isNullOrBlank()) {
            binding.editTextName.error = "Name is required"
            isValid = false
        }
        if (binding.editTextEmail.text.isNullOrBlank()) {
            binding.editTextEmail.error = "Email is required"
            isValid = false
        }
        if (binding.editTextPassword.text.isNullOrBlank()) {
            binding.editTextPassword.error = "Password is required"
            isValid = false
        }
        return isValid
    }
}

