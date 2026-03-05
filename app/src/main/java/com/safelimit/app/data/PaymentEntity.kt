package com.safelimit.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "payments_table")
data class PaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val amount: Double,
    val dueDate: Long // Дата, коли треба заплатити
)