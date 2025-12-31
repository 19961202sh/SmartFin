package com.example.smartfin

import android.app.Application
import com.example.smartfin.data.database.AppDatabase
import com.example.smartfin.data.repository.TransactionRepository

class SmartFinApplication : Application() {
    // Using by lazy so the database and repository are only created when they're needed
    private val database by lazy { AppDatabase.getDatabase(this) }
    val repository by lazy { TransactionRepository(database.transactionDao()) }
} 