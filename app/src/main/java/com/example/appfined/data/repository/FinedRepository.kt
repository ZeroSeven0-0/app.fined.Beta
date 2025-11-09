package com.example.appfined.data.repository

import com.example.appfined.data.dao.ExpenseDao
import com.example.appfined.data.dao.GoalDao
import com.example.appfined.data.dao.RewardDao
import com.example.appfined.data.dao.UserProgressDao
import com.example.appfined.data.model.Expense
import com.example.appfined.data.model.Goal
import com.example.appfined.data.model.Reward
import com.example.appfined.data.model.UserProgress
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class FinedRepository(
    private val expenseDao: ExpenseDao,
    private val goalDao: GoalDao,
    private val rewardDao: RewardDao,
    private val userProgressDao: UserProgressDao
) {
    // Expenses
    fun getAllExpenses(): Flow<List<Expense>> = expenseDao.getAllExpenses()
    fun getTotalExpenses(): Flow<Double?> = expenseDao.getTotalExpenses()
    suspend fun insertExpense(expense: Expense): Long {
        val id = expenseDao.insertExpense(expense)
        userProgressDao.addExpense(expense.amount)
        awardPointsForExpense(expense.amount)
        return id
    }
    suspend fun deleteExpense(expense: Expense) = expenseDao.deleteExpense(expense)
    
    // Goals
    fun getAllGoals(): Flow<List<Goal>> = goalDao.getAllGoals()
    fun getActiveGoals(): Flow<List<Goal>> = goalDao.getActiveGoals()
    suspend fun getGoalById(id: Long): Goal? = goalDao.getGoalById(id)
    suspend fun insertGoal(goal: Goal): Long = goalDao.insertGoal(goal)
    suspend fun updateGoal(goal: Goal) {
        goalDao.updateGoal(goal)
        if (goal.isCompleted && goal.currentAmount >= goal.targetAmount) {
            awardPointsForGoalCompletion(goal.targetAmount)
        }
    }
    suspend fun deleteGoal(goal: Goal) = goalDao.deleteGoal(goal)
    
    // Rewards
    fun getAllRewards(): Flow<List<Reward>> = rewardDao.getAllRewards()
    fun getAvailableRewards(): Flow<List<Reward>> {
        return kotlinx.coroutines.flow.flow {
            val progress = userProgressDao.getUserProgress().first()
            val points = progress?.totalPoints ?: 0
            rewardDao.getAvailableRewards(points).collect { emit(it) }
        }
    }
    suspend fun unlockReward(rewardId: Long) {
        val reward = rewardDao.getRewardById(rewardId)
        reward?.let {
            if (!it.isUnlocked) {
                val progress = userProgressDao.getUserProgress().first()
                if (progress != null && progress.totalPoints >= it.pointsRequired) {
                    rewardDao.updateReward(it.copy(isUnlocked = true, unlockedAt = System.currentTimeMillis()))
                    userProgressDao.addPoints(-it.pointsRequired)
                }
            }
        }
    }
    suspend fun initializeDefaultRewards() {
        val existingRewards = getAllRewards().first()
        if (existingRewards.isEmpty()) {
            val defaultRewards = listOf(
                Reward(
                    name = "Primer Ahorro",
                    description = "¡Felicidades por tu primer ahorro!",
                    pointsRequired = 50,
                    icon = "🎉"
                ),
                Reward(
                    name = "Ahorrador Novato",
                    description = "Has ahorrado 100€",
                    pointsRequired = 200,
                    icon = "💰"
                ),
                Reward(
                    name = "Meta Cumplida",
                    description = "Completaste tu primera meta",
                    pointsRequired = 300,
                    icon = "🎯"
                ),
                Reward(
                    name = "Ahorrador Experto",
                    description = "Has ahorrado 500€",
                    pointsRequired = 500,
                    icon = "💎"
                ),
                Reward(
                    name = "Maestro del Ahorro",
                    description = "Has ahorrado 1000€",
                    pointsRequired = 1000,
                    icon = "👑"
                ),
                Reward(
                    name = "Racha de 7 días",
                    description = "Has registrado actividad 7 días seguidos",
                    pointsRequired = 350,
                    icon = "🔥"
                ),
                Reward(
                    name = "Organizador",
                    description = "Has registrado 50 gastos",
                    pointsRequired = 400,
                    icon = "📊"
                ),
                Reward(
                    name = "Campeón de Metas",
                    description = "Has completado 5 metas",
                    pointsRequired = 800,
                    icon = "🏆"
                )
            )
            
            defaultRewards.forEach { reward ->
                rewardDao.insertReward(reward)
            }
        }
    }
    
    // User Progress
    fun getUserProgress(): Flow<UserProgress?> = userProgressDao.getUserProgress()
    suspend fun initializeProgress() {
        val progress = userProgressDao.getUserProgress().first()
        if (progress == null) {
            userProgressDao.insertOrUpdateProgress(UserProgress())
        }
    }
    
    // Gamification logic
    private suspend fun awardPointsForExpense(amount: Double) {
        // Pequeña penalización por gastos, pero también puntos por registrar
        val points = 5 // Puntos por registrar gastos (buen hábito)
        userProgressDao.addPoints(points)
        checkLevelUp()
    }
    
    private suspend fun awardPointsForGoalCompletion(targetAmount: Double) {
        val points = (targetAmount / 10).toInt().coerceAtLeast(50) // Mínimo 50 puntos
        userProgressDao.addPoints(points)
        userProgressDao.incrementGoalsCompleted()
        userProgressDao.addSavings(targetAmount)
        checkLevelUp()
    }
    
    suspend fun awardPointsForSavings(amount: Double) {
        val points = (amount / 5).toInt().coerceIn(10, 200)
        userProgressDao.addPoints(points)
        userProgressDao.addSavings(amount)
        checkLevelUp()
    }
    
    private suspend fun checkLevelUp() {
        val progress = userProgressDao.getUserProgress().first() ?: return
        val pointsForNextLevel = progress.getPointsForNextLevel()
        if (progress.totalPoints >= pointsForNextLevel) {
            val newLevel = progress.level + 1
            userProgressDao.updateProgress(progress.copy(level = newLevel))
        }
    }
}

