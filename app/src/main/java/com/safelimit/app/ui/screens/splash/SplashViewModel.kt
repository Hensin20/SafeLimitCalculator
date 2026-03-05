package com.safelimit.app.ui.screens.splash

import ExpenseRepository
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.safelimit.app.ui.navigation.Screen
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

class SplashViewModel(
    private val repository: ExpenseRepository
) : ViewModel() {

    // Тепер ми передаємо рядок (маршрут), куди саме треба перейти
    private val _navigationEvent = MutableSharedFlow<String>()
    val navigationEvent = _navigationEvent.asSharedFlow()

    init {
        viewModelScope.launch {
            delay(2000) // Затримка для анімації

            // Дістаємо дані з бази (один раз)
            val limit = repository.getSafeLimit().firstOrNull()

            // Перевіряємо, чи користувач вже вводив дані
            if (limit != null && (limit.balance > 0 || limit.nextIncomeDate > 0)) {
                _navigationEvent.emit(Screen.Home.route)
            } else {
                _navigationEvent.emit(Screen.Setup.route)
            }
        }
    }
}