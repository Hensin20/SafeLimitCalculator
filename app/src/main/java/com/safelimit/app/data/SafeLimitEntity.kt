package com.safelimit.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "safe_limit_table")
data class SafeLimitEntity(
    @PrimaryKey val id: Int = 1,
    val balance: Double = 0.0,         // <-- Обов'язково = 0.0
    val nextIncomeDate: Long = 0L,     // <-- Обов'язково = 0L
    val reserve: Double = 0.0,          // <-- Обов'язково = 0.0
    val mandatoryPayments: Double = 0.0
)