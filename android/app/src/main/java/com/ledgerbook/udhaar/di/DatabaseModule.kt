package com.ledgerbook.udhaar.di

import android.content.Context
import com.ledgerbook.udhaar.data.AppDatabase
import com.ledgerbook.udhaar.data.dao.AuditLogDao
import com.ledgerbook.udhaar.data.dao.ContactDao
import com.ledgerbook.udhaar.data.dao.ProofDao
import com.ledgerbook.udhaar.data.dao.TransactionDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    
    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return AppDatabase.getDatabase(context)
    }
    
    @Provides
    fun provideContactDao(database: AppDatabase): ContactDao {
        return database.contactDao()
    }
    
    @Provides
    fun provideTransactionDao(database: AppDatabase): TransactionDao {
        return database.transactionDao()
    }
    
    @Provides
    fun provideProofDao(database: AppDatabase): ProofDao {
        return database.proofDao()
    }
    
    @Provides
    fun provideAuditLogDao(database: AppDatabase): AuditLogDao {
        return database.auditLogDao()
    }
}
