package com.ledgerbook.udhaar.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.ledgerbook.udhaar.data.dao.AuditLogDao
import com.ledgerbook.udhaar.data.dao.ContactDao
import com.ledgerbook.udhaar.data.dao.ProofDao
import com.ledgerbook.udhaar.data.dao.TransactionDao
import com.ledgerbook.udhaar.data.entity.AuditLog
import com.ledgerbook.udhaar.data.entity.Contact
import com.ledgerbook.udhaar.data.entity.Proof
import com.ledgerbook.udhaar.data.entity.Transaction

@Database(
    entities = [
        Contact::class,
        Transaction::class,
        Proof::class,
        AuditLog::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    
    abstract fun contactDao(): ContactDao
    abstract fun transactionDao(): TransactionDao
    abstract fun proofDao(): ProofDao
    abstract fun auditLogDao(): AuditLogDao
    
    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null
        
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "udhaar_ledger_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
