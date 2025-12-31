package com.example.smartfin.smartffin.ui.transactions

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartfin.SmartFinApplication
import com.example.smartfin.data.entity.Transaction
import com.example.smartfin.data.entity.TransactionType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class TransactionsViewModel(application: Application) : AndroidViewModel(application) {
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

    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch {
            repository.deleteTransaction(transaction)
        }
    }
}

class TransactionsViewModelFactory(private val application: Application) :
    androidx.lifecycle.ViewModelProvider.Factory {
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TransactionsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TransactionsViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
} 