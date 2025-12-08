package com.ledgerbook.udhaar.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "contacts")
data class Contact(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val phone: String,
    val photoUri: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val status: ContactStatus = ContactStatus.ACTIVE
)

enum class ContactStatus {
    ACTIVE,
    ARCHIVED
}
