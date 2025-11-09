package com.example.appfined.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.appfined.data.repository.FinedRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class DashboardViewModel(private val repository: FinedRepository) : ViewModel() {
    val userProgress = repository.getUserProgress()
    val totalExpenses = repository.getTotalExpenses()
    val activeGoals = repository.getActiveGoals()
    
    init {
        viewModelScope.launch {
            repository.initializeProgress()
        }
    }
}

class DashboardViewModelFactory(private val repository: FinedRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DashboardViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DashboardViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

