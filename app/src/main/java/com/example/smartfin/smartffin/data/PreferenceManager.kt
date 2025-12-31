package com.example.smartfin.smartffin.data

import android.content.Context
import android.content.SharedPreferences
import com.example.smartfin.R
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File
import java.io.FileWriter
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PreferenceManager(context: Context) {
    private val sharedPreferences: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val gson = Gson()
    private val context: Context = context

    companion object {
        private const val PREFS_NAME = "SmartFinPrefs"
        private const val KEY_TRANSACTIONS = "transactions"
        private const val KEY_MONTHLY_BUDGET = "monthly_budget"
        private const val KEY_SELECTED_CURRENCY = "selected_currency"
        private const val DEFAULT_CURRENCY = "USD"
        private const val KEY_LOGGED_IN = "is_logged_in"
        private const val KEY_USER_EMAIL = "user_email"
        private const val KEY_USER_PASSWORD = "user_password"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_PROFILE_IMAGE = "profile_image"
        private const val KEY_CURRENCY = "currency"
        private const val KEY_BUDGET_WARNING_THRESHOLD = "budget_warning_threshold"
        private const val KEY_BACKUP_DATA = "backup_data"
    }

    fun saveMonthlyBudget(budget: Double) {
        try {
            sharedPreferences.edit().putFloat(KEY_MONTHLY_BUDGET, budget.toFloat()).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getMonthlyBudget(): Double {
        return try {
            sharedPreferences.getFloat(KEY_MONTHLY_BUDGET, 0f).toDouble()
        } catch (e: Exception) {
            e.printStackTrace()
            0.0
        }
    }

    fun getMonthlyExpenses(): Double {
        return try {
            val currentMonth = java.util.Calendar.getInstance().get(java.util.Calendar.MONTH)
            val currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)
            
            getTransactions()
                .filter { 
                    val transactionDate = java.util.Calendar.getInstance().apply { 
                        timeInMillis = it.date 
                    }
                    transactionDate.get(java.util.Calendar.MONTH) == currentMonth &&
                    transactionDate.get(java.util.Calendar.YEAR) == currentYear &&
                    it.type == Transaction.Type.EXPENSE
                }
                .sumOf { it.amount }
        } catch (e: Exception) {
            e.printStackTrace()
            0.0
        }
    }

    fun saveTransactions(transactions: List<Transaction>) {
        try {
            val json = gson.toJson(transactions)
            sharedPreferences.edit().putString(KEY_TRANSACTIONS, json).apply()
        } catch (e: Exception) {
            e.printStackTrace()
            // If saving fails, try to save an empty list as fallback
            try {
                sharedPreferences.edit().putString(KEY_TRANSACTIONS, "[]").apply()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun getTransactions(): List<Transaction> {
        return try {
            val json = sharedPreferences.getString(KEY_TRANSACTIONS, "[]")
            val type = object : TypeToken<List<Transaction>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    fun addTransaction(transaction: Transaction) {
        try {
            val transactions = getTransactions().toMutableList()
            transactions.add(transaction)
            saveTransactions(transactions)
        } catch (e: Exception) {
            e.printStackTrace()
            // If adding fails, try to initialize with just this transaction
            try {
                saveTransactions(listOf(transaction))
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun updateTransaction(transaction: Transaction) {
        try {
            val transactions = getTransactions().toMutableList()
            val index = transactions.indexOfFirst { it.id == transaction.id }
            if (index != -1) {
                transactions[index] = transaction
                saveTransactions(transactions)
            } else {
                throw Exception("Transaction not found")
            }
        } catch (e: Exception) {
            e.printStackTrace()
            // If update fails, try to preserve existing data
            try {
                val currentTransactions = getTransactions()
                saveTransactions(currentTransactions)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun deleteTransaction(transaction: Transaction) {
        val transactions = getTransactions().toMutableList()
        transactions.removeIf { it.id == transaction.id }
        saveTransactions(transactions)
    }

    fun getSelectedCurrency(): String {
        return try {
            sharedPreferences.getString(KEY_SELECTED_CURRENCY, DEFAULT_CURRENCY) ?: DEFAULT_CURRENCY
        } catch (e: Exception) {
            e.printStackTrace()
            DEFAULT_CURRENCY
        }
    }

    fun setSelectedCurrency(currency: String) {
        try {
            sharedPreferences.edit().putString(KEY_SELECTED_CURRENCY, currency).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getCategories(): List<String> {
        return try {
            context.resources.getStringArray(R.array.transaction_categories).toList()
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    fun setLoggedIn(isLoggedIn: Boolean) {
        sharedPreferences.edit().putBoolean(KEY_LOGGED_IN, isLoggedIn).apply()
    }

    fun isLoggedIn(): Boolean {
        return sharedPreferences.getBoolean(KEY_LOGGED_IN, false)
    }

    fun saveUserCredentials(email: String, password: String) {
        sharedPreferences.edit()
            .putString(KEY_USER_EMAIL, email)
            .putString(KEY_USER_PASSWORD, password)
            .apply()
    }

    fun saveUserName(name: String) {
        sharedPreferences.edit().putString(KEY_USER_NAME, name).apply()
    }

    fun saveUserEmail(email: String) {
        sharedPreferences.edit().putString(KEY_USER_EMAIL, email).apply()
    }

    fun getUserName(): String? {
        return sharedPreferences.getString(KEY_USER_NAME, null)
    }

    fun getUserEmail(): String? {
        return sharedPreferences.getString(KEY_USER_EMAIL, null)
    }

    fun getUserPassword(): String? {
        return sharedPreferences.getString(KEY_USER_PASSWORD, null)
    }

    fun clearUserData() {
        sharedPreferences.edit()
            .remove(KEY_LOGGED_IN)
            .apply()
    }

    fun setMonthlyBudget(budget: Double) {
        sharedPreferences.edit().putFloat(KEY_MONTHLY_BUDGET, budget.toFloat()).apply()
    }

    fun getBudgetRemaining(): Double {
        val budget = getMonthlyBudget()
        val expenses = getMonthlyExpenses()
        return budget - expenses
    }

    fun isBudgetExceeded(): Boolean {
        return getMonthlyExpenses() > getMonthlyBudget()
    }

    fun isBudgetNearLimit(): Boolean {
        val budget = getMonthlyBudget()
        val expenses = getMonthlyExpenses()
        val threshold = getBudgetWarningThreshold()
        return expenses > (budget * (100 - threshold) / 100)
    }

    fun setBudgetWarningThreshold(threshold: Int) {
        sharedPreferences.edit().putInt(KEY_BUDGET_WARNING_THRESHOLD, threshold).apply()
    }

    fun getBudgetWarningThreshold(): Int {
        return sharedPreferences.getInt(KEY_BUDGET_WARNING_THRESHOLD, 20) // Default 20%
    }

    fun backupData(): String? {
        return try {
            val backupMap = mapOf(
                KEY_TRANSACTIONS to sharedPreferences.getString(KEY_TRANSACTIONS, "[]"),
                KEY_MONTHLY_BUDGET to sharedPreferences.getFloat(KEY_MONTHLY_BUDGET, 0f),
                KEY_SELECTED_CURRENCY to sharedPreferences.getString(KEY_SELECTED_CURRENCY, DEFAULT_CURRENCY),
                KEY_USER_NAME to sharedPreferences.getString(KEY_USER_NAME, null),
                KEY_USER_EMAIL to sharedPreferences.getString(KEY_USER_EMAIL, null),
                KEY_BUDGET_WARNING_THRESHOLD to sharedPreferences.getInt(KEY_BUDGET_WARNING_THRESHOLD, 20)
            )
            val backupJson = gson.toJson(backupMap)
            sharedPreferences.edit().putString(KEY_BACKUP_DATA, backupJson).apply()
            backupJson
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun restoreData(): Boolean {
        return try {
            val backupJson = sharedPreferences.getString(KEY_BACKUP_DATA, null)
            if (backupJson != null) {
                val type = object : TypeToken<Map<String, Any>>() {}.type
                val backupMap = gson.fromJson<Map<String, Any>>(backupJson, type)
                
                val editor = sharedPreferences.edit()
                backupMap.forEach { (key, value) ->
                    when (value) {
                        is String -> editor.putString(key, value)
                        is Float -> editor.putFloat(key, value)
                        is Int -> editor.putInt(key, value)
                    }
                }
                editor.apply()
                true
            } else {
                false
            }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun clearAllData() {
        sharedPreferences.edit()
            .remove(KEY_TRANSACTIONS)
            .remove(KEY_MONTHLY_BUDGET)
            .remove(KEY_SELECTED_CURRENCY)
            .remove(KEY_LOGGED_IN)
            .remove(KEY_USER_EMAIL)
            .remove(KEY_USER_PASSWORD)
            .remove(KEY_USER_NAME)
            .remove(KEY_PROFILE_IMAGE)
            .remove(KEY_CURRENCY)
            .remove(KEY_BUDGET_WARNING_THRESHOLD)
            .remove(KEY_BACKUP_DATA)
            .apply()
    }

    // File-based backup methods
    fun getBackupFiles(): List<File> {
        val backupDir = File(context.filesDir, "backups")
        if (!backupDir.exists()) {
            backupDir.mkdirs()
        }
        return backupDir.listFiles { file -> 
            file.name.startsWith("SmartFin_Backup_") && file.name.endsWith(".json")
        }?.sortedByDescending { it.lastModified() } ?: emptyList()
    }

    fun createBackupFile(): Boolean {
        try {
            val backupData = backupData() ?: return false
            val dateFormat = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
            val fileName = "SmartFin_Backup_${dateFormat.format(Date())}.json"
            val backupDir = File(context.filesDir, "backups")
            if (!backupDir.exists()) {
                backupDir.mkdirs()
            }
            val backupFile = File(backupDir, fileName)
            FileWriter(backupFile).use { writer ->
                writer.write(backupData)
            }
            return true
        } catch (e: IOException) {
            e.printStackTrace()
            return false
        }
    }

    fun restoreFromBackupFile(backupFile: File): Boolean {
        try {
            val backupData = backupFile.readText()
            val type = object : TypeToken<Map<String, Any>>() {}.type
            val data = gson.fromJson<Map<String, Any>>(backupData, type)
            
            val editor = sharedPreferences.edit()
            data.forEach { (key, value) ->
                when (value) {
                    is String -> editor.putString(key, value)
                    is Float -> editor.putFloat(key, value)
                    is Int -> editor.putInt(key, value)
                }
            }
            editor.apply()
            return true
        } catch (e: Exception) {
            e.printStackTrace()
            return false
        }
    }
}
