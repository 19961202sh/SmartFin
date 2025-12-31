package com.example.smartfin.smartffin.ui.budget

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.smartfin.SmartFinApplication
import com.example.smartfin.data.entity.TransactionType
import com.example.smartfin.smartffin.data.PreferenceManager
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.util.Calendar

class BudgetViewModel(
    application: Application,
    private val preferenceManager: PreferenceManager
) : AndroidViewModel(application) {
    private val repository = (application as SmartFinApplication).repository

    private val _budget = MutableLiveData<Double>(0.0)
    val budget: LiveData<Double> = _budget

    val monthlyExpenses = MutableLiveData<Double>(0.0)

    init {
        loadBudget()
        observeMonthlyExpenses()
    }

    private fun loadBudget() {
        try {
            _budget.value = preferenceManager.getMonthlyBudget()
        } catch (e: Exception) {
            e.printStackTrace()
            _budget.value = 0.0
        }
    }

    fun updateBudget(newBudget: Double) {
        try {
            preferenceManager.saveMonthlyBudget(newBudget)
            _budget.value = newBudget
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun observeMonthlyExpenses() {
        viewModelScope.launch {
            repository.allTransactions.collect { transactions ->
                val now = Calendar.getInstance()
                val currentMonth = now.get(Calendar.MONTH)
                val currentYear = now.get(Calendar.YEAR)
                val expenses = transactions.filter {
                    it.type == TransactionType.EXPENSE &&
                    it.date.month == currentMonth &&
                    it.date.year + 1900 == currentYear
                }.sumOf { it.amount }
                monthlyExpenses.postValue(expenses)
            }
        }
    }
} 