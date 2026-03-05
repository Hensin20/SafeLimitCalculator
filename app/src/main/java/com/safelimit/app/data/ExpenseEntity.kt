package com.safelimit.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "expenses_table")
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val amount: Double,
    val category: String = "Загальне", // Значення за замовчуванням
    val timestamp: Long = System.currentTimeMillis()
)