package com.safelimit.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PaymentDao {
    @Query("SELECT * FROM payments_table ORDER BY dueDate ASC")
    fun getAllPayments(): Flow<List<PaymentEntity>>

    @Query("SELECT SUM(amount) FROM payments_table")
    fun getTotalMandatoryPayments(): Flow<Double?>

    @Insert
    suspend fun insertPayment(payment: PaymentEntity)

    @Query("DELETE FROM payments_table")
    suspend fun deleteAllPayments()
}