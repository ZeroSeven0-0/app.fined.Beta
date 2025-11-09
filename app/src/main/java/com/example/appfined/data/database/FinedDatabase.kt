package com.example.appfined.data.database

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import android.content.Context
import com.example.appfined.data.dao.ExpenseDao
import com.example.appfined.data.dao.GoalDao
import com.example.appfined.data.dao.RewardDao
import com.example.appfined.data.dao.UserProgressDao
import com.example.appfined.data.model.Expense
import com.example.appfined.data.model.Goal
import com.example.appfined.data.model.Reward
import com.example.appfined.data.model.UserProgress

@Database(
    entities = [Expense::class, Goal::class, Reward::class, UserProgress::class],
    version = 1,
    exportSchema = false
)
abstract class FinedDatabase : RoomDatabase() {
    abstract fun expenseDao(): ExpenseDao
    abstract fun goalDao(): GoalDao
    abstract fun rewardDao(): RewardDao
    abstract fun userProgressDao(): UserProgressDao
    
    companion object {
        @Volatile
        private var INSTANCE: FinedDatabase? = null
        
        fun getDatabase(context: Context): FinedDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    FinedDatabase::class.java,
                    "fined_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

