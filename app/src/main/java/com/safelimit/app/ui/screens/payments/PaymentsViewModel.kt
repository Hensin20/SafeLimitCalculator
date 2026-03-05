package com.safelimit.app.ui.screens.payments

import ExpenseRepository
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.safelimit.app.data.PaymentEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PaymentsViewModel(
    private val repository: ExpenseRepository
) : ViewModel() {

    // Отримуємо список усіх платежів з бази
    val payments = repository.getAllPayments()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Функція для додавання нового платежу
    fun addPayment(name: String, amount: Double) {
        viewModelScope.launch {
            repository.addPayment(
                PaymentEntity(
                    name = name,
                    amount = amount,
                    dueDate = System.currentTimeMillis() // Поки ставимо поточний час для спрощення
                )
            )
        }
    }
}