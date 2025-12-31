package com.example.smartfin.smartffin.ui.transactions

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.smartfin.SmartFinApplication
import com.example.smartfin.data.entity.Transaction
import com.example.smartfin.data.entity.TransactionType
import kotlinx.coroutines.launch
import java.util.Date

class AddTransactionViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = (application as SmartFinApplication).repository
    private val _saveResult = MutableLiveData<SaveResult>()
    val saveResult: LiveData<SaveResult> = _saveResult

    fun addTransaction(title: String, amount: Double, category: String, type: TransactionType) {
        viewModelScope.launch {
            try {
                val transaction = Transaction(
                    title = title,
                    amount = amount,
                    category = category,
                    type = type,
                    date = Date()
                )
                repository.insertTransaction(transaction)
                _saveResult.value = SaveResult.Success
            } catch (e: Exception) {
                _saveResult.value = SaveResult.Error(e.message ?: "Failed to save transaction")
            }
        }
    }

    sealed class SaveResult {
        object Success : SaveResult()
        data class Error(val message: String) : SaveResult()
    }
}

class AddTransactionViewModelFactory(private val application: Application) :
    androidx.lifecycle.ViewModelProvider.Factory {
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AddTransactionViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AddTransactionViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
} 