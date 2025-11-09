package com.example.appfined

import android.app.Application
import com.example.appfined.data.database.FinedDatabase
import com.example.appfined.data.repository.FinedRepository

class FinedApplication : Application() {
    val database by lazy { FinedDatabase.getDatabase(this) }
    val repository by lazy {
        FinedRepository(
            database.expenseDao(),
            database.goalDao(),
            database.rewardDao(),
            database.userProgressDao()
        )
    }
}

