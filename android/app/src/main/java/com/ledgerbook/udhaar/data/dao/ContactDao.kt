package com.ledgerbook.udhaar.data.dao

import androidx.room.*
import com.ledgerbook.udhaar.data.entity.Contact
import com.ledgerbook.udhaar.data.entity.ContactStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface ContactDao {
    
    @Query("SELECT * FROM contacts WHERE status = :status ORDER BY name ASC")
    fun getAllContacts(status: ContactStatus = ContactStatus.ACTIVE): Flow<List<Contact>>
    
    @Query("SELECT * FROM contacts WHERE id = :contactId")
    fun getContactById(contactId: Long): Flow<Contact?>
    
    @Query("SELECT * FROM contacts WHERE id = :contactId")
    suspend fun getContactByIdSync(contactId: Long): Contact?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContact(contact: Contact): Long
    
    @Update
    suspend fun updateContact(contact: Contact)
    
    @Delete
    suspend fun deleteContact(contact: Contact)
    
    @Query("UPDATE contacts SET status = :status WHERE id = :contactId")
    suspend fun updateContactStatus(contactId: Long, status: ContactStatus)
    
    @Query("SELECT COUNT(*) FROM contacts WHERE status = 'ACTIVE'")
    fun getActiveContactCount(): Flow<Int>
}
