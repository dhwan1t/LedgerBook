package com.ledgerbook.udhaar.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "audit_logs")
data class AuditLog(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val action: String,
    val timestamp: Long = System.currentTimeMillis(),
    val details: String? = null
)
