package com.udhaar.service;

import com.udhaar.model.AuditLog;
import com.udhaar.model.Contact;
import com.udhaar.persistence.AuditLogDAO;
import com.udhaar.persistence.ContactDAO;
import com.udhaar.persistence.DatabaseManager;
import com.udhaar.util.FileUtils;

import java.io.File;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

/**
 * Service for managing contacts.
 */
public class ContactService {

    private final ContactDAO contactDAO;
    private final AuditLogDAO auditLogDAO;
    private static final String CONTACTS_PHOTO_DIR = "data/contacts";

    public ContactService(DatabaseManager dbManager) {
        this.contactDAO = new ContactDAO(dbManager);
        this.auditLogDAO = new AuditLogDAO(dbManager);
    }

    /**
     * Create a new contact.
     */
    public Contact createContact(String name, String phone, File photoFile, String createdBy)
            throws SQLException {
        try {
            Contact contact = Contact.builder()
                    .name(name)
                    .phone(phone)
                    .balance(BigDecimal.ZERO)
                    .build();

            // Handle photo if provided
            if (photoFile != null && photoFile.exists()) {
                File photoDir = new File(CONTACTS_PHOTO_DIR);
                FileUtils.ensureDirectoryExists(photoDir);

                File copiedPhoto = FileUtils.copyFile(photoFile, photoDir);
                contact.setPhotoPath(copiedPhoto.getAbsolutePath());
            }

            // Save to database
            contact = contactDAO.create(contact);

            // Audit log
            auditLogDAO.create(AuditLog.builder()
                    .action("CREATE_CONTACT")
                    .entityType("CONTACT")
                    .entityId(contact.getId())
                    .performedBy(createdBy)
                    .details(String.format("Created contact: %s", name))
                    .build());

            return contact;

        } catch (Exception e) {
            throw new SQLException("Failed to create contact", e);
        }
    }

    /**
     * Get contact by ID.
     */
    public Contact getContact(Long id) throws SQLException {
        return contactDAO.findById(id)
                .orElseThrow(() -> new SQLException("Contact not found: " + id));
    }

    /**
     * List all contacts.
     */
    public List<Contact> listContacts(boolean includeArchived) throws SQLException {
        return contactDAO.findAll(includeArchived);
    }

    /**
     * Update contact information.
     */
    public void updateContact(Contact contact, String updatedBy) throws SQLException {
        contactDAO.update(contact);

        // Audit log
        auditLogDAO.create(AuditLog.builder()
                .action("UPDATE_CONTACT")
                .entityType("CONTACT")
                .entityId(contact.getId())
                .performedBy(updatedBy)
                .details(String.format("Updated contact: %s", contact.getName()))
                .build());
    }

    /**
     * Archive a contact (soft delete).
     */
    public void archiveContact(Long contactId, String archivedBy) throws SQLException {
        Contact contact = getContact(contactId);

        contactDAO.archive(contactId);

        // Audit log
        auditLogDAO.create(AuditLog.builder()
                .action("ARCHIVE_CONTACT")
                .entityType("CONTACT")
                .entityId(contactId)
                .performedBy(archivedBy)
                .details(String.format("Archived contact: %s", contact.getName()))
                .build());
    }

    /**
     * Update contact balance.
     */
    public void updateBalance(Long contactId, BigDecimal newBalance) throws SQLException {
        contactDAO.updateBalance(contactId, newBalance);
    }

    /**
     * Recalculate and update contact balance based on transactions.
     */
    public void recalculateBalance(Long contactId, BigDecimal balanceChange) throws SQLException {
        Contact contact = getContact(contactId);
        BigDecimal newBalance = contact.getBalance().add(balanceChange);
        updateBalance(contactId, newBalance);
    }
}
