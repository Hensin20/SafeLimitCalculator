package com.safelimit.app.data

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface SafeLimitDao {

    // SafeLimit
    @Query("SELECT * FROM safe_limit_table WHERE id = 1")
    fun getSafeLimit(): Flow<SafeLimitEntity?>

    @Upsert
    suspend fun saveSafeLimit(entity: SafeLimitEntity)

    // Expenses
    @Query("SELECT SUM(amount) FROM expenses_table WHERE timestamp >= :startOfDay")
    fun getTodayTotalExpenses(startOfDay: Long): Flow<Double?>

    @Upsert
    suspend fun insertExpense(expense: ExpenseEntity)

    @Query("SELECT * FROM expenses_table ORDER BY timestamp DESC")
    fun getAllExpenses(): Flow<List<ExpenseEntity>>

    @Query("DELETE FROM safe_limit_table")
    suspend fun deleteSafeLimit()

    @Query("DELETE FROM expenses_table")
    suspend fun deleteAllExpenses()

}