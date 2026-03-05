import com.safelimit.app.data.ExpenseEntity
import com.safelimit.app.data.PaymentDao
import com.safelimit.app.data.PaymentEntity
import com.safelimit.app.data.SafeLimitDao
import com.safelimit.app.data.SafeLimitEntity
import kotlinx.coroutines.flow.Flow

class ExpenseRepository(
    private val safeLimitDao: SafeLimitDao,
    private val paymentDao: PaymentDao
) {

    fun getSafeLimit(): Flow<SafeLimitEntity?> =
        safeLimitDao.getSafeLimit()

    suspend fun updateSafeLimit(limit: SafeLimitEntity) =
        safeLimitDao.saveSafeLimit(limit)

    fun getTodayTotal(startOfDay: Long): Flow<Double?> =
        safeLimitDao.getTodayTotalExpenses(startOfDay)

    suspend fun addExpense(expense: ExpenseEntity) =
        safeLimitDao.insertExpense(expense)

    fun getAllExpenses(): Flow<List<ExpenseEntity>> =
        safeLimitDao.getAllExpenses()

    fun getTotalMandatoryPayments(): Flow<Double?> =
        paymentDao.getTotalMandatoryPayments()

    suspend fun addPayment(payment: PaymentEntity) =
        paymentDao.insertPayment(payment)

    fun getAllPayments(): Flow<List<PaymentEntity>> =
        paymentDao.getAllPayments()

    suspend fun clearAllData() {
        safeLimitDao.deleteSafeLimit()
        safeLimitDao.deleteAllExpenses()
        paymentDao.deleteAllPayments()
    }
}