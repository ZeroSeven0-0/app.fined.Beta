package com.example.appfined.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.appfined.data.repository.FinedRepository
import kotlinx.coroutines.launch

class RewardViewModel(private val repository: FinedRepository) : ViewModel() {
    val allRewards = repository.getAllRewards()
    val availableRewards = repository.getAvailableRewards()
    val userProgress = repository.getUserProgress()
    
    fun unlockReward(rewardId: Long) {
        viewModelScope.launch {
            repository.unlockReward(rewardId)
        }
    }
    
    fun initializeRewards() {
        viewModelScope.launch {
            repository.initializeDefaultRewards()
        }
    }
}

class RewardViewModelFactory(private val repository: FinedRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(RewardViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return RewardViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

