package com.safelimit.app.ui.screens.settings

import ExpenseRepository
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val repository: ExpenseRepository
) : ViewModel() {

    // Отримуємо поточні налаштування ліміту
    val safeLimit = repository.getSafeLimit()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Функція для оновлення резерву
    fun updateReserve(newReserve: Double) {
        viewModelScope.launch {
            val current = repository.getSafeLimit().firstOrNull() ?: return@launch
            repository.updateSafeLimit(current.copy(reserve = newReserve))
        }
    }
    // Додай цей метод всередину SettingsViewModel
    fun clearAllData(onCleared: () -> Unit) {
        viewModelScope.launch {
            repository.clearAllData()
            onCleared() // Викликаємо колбек, коли база повністю очищена
        }
    }

    fun resetSettings() {
        viewModelScope.launch {
            val current = repository.getSafeLimit().firstOrNull() ?: return@launch
            // Скидаємо резерв до нуля
            repository.updateSafeLimit(current.copy(reserve = 0.0))
        }
    }
}