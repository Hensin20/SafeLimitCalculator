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
        repository.getTotalMandatoryPayments()
    ) { limit, spent, mandatoryList ->
        val data = limit ?: SafeLimitEntity()
        val spentToday = spent ?: 0.0

        // ФІКС БАГУ №2: Об'єднуємо обидва джерела обов'язкових платежів
        val finalMandatory = data.mandatoryPayments + (mandatoryList ?: 0.0)

        val currentTime = System.currentTimeMillis()
        val daysUntilIncome = if (data.nextIncomeDate > currentTime) {
            val diffMs = data.nextIncomeDate - currentTime
            max(1, (diffMs / (1000 * 60 * 60 * 24)).toInt())
        } else 1

        // Математика ліміту
        val availableMoney = max(0.0, data.balance - data.reserve - finalMandatory)
        val dailyLimit = availableMoney / daysUntilIncome
        val remainingToday = max(0.0, dailyLimit - spentToday)

        HomeUiState(
            balance = data.balance,
            dailyLimit = dailyLimit,
            spentToday = spentToday,
            remainingToday = remainingToday,
            daysUntilIncome = daysUntilIncome,
            mandatoryPayments = finalMandatory,
            minReserve = data.reserve,
            isLoading = false
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeUiState())

    fun addExpense(amount: Double) {
        viewModelScope.launch {
            val current = repository.getSafeLimit().first() ?: return@launch
            if (amount > uiState.value.remainingToday) {
                notificationHelper.sendLimitAlert(amount)
            }
            repository.addExpense(ExpenseEntity(amount = amount, category = "Загальне", timestamp = System.currentTimeMillis()))
            repository.updateSafeLimit(current.copy(balance = max(0.0, current.balance - amount)))
        }
    }

    fun getAllExpenses() = repository.getAllExpenses()

    fun saveInitialSetup(entity: SafeLimitEntity) {
        viewModelScope.launch { repository.updateSafeLimit(entity) }
    }

    private fun getStartOfDay(): Long {
        val cal = Calendar.getInstance().apply { set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0) }
        return cal.timeInMillis
    }
}