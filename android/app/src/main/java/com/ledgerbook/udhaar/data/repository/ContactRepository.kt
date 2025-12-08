package com.ledgerbook.udhaar.data.repository

import com.ledgerbook.udhaar.data.dao.ContactDao
import com.ledgerbook.udhaar.data.dao.AuditLogDao
import com.ledgerbook.udhaar.data.entity.AuditLog
import com.ledgerbook.udhaar.data.entity.Contact
import com.ledgerbook.udhaar.data.entity.ContactStatus
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ContactRepository @Inject constructor(
    private val contactDao: ContactDao,
    private val auditLogDao: AuditLogDao
) {
    
    fun getAllContacts(status: ContactStatus = ContactStatus.ACTIVE): Flow<List<Contact>> {
        return contactDao.getAllContacts(status)
    }
    
    fun getContactById(contactId: Long): Flow<Contact?> {
        return contactDao.getContactById(contactId)
    }
    
    suspend fun getContactByIdSync(contactId: Long): Contact? {
        return contactDao.getContactByIdSync(contactId)
    }
    
    suspend fun insertContact(contact: Contact): Long {
        val id = contactDao.insertContact(contact)
        auditLogDao.insertLog(
            AuditLog(
                action = "CREATE_CONTACT",
                details = "Created contact: ${contact.name}"
            )
        )
        return id
    }
    
    suspend fun updateContact(contact: Contact) {
        contactDao.updateContact(contact)
        auditLogDao.insertLog(
            AuditLog(
                action = "UPDATE_CONTACT",
                details = "Updated contact: ${contact.name}"
            )
        )
    }
    
    suspend fun archiveContact(contactId: Long) {
        contactDao.updateContactStatus(contactId, ContactStatus.ARCHIVED)
        val contact = contactDao.getContactByIdSync(contactId)
        auditLogDao.insertLog(
            AuditLog(
                action = "ARCHIVE_CONTACT",
                details = "Archived contact: ${contact?.name}"
            )
        )
    }
    
    suspend fun deleteContact(contact: Contact) {
        contactDao.deleteContact(contact)
        auditLogDao.insertLog(
            AuditLog(
                action = "DELETE_CONTACT",
                details = "Deleted contact: ${contact.name}"
            )
        )
    }
    
    fun getActiveContactCount(): Flow<Int> {
        return contactDao.getActiveContactCount()
    }
}
