package com.example.appfined.data.dao

import androidx.room.*
import com.example.appfined.data.model.UserProgress
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProgressDao {
    @Query("SELECT * FROM user_progress WHERE id = 1")
    fun getUserProgress(): Flow<UserProgress?>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateProgress(progress: UserProgress)
    
    @Update
    suspend fun updateProgress(progress: UserProgress)
    
    @Query("UPDATE user_progress SET totalPoints = totalPoints + :points WHERE id = 1")
    suspend fun addPoints(points: Int)
    
    @Query("UPDATE user_progress SET totalSavings = totalSavings + :amount WHERE id = 1")
    suspend fun addSavings(amount: Double)
    
    @Query("UPDATE user_progress SET totalExpenses = totalExpenses + :amount WHERE id = 1")
    suspend fun addExpense(amount: Double)
    
    @Query("UPDATE user_progress SET goalsCompleted = goalsCompleted + 1 WHERE id = 1")
    suspend fun incrementGoalsCompleted()
}

