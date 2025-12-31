package com.example.smartfin.smartffin.ui.transaction

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.example.smartfin.R
import com.example.smartfin.data.entity.Transaction
import com.example.smartfin.data.entity.TransactionType
import com.example.smartfin.databinding.FragmentEditTransactionBinding
import com.google.android.material.snackbar.Snackbar
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first

class EditTransactionFragment : Fragment() {
    private var _binding: FragmentEditTransactionBinding? = null
    private val binding get() = _binding!!
    private val viewModel: EditTransactionViewModel by viewModels {
        EditTransactionViewModelFactory(requireActivity().application)
    }
    private val args: EditTransactionFragmentArgs by navArgs()
    private var transaction: Transaction? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEditTransactionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val transactionId = args.transactionId
        lifecycleScope.launch {
            val db = com.example.smartfin.data.database.AppDatabase.getDatabase(requireContext())
            val transactionList = db.transactionDao().getAllTransactions().first()
            transaction = transactionList.find { it.id == transactionId }
            transaction?.let { setupUI(it) }
        }
        observeViewModel()
    }

    private fun setupUI(transaction: Transaction) {
        binding.apply {
            // Set up category spinner
            val categories = viewModel.getCategories()
            val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, categories)
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spinnerCategory.adapter = adapter
            
            // Set initial values
            editTextTitle.setText(transaction.title)
            editTextAmount.setText(transaction.amount.toString())
            
            // Set category selection
            val categoryPosition = categories.indexOf(transaction.category)
            if (categoryPosition != -1) {
                spinnerCategory.setSelection(categoryPosition)
            }
            
            // Set transaction type
            if (transaction.type == TransactionType.INCOME) {
                radioIncome.isChecked = true
            } else {
                radioExpense.isChecked = true
            }

            // Set up click listeners
            buttonSave.setOnClickListener {
                updateTransaction()
            }

            buttonCancel.setOnClickListener {
                findNavController().navigateUp()
            }
        }
    }

    private fun observeViewModel() {
        viewModel.updateResult.observe(viewLifecycleOwner) { result ->
            when (result) {
                is EditTransactionViewModel.UpdateResult.Success -> {
                    Toast.makeText(requireContext(), "Transaction updated successfully", Toast.LENGTH_SHORT).show()
                    findNavController().navigateUp()
                }
                is EditTransactionViewModel.UpdateResult.Error -> {
                    Snackbar.make(binding.root, result.message, Snackbar.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun updateTransaction() {
        val transaction = transaction ?: return
        binding.apply {
            val title = editTextTitle.text.toString()
            val amountText = editTextAmount.text.toString()
            val category = spinnerCategory.selectedItem.toString()
            val type = when (radioGroupType.checkedRadioButtonId) {
                R.id.radioIncome -> TransactionType.INCOME
                R.id.radioExpense -> TransactionType.EXPENSE
                else -> {
                    Snackbar.make(root, "Please select transaction type", Snackbar.LENGTH_LONG).show()
                    return
                }
            }

            if (title.isBlank()) {
                editTextTitle.error = "Title is required"
                return
            }

            if (amountText.isBlank()) {
                editTextAmount.error = "Amount is required"
                return
            }

            try {
                val amount = amountText.toDouble()
                if (amount <= 0) {
                    editTextAmount.error = "Amount must be greater than 0"
                    return
                }

                val updatedTransaction = transaction.copy(
                    title = title,
                    amount = amount,
                    category = category,
                    type = type
                )
                viewModel.updateTransaction(updatedTransaction)
            } catch (e: NumberFormatException) {
                editTextAmount.error = "Invalid amount"
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
} 