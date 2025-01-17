package com.example.homeserviceapp.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.homeserviceapp.ui.main.MainActivity
import com.example.homeserviceapp.databinding.ActivityLoginBinding
import com.example.homeserviceapp.ui.admin.AdminActivity

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding
    private lateinit var viewModel: AuthViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this).get(AuthViewModel::class.java)

        binding.buttonLogin.setOnClickListener {
            if (validateFields()) {
                val email = binding.editTextEmail.text.toString()
                val password = binding.editTextPassword.text.toString()
                viewModel.login(email, password)
            }
        }

        binding.textViewSignup.setOnClickListener {
            startActivity(Intent(this, SignupActivity::class.java))
        }

        binding.textViewResetPassword.setOnClickListener {
            startActivity(Intent(this, ResetPasswordActivity::class.java))
        }

        viewModel.authResult.observe(this) { result ->
            when (result) {
                is AuthResult.AdminSuccess -> {
                    Toast.makeText(this, "Admin login successful", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this, AdminActivity::class.java))
                    finish()
                }
                is AuthResult.UserSuccess -> {
                    Toast.makeText(this, "Login successful", Toast.LENGTH_SHORT).show()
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

        binding.editTextEmail.text?.toString()?.let {
            if (it.isBlank()) {
                binding.editTextEmail.error = "Email is required"
                isValid = false
            } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(it).matches()) {
                binding.editTextEmail.error = "Invalid email format"
                isValid = false
            }
        }

        binding.editTextPassword.text?.toString()?.let {
            if (it.isBlank()) {
                binding.editTextPassword.error = "Password is required"
                isValid = false
            }
        }

        return isValid
    }
}

