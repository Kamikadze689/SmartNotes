package com.example.smartnotes.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.smartnotes.R
import com.example.smartnotes.databinding.ActivityRegisterBinding
import com.example.smartnotes.ui.main.MainActivity
import com.example.smartnotes.ui.viewmodels.AuthViewModel
import com.example.smartnotes.util.Validator
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class RegisterActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRegisterBinding
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupClickListeners()
        setupObservers()
    }

    private fun setupClickListeners() {
        binding.apply {
            btnRegister.setOnClickListener {
                validateAndRegister()
            }

            tvLoginLink.setOnClickListener {
                navigateToLogin()
            }
        }
    }

    private fun validateAndRegister() {
        val name = binding.etName.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString()

        when {
            name.isEmpty() -> showFieldError(binding.etName, R.string.error_empty_fields)
            !Validator.isValidEmail(email) -> showFieldError(binding.etEmail, R.string.error_invalid_email)
            password.length < 6 -> showFieldError(binding.etPassword, R.string.error_short_password)
            else -> viewModel.register(name, email, password)
        }
    }

    private fun showFieldError(view: View, errorResId: Int) {
        when (view) {
            is com.google.android.material.textfield.TextInputEditText -> {
                view.error = getString(errorResId)
            }
        }
    }

    private fun navigateToLogin() {
        startActivity(Intent(this, LoginActivity::class.java))
    }

    private fun setupObservers() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.registerState.collect { state ->
                    binding.progressBar.visibility = if (state.isLoading) View.VISIBLE else View.GONE

                    when {
                        state.isSuccess -> navigateToMain()
                        state.isError -> state.errorMessage?.let { showError(it) }
                    }
                }
            }
        }
    }

    private fun navigateToMain() {
        Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            startActivity(this)
        }
        finish()
    }

    private fun showError(errorMessage: String?) {
        errorMessage?.let {
            Snackbar.make(binding.root, it, Snackbar.LENGTH_LONG).show()
        }
    }
}