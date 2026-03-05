package com.safelimit.app.ui.screens.home

import ExpenseRepository
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.safelimit.app.data.ExpenseEntity
import com.safelimit.app.data.SafeLimitEntity
import com.safelimit.app.ui.state.HomeUiState
import com.safelimit.app.ui.utils.NotificationHelper

import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar
import kotlin.math.max

class HomeViewModel(
    private val repository: ExpenseRepository,
    private val notificationHelper: NotificationHelper
) : ViewModel() {

    private val startOfDay = getStartOfDay()


    val uiState: StateFlow<HomeUiState> = combine(
        repository.getSafeLimit(),
        repository.getTodayTotal(startOfDay),
        repository.getTotalMandatoryPayments() // <--- ТРЕТІЙ ПОТІК
    ) { limit, spent, mandatory ->

        val data = limit ?: SafeLimitEntity()
        val spentToday = spent ?: 0.0
        val totalMandatory = mandatory ?: 0.0 // <--- СУМА ПЛАТЕЖІВ З БАЗИ

        // 1. Розрахунок днів
        val currentTime = System.currentTimeMillis()
        val daysUntilIncome = if (data.nextIncomeDate > currentTime) {
            val diffMs = data.nextIncomeDate - currentTime
            java.lang.Math.max(1, (diffMs / (1000 * 60 * 60 * 24)).toInt())
        } else 1

        // 2. СПРАВЖНІЙ РОЗРАХУНОК ЛІМІТУ
        // Баланс МІНУС Резерв МІНУС Обов'язкові платежі
        val availableMoney = java.lang.Math.max(0.0, data.balance - data.reserve - totalMandatory)
        val dailyLimit = availableMoney / daysUntilIncome
        val remainingToday = java.lang.Math.max(0.0, dailyLimit - spentToday)

        HomeUiState(
            balance = data.balance,
            dailyLimit = dailyLimit,
            spentToday = spentToday,
            remainingToday = remainingToday,
            daysUntilIncome = daysUntilIncome,
            mandatoryPayments = totalMandatory, // <--- ПЕРЕДАЄМО В UI
            minReserve = data.reserve,
            isLoading = false
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        HomeUiState()
    )

    fun addExpense(amount: Double) {
        viewModelScope.launch {
            // 1. Отримуємо поточний стан лімітів
            val current = repository.getSafeLimit().first() ?: return@launch

            val state = uiState.value
            if (amount > state.remainingToday) {
                notificationHelper.sendLimitAlert(amount)
            }

            // 3. Зберігаємо витрату в історію
            repository.addExpense(
                ExpenseEntity(
                    amount = amount,
                    category = "Загальне",
                    timestamp = System.currentTimeMillis()
                )
            )

            // 4. Оновлюємо загальний баланс
            val newBalance = max(0.0, current.balance - amount)
            repository.updateSafeLimit(current.copy(balance = newBalance))
        }
    }

    // ЦЯ ФУНКЦІЯ ВИПРАВИТЬ ПОМИЛКУ В ExpensesScreen:
    fun getAllExpenses(): Flow<List<ExpenseEntity>> {
        return repository.getAllExpenses()
    }
    // Додай цю функцію у HomeViewModel
    fun saveInitialSetup(entity: SafeLimitEntity) {
        viewModelScope.launch {
            repository.updateSafeLimit(entity)
        }
    }

    private fun getStartOfDay(): Long {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }
        return calendar.timeInMillis
    }
}