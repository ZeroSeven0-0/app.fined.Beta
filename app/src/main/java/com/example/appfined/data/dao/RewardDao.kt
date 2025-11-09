package com.example.appfined.data.dao

import androidx.room.*
import com.example.appfined.data.model.Reward
import kotlinx.coroutines.flow.Flow

@Dao
interface RewardDao {
    @Query("SELECT * FROM rewards ORDER BY pointsRequired ASC")
    fun getAllRewards(): Flow<List<Reward>>
    
    @Query("SELECT * FROM rewards WHERE isUnlocked = 1 ORDER BY unlockedAt DESC")
    fun getUnlockedRewards(): Flow<List<Reward>>
    
    @Query("SELECT * FROM rewards WHERE isUnlocked = 0 AND pointsRequired <= :userPoints ORDER BY pointsRequired ASC")
    fun getAvailableRewards(userPoints: Int): Flow<List<Reward>>
    
    @Query("SELECT * FROM rewards WHERE id = :id")
    suspend fun getRewardById(id: Long): Reward?
    
    @Insert
    suspend fun insertReward(reward: Reward): Long
    
    @Update
    suspend fun updateReward(reward: Reward)
    
    @Delete
    suspend fun deleteReward(reward: Reward)
}

