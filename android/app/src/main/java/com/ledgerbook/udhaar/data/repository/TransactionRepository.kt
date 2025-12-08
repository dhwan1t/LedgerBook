package com.ledgerbook.udhaar.data.repository

import com.ledgerbook.udhaar.data.dao.AuditLogDao
import com.ledgerbook.udhaar.data.dao.TransactionDao
import com.ledgerbook.udhaar.data.entity.AuditLog
import com.ledgerbook.udhaar.data.entity.Transaction
import com.ledgerbook.udhaar.data.entity.TransactionType
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TransactionRepository @Inject constructor(
    private val transactionDao: TransactionDao,
    private val auditLogDao: AuditLogDao
) {
    
    fun getTransactionsByContact(contactId: Long): Flow<List<Transaction>> {
        return transactionDao.getTransactionsByContact(contactId)
    }
    
    fun getTransactionById(transactionId: Long): Flow<Transaction?> {
        return transactionDao.getTransactionById(transactionId)
    }
    
    fun getRecentTransactions(limit: Int = 50): Flow<List<Transaction>> {
        return transactionDao.getRecentTransactions(limit)
    }
    
    suspend fun insertTransaction(transaction: Transaction): Long {
        val id = transactionDao.insertTransaction(transaction)
        auditLogDao.insertLog(
            AuditLog(
                action = "CREATE_TRANSACTION",
                details = "Created ${transaction.type} transaction: ₹${transaction.amount}"
            )
        )
        return id
    }
    
    suspend fun updateTransaction(transaction: Transaction) {
        transactionDao.updateTransaction(transaction)
        auditLogDao.insertLog(
            AuditLog(
                action = "UPDATE_TRANSACTION",
                details = "Updated transaction: ₹${transaction.amount}"
            )
        )
    }
    
    suspend fun deleteTransaction(transaction: Transaction) {
        transactionDao.deleteTransaction(transaction)
        auditLogDao.insertLog(
            AuditLog(
                action = "DELETE_TRANSACTION",
                details = "Deleted transaction: ₹${transaction.amount}"
            )
        )
    }
    
    suspend fun getContactBalance(contactId: Long): Double {
        return transactionDao.getContactBalance(contactId) ?: 0.0
    }
    
    suspend fun getTotalByType(type: TransactionType): Double {
        return transactionDao.getTotalByType(type) ?: 0.0
    }
}
