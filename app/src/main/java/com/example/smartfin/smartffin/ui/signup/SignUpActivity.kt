package com.example.smartfin.smartffin.ui.signup

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.smartfin.databinding.ActivitySignUpBinding
import com.example.smartfin.smartffin.data.PreferenceManager
import com.example.smartfin.smartffin.ui.dashboard.DashboardActivity

class SignUpActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySignUpBinding
    private lateinit var preferenceManager: PreferenceManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySignUpBinding.inflate(layoutInflater)
        setContentView(binding.root)

        preferenceManager = PreferenceManager(this)
        setupClickListeners()
    }

    private fun setupClickListeners() {
        binding.btnSignUp.setOnClickListener {
            validateAndSignUp()
        }

        binding.textLogin.setOnClickListener {
            finish()
        }
    }

    private fun validateAndSignUp() {
        val name = binding.editName.text.toString().trim()
        val email = binding.editEmail.text.toString().trim()
        val password = binding.editPassword.text.toString().trim()
        val confirmPassword = binding.editConfirmPassword.text.toString().trim()

        if (name.isEmpty()) {
            showError("Please enter your name")
            return
        }

        if (email.isEmpty()) {
            showError("Please enter your email")
            return
        }

        if (password.isEmpty()) {
            showError("Please enter your password")
            return
        }

        if (confirmPassword.isEmpty()) {
            showError("Please confirm your password")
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

        if (password != confirmPassword) {
            showError("Passwords do not match")
            return
        }

        // Clear all existing data before creating new account
        preferenceManager.clearAllData()
        
        // Save new user credentials
        preferenceManager.saveUserName(name)
        preferenceManager.saveUserCredentials(email, password)
        preferenceManager.setLoggedIn(true)
        
        Toast.makeText(this, "Account created successfully!", Toast.LENGTH_SHORT).show()
        startActivity(Intent(this, DashboardActivity::class.java))
        finish()
    }

    private fun showError(message: String) {
        binding.textError.text = message
        binding.textError.visibility = android.view.View.VISIBLE
    }

    private fun isValidEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }
} 