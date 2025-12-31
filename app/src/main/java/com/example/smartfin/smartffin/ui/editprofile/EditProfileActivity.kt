package com.example.smartfin.smartffin.ui.editprofile

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.MenuItem
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.smartfin.R
import com.example.smartfin.databinding.ActivityEditProfileBinding
import com.example.smartfin.smartffin.utils.PreferenceManager
import com.google.android.material.button.MaterialButton
import com.google.android.material.imageview.ShapeableImageView
import com.google.android.material.textfield.TextInputLayout
import de.hdodenhof.circleimageview.CircleImageView

class EditProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditProfileBinding
    private lateinit var preferenceManager: PreferenceManager
    private lateinit var imageProfile: CircleImageView
    private lateinit var layoutName: TextInputLayout
    private lateinit var layoutEmail: TextInputLayout
    private lateinit var textError: TextView
    private lateinit var btnSave: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            title = getString(R.string.edit_profile)
        }

        preferenceManager = PreferenceManager(this)
        setupViews()
        setupUI()
        setupClickListeners()
    }

    private fun setupViews() {
        imageProfile = binding.imageProfile
        layoutName = binding.layoutName
        layoutEmail = binding.layoutEmail
        textError = binding.textError
        btnSave = binding.btnSave
    }

    private fun setupUI() {
        // Set current values
        layoutName.editText?.setText(preferenceManager.getUserName() ?: "")
        layoutEmail.editText?.setText(preferenceManager.getUserEmail() ?: "")

        // Set profile image if exists
        val profileImageUri = preferenceManager.getProfileImageUri()
        if (profileImageUri != null) {
            imageProfile.setImageURI(Uri.parse(profileImageUri))
        }
    }

    private fun setupClickListeners() {
        imageProfile.setOnClickListener {
            // TODO: Implement image picker
            Toast.makeText(this, "Profile image picker will be implemented", Toast.LENGTH_SHORT).show()
        }

        btnSave.setOnClickListener {
            val name = layoutName.editText?.text?.toString()?.trim() ?: ""
            val email = layoutEmail.editText?.text?.toString()?.trim() ?: ""

            if (name.isEmpty()) {
                layoutName.error = getString(R.string.error_name_required)
                return@setOnClickListener
            }

            if (email.isEmpty()) {
                layoutEmail.error = getString(R.string.error_email_required)
                return@setOnClickListener
            }

            // Save changes
            preferenceManager.setUserName(name)
            preferenceManager.setUserEmail(email)

            Toast.makeText(this, getString(R.string.profile_updated), Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            onBackPressed()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
} 