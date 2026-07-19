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
import com.example.smartnotes.databinding.ActivityLoginBinding
import com.example.smartnotes.ui.main.MainActivity
import com.example.smartnotes.ui.viewmodels.AuthViewModel
import com.example.smartnotes.util.Validator
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupClickListeners()
        setupObservers()
    }

    private fun setupClickListeners() {
        binding.apply {
            btnLogin.setOnClickListener {
                validateAndLogin()
            }

            tvRegisterLink.setOnClickListener {
                navigateToRegister()
            }
        }
    }

    private fun validateAndLogin() {
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString()

        when {
            !Validator.isValidEmail(email) ->
                showFieldError(binding.etEmail, R.string.error_invalid_email)
            password.length < 6 ->
                showFieldError(binding.etPassword, R.string.error_short_password)
            else -> viewModel.login(email, password)
        }
    }

    private fun showFieldError(view: View, errorResId: Int) {
        if (view is com.google.android.material.textfield.TextInputEditText) {
            view.error = getString(errorResId)
        }
    }

    private fun navigateToRegister() {
        startActivity(Intent(this, RegisterActivity::class.java))
    }

    private fun setupObservers() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.loginState.collect { state ->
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