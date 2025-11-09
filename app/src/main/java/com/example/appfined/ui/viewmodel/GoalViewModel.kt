package com.example.appfined.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.appfined.data.model.Goal
import com.example.appfined.data.repository.FinedRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class GoalViewModel(private val repository: FinedRepository) : ViewModel() {
    val goals = repository.getAllGoals()
    val activeGoals = repository.getActiveGoals()
    
    private val _uiState = MutableStateFlow(GoalUiState())
    val uiState: StateFlow<GoalUiState> = _uiState.asStateFlow()
    
    fun addGoal(goal: Goal) {
        viewModelScope.launch {
            repository.insertGoal(goal)
            _uiState.value = _uiState.value.copy(showAddDialog = false)
        }
    }
    
    fun updateGoal(goal: Goal) {
        viewModelScope.launch {
            repository.updateGoal(goal)
        }
    }
    
    fun addToGoal(goalId: Long, amount: Double) {
        viewModelScope.launch {
            val goal = repository.getGoalById(goalId)
            goal?.let {
                val newAmount = it.currentAmount + amount
                val isCompleted = newAmount >= it.targetAmount
                updateGoal(it.copy(currentAmount = newAmount, isCompleted = isCompleted))
                if (isCompleted) {
                    repository.awardPointsForSavings(amount)
                }
            }
        }
    }
    
    fun deleteGoal(goal: Goal) {
        viewModelScope.launch {
            repository.deleteGoal(goal)
        }
    }
    
    fun showAddDialog() {
        _uiState.value = _uiState.value.copy(showAddDialog = true)
    }
    
    fun hideAddDialog() {
        _uiState.value = _uiState.value.copy(showAddDialog = false)
    }
}

data class GoalUiState(
    val showAddDialog: Boolean = false
)

class GoalViewModelFactory(private val repository: FinedRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(GoalViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return GoalViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

