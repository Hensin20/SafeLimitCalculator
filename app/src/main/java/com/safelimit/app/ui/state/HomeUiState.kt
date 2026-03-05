package com.safelimit.app.ui.state

data class HomeUiState(
    val balance: Double = 0.0,
    val dailyLimit: Double = 0.0,
    val spentToday: Double = 0.0,
    val remainingToday: Double = 0.0,
    val daysUntilIncome: Int = 0,
    val mandatoryPayments: Double = 0.0,
    val minReserve: Double = 0.0,
    val isLoading: Boolean = true
)