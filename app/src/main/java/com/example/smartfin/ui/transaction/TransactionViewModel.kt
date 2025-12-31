package com.example.smartfin.ui.transaction

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartfin.SmartFinApplication
import com.example.smartfin.data.entity.Transaction
import com.example.smartfin.data.entity.TransactionType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class TransactionViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = (application as SmartFinApplication).repository

    val allTransactions: Flow<List<Transaction>> = repository.allTransactions

    fun getTransactionsByType(type: TransactionType): Flow<List<Transaction>> {
        return repository.getTransactionsByType(type.name)
    }

    fun getTransactionsByCategory(category: String): Flow<List<Transaction>> {
        return repository.getTransactionsByCategory(category)
    }

    fun getTotalAmountByType(type: TransactionType): Flow<Double?> {
        return repository.getTotalAmountByType(type.name)
    }

    fun addTransaction(transaction: Transaction) {
        viewModelScope.launch {
            repository.insertTransaction(transaction)
        }
    }

    fun updateTransaction(transaction: Transaction) {
        viewModelScope.launch {
            repository.updateTransaction(transaction)
        }
    }

    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch {
            repository.deleteTransaction(transaction)
        }
    }
} 