package com.example.smartfin.smartffin.ui.login

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.smartfin.databinding.ActivityLoginBinding
import com.example.smartfin.smartffin.data.PreferenceManager
import com.example.smartfin.smartffin.ui.dashboard.DashboardActivity
import com.example.smartfin.smartffin.ui.signup.SignUpActivity

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding
    private lateinit var preferenceManager: PreferenceManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        preferenceManager = PreferenceManager(this)

        // Check if user is already logged in
        if (preferenceManager.isLoggedIn()) {
            startActivity(Intent(this, DashboardActivity::class.java))
            finish()
            return
        }

        setupClickListeners()
    }

    private fun setupClickListeners() {
        binding.btnLogin.setOnClickListener {
            validateAndLogin()
        }

        binding.textSignUp.setOnClickListener {
            startActivity(Intent(this, SignUpActivity::class.java))
        }
    }

    private fun validateAndLogin() {
        val email = binding.editEmail.text.toString().trim()
        val password = binding.editPassword.text.toString().trim()

        if (email.isEmpty()) {
            showError("Please enter your email")
            return
        }

        if (password.isEmpty()) {
            showError("Please enter your password")
            return
        }

        if (!isValidEmail(email)) {
            showError("Please enter a valid email")
            return
        }

        if (password.length < 6) {
            showError("Password must be at least 6 characters")
            return
        }

        // Check if user exists
        val savedEmail = preferenceManager.getUserEmail()
        val savedPassword = preferenceManager.getUserPassword()

        if (savedEmail == null || savedPassword == null) {
            showError("No account found. Please sign up first.")
            return
        }

        if (email == savedEmail && password == savedPassword) {
            preferenceManager.setLoggedIn(true)
            startActivity(Intent(this, DashboardActivity::class.java))
            finish()
        } else {
            showError("Invalid email or password")
        }
    }

    private fun showError(message: String) {
        binding.textError.text = message
        binding.textError.visibility = android.view.View.VISIBLE
    }

    private fun isValidEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }
} 