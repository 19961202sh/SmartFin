package com.example.smartfin.smartffin.ui.settings

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.smartfin.databinding.ActivityEditProfileBinding
import com.example.smartfin.smartffin.data.PreferenceManager

class EditProfileActivity : AppCompatActivity() {
    private lateinit var binding: ActivityEditProfileBinding
    private lateinit var preferenceManager: PreferenceManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        preferenceManager = PreferenceManager(this)
        loadUserData()
        setupClickListeners()
    }

    private fun loadUserData() {
        binding.editName.setText(preferenceManager.getUserName())
        binding.editEmail.setText(preferenceManager.getUserEmail())
    }

    private fun setupClickListeners() {
        binding.btnSave.setOnClickListener {
            validateAndSave()
        }
    }

    private fun validateAndSave() {
        val name = binding.editName.text.toString().trim()
        val email = binding.editEmail.text.toString().trim()

        if (name.isEmpty()) {
            showError("Please enter your name")
            return
        }

        if (email.isEmpty()) {
            showError("Please enter your email")
            return
        }

        if (!isValidEmail(email)) {
            showError("Please enter a valid email")
            return
        }

        // Update profile information
        preferenceManager.saveUserName(name)
        preferenceManager.saveUserEmail(email)

        Toast.makeText(this, "Profile updated successfully!", Toast.LENGTH_SHORT).show()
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