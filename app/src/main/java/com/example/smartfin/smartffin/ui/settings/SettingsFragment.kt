package com.example.smartfin.smartffin.ui.settings

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.smartfin.R
import com.example.smartfin.databinding.FragmentSettingsBinding
import com.example.smartfin.smartffin.data.PreferenceManager
import com.google.android.material.button.MaterialButton
import com.google.android.material.switchmaterial.SwitchMaterial
import com.google.android.material.textfield.TextInputLayout
import de.hdodenhof.circleimageview.CircleImageView
import com.example.smartfin.smartffin.ui.editprofile.EditProfileActivity
import com.google.android.material.snackbar.Snackbar

class SettingsFragment : Fragment() {
    private lateinit var binding: FragmentSettingsBinding
    private lateinit var preferenceManager: PreferenceManager
    private lateinit var viewModel: SettingsViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        preferenceManager = PreferenceManager(requireContext())
        viewModel = ViewModelProvider(this, SettingsViewModelFactory(preferenceManager))
            .get(SettingsViewModel::class.java)
        
        setupUI()
        setupClickListeners()
    }

    private fun setupUI() {
        // Set current profile info
        binding.textName.text = preferenceManager.getUserName()
        binding.textEmail.text = preferenceManager.getUserEmail()

        // Setup currency spinner
        val currencies = listOf(
            getString(R.string.currency_usd),
            getString(R.string.currency_eur),
            getString(R.string.currency_gbp),
            getString(R.string.currency_jpy),
            getString(R.string.currency_inr),
            getString(R.string.currency_aud),
            getString(R.string.currency_cad),
            getString(R.string.currency_lkr),
            getString(R.string.currency_cny),
            getString(R.string.currency_sgd),
            getString(R.string.currency_myr),
            getString(R.string.currency_thb),
            getString(R.string.currency_idr),
            getString(R.string.currency_php),
            getString(R.string.currency_vnd),
            getString(R.string.currency_krw),
            getString(R.string.currency_aed),
            getString(R.string.currency_sar),
            getString(R.string.currency_qar)
        )
        
        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_dropdown_item_1line,
            currencies
        )
        
        binding.spinnerCurrency.apply {
            setAdapter(adapter)
            threshold = 1
            
            // Set current currency
            val currentCurrency = preferenceManager.getSelectedCurrency()
            val currencyIndex = currencies.indexOfFirst { it.startsWith(currentCurrency) }
            if (currencyIndex != -1) {
                setText(currencies[currencyIndex], false)
            }
            
            setOnItemClickListener { _, _, position, _ ->
                val selectedCurrency = adapter.getItem(position).toString()
                val currencyCode = selectedCurrency.substring(0, 3)
                preferenceManager.setSelectedCurrency(currencyCode)
                Toast.makeText(requireContext(), "Currency updated to $selectedCurrency", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupClickListeners() {
        // Edit Profile Button
        binding.btnEditProfile.setOnClickListener {
            val intent = Intent(requireContext(), EditProfileActivity::class.java)
            startActivity(intent)
        }

        // Logout Button
        binding.btnLogout.setOnClickListener {
            preferenceManager.clearUserData()
            requireActivity().finish()
        }

        // Notifications Switch
        binding.switchNotifications.setOnCheckedChangeListener { _, isChecked ->
            // TODO: Handle notification settings
        }

        // Dark Mode Switch
        binding.switchDarkMode.setOnCheckedChangeListener { _, isChecked ->
            val mode = if (isChecked) {
                AppCompatDelegate.MODE_NIGHT_YES
            } else {
                AppCompatDelegate.MODE_NIGHT_NO
            }
            AppCompatDelegate.setDefaultNightMode(mode)
        }

        // Backup Button
        binding.btnBackup.setOnClickListener {
            try {
                val success = preferenceManager.createBackupFile()
                if (success) {
                    Snackbar.make(binding.root, "Backup file created successfully", Snackbar.LENGTH_SHORT).show()
                } else {
                    Snackbar.make(binding.root, "Failed to create backup file", Snackbar.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Snackbar.make(binding.root, "Error creating backup: ${e.message}", Snackbar.LENGTH_SHORT).show()
            }
        }

        // Restore Button
        binding.btnRestore.setOnClickListener {
            try {
                val backupFiles = preferenceManager.getBackupFiles()
                if (backupFiles.isNotEmpty()) {
                    val latestBackup = backupFiles.first()
                    val restored = preferenceManager.restoreFromBackupFile(latestBackup)
                    if (restored) {
                        Snackbar.make(binding.root, "Data restored successfully from backup file", Snackbar.LENGTH_SHORT).show()
                        // Refresh UI after restore
                        setupUI()
                    } else {
                        Snackbar.make(binding.root, "Failed to restore from backup file", Snackbar.LENGTH_SHORT).show()
                    }
                } else {
                    Snackbar.make(binding.root, "No backup files found", Snackbar.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Snackbar.make(binding.root, "Error restoring data: ${e.message}", Snackbar.LENGTH_SHORT).show()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Refresh profile info when returning from edit screen
        setupUI()
    }
} 