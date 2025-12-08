package com.ledgerbook.udhaar.data.dao

import androidx.room.*
import com.ledgerbook.udhaar.data.entity.Transaction
import com.ledgerbook.udhaar.data.entity.TransactionType
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
    
    @Query("SELECT * FROM transactions WHERE contactId = :contactId ORDER BY timestamp DESC")
    fun getTransactionsByContact(contactId: Long): Flow<List<Transaction>>
    
    @Query("SELECT * FROM transactions WHERE id = :transactionId")
    fun getTransactionById(transactionId: Long): Flow<Transaction?>
    
    @Query("SELECT * FROM transactions ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentTransactions(limit: Int = 50): Flow<List<Transaction>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: Transaction): Long
    
    @Update
    suspend fun updateTransaction(transaction: Transaction)
    
    @Delete
    suspend fun deleteTransaction(transaction: Transaction)
    
    @Query("""
        SELECT SUM(CASE 
            WHEN type = 'BORROW' THEN amount 
            WHEN type = 'DEPOSIT' THEN -amount 
            ELSE 0 
        END) as balance
        FROM transactions 
        WHERE contactId = :contactId
    """)
    suspend fun getContactBalance(contactId: Long): Double?
    
    @Query("""
        SELECT SUM(amount) 
        FROM transactions 
        WHERE type = :type
    """)
    suspend fun getTotalByType(type: TransactionType): Double?
}
