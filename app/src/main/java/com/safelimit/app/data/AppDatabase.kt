package com.safelimit.app.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        SafeLimitEntity::class,
        ExpenseEntity::class,
        PaymentEntity::class // <--- ДОДАЛИ ТАБЛИЦЮ ПЛАТЕЖІВ
    ],
    version = 3, // <--- ЗБІЛЬШИЛИ ВЕРСІЮ, БО ЗМІНИЛАСЯ СТРУКТУРА
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun safeLimitDao(): SafeLimitDao
    abstract fun paymentDao(): PaymentDao // <--- ДОДАЛИ DAO
}