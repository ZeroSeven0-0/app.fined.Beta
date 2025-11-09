package com.example.appfined.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_progress")
data class UserProgress(
    @PrimaryKey
    val id: Long = 1,
    val totalPoints: Int = 0,
    val level: Int = 1,
    val totalSavings: Double = 0.0,
    val totalExpenses: Double = 0.0,
    val goalsCompleted: Int = 0,
    val streakDays: Int = 0,
    val lastActivityDate: Long = System.currentTimeMillis()
) {
    fun getPointsForNextLevel(): Int {
        return level * 100
    }
    
    fun getProgressToNextLevel(): Float {
        val pointsForNextLevel = getPointsForNextLevel()
        val pointsInCurrentLevel = totalPoints - ((level - 1) * 100)
        return (pointsInCurrentLevel.toFloat() / pointsForNextLevel).coerceIn(0f, 1f)
    }
}

