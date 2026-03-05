package com.safelimit.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {

    @Query("SELECT * FROM expenses_table ORDER BY timestamp DESC")
    fun getAllExpenses(): Flow<List<ExpenseEntity>>

    @Query("SELECT SUM(amount) FROM expenses_table WHERE timestamp >= :startOfDay")
    fun getTodayTotal(startOfDay: Long): Flow<Double?>

    @Upsert
    suspend fun insertExpense(expense: ExpenseEntity)
}