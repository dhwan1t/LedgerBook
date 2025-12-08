package com.ledgerbook.udhaar.data

import androidx.room.TypeConverter
import com.ledgerbook.udhaar.data.entity.ContactStatus
import com.ledgerbook.udhaar.data.entity.ProofStatus
import com.ledgerbook.udhaar.data.entity.TransactionType

class Converters {
    
    @TypeConverter
    fun fromContactStatus(value: ContactStatus): String {
        return value.name
    }
    
    @TypeConverter
    fun toContactStatus(value: String): ContactStatus {
        return ContactStatus.valueOf(value)
    }
    
    @TypeConverter
    fun fromTransactionType(value: TransactionType): String {
        return value.name
    }
    
    @TypeConverter
    fun toTransactionType(value: String): TransactionType {
        return TransactionType.valueOf(value)
    }
    
    @TypeConverter
    fun fromProofStatus(value: ProofStatus): String {
        return value.name
    }
    
    @TypeConverter
    fun toProofStatus(value: String): ProofStatus {
        return ProofStatus.valueOf(value)
    }
}
