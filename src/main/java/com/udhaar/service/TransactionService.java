package com.udhaar.service;

import com.udhaar.model.AuditLog;
import com.udhaar.model.Transaction;
import com.udhaar.model.Transaction.TransactionStatus;
import com.udhaar.model.Transaction.TransactionType;
import com.udhaar.persistence.AuditLogDAO;
import com.udhaar.persistence.DatabaseManager;
import com.udhaar.persistence.TransactionDAO;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

/**
 * Service for managing transactions.
 */
public class TransactionService {

    private final TransactionDAO transactionDAO;
    private final AuditLogDAO auditLogDAO;
    private final ContactService contactService;

    public TransactionService(DatabaseManager dbManager, ContactService contactService) {
        this.transactionDAO = new TransactionDAO(dbManager);
        this.auditLogDAO = new AuditLogDAO(dbManager);
        this.contactService = contactService;
    }

    /**
     * Create a new transaction.
     * If no proof is attached, transaction is automatically CONFIRMED.
     */
    public Transaction createTransaction(Long contactId, BigDecimal amount,
            TransactionType type, String note,
            String createdBy) throws SQLException {
        Transaction transaction = Transaction.builder()
                .contactId(contactId)
                .amount(amount)
                .type(type)
                .status(TransactionStatus.CONFIRMED) // Default to CONFIRMED
                .createdBy(createdBy)
                .note(note)
                .build();

        // Save to database
        transaction = transactionDAO.create(transaction);

        // Update contact balance (only for CONFIRMED transactions)
        updateContactBalance(transaction);

        // Audit log
        auditLogDAO.create(AuditLog.builder()
                .action("CREATE_TRANSACTION")
                .entityType("TRANSACTION")
                .entityId(transaction.getId())
                .performedBy(createdBy)
                .details(String.format("Created %s transaction: %.2f", type, amount))
                .build());

        return transaction;
    }

    /**
     * Get transaction by ID.
     */
    public Transaction getTransaction(Long id) throws SQLException {
        return transactionDAO.findById(id)
                .orElseThrow(() -> new SQLException("Transaction not found: " + id));
    }

    /**
     * List all transactions for a contact.
     */
    public List<Transaction> listTransactionsByContact(Long contactId) throws SQLException {
        return transactionDAO.findByContact(contactId);
    }

    /**
     * List all pending transactions.
     */
    public List<Transaction> listPendingTransactions() throws SQLException {
        return transactionDAO.findPending();
    }

    /**
     * Attach proof to transaction and set status to PENDING.
     */
    public void attachProof(Long transactionId, Long proofId, String attachedBy) throws SQLException {
        Transaction transaction = getTransaction(transactionId);

        // If transaction was CONFIRMED, revert the balance change
        if (transaction.isConfirmed()) {
            revertBalanceChange(transaction);
        }

        // Update transaction with proof and set to PENDING
        transactionDAO.updateProofId(transactionId, proofId);
        transactionDAO.updateStatus(transactionId, TransactionStatus.PENDING, attachedBy);

        // Audit log
        auditLogDAO.create(AuditLog.builder()
                .action("ATTACH_PROOF")
                .entityType("TRANSACTION")
                .entityId(transactionId)
                .performedBy(attachedBy)
                .details(String.format("Attached proof %d, status set to PENDING", proofId))
                .build());
    }

    /**
     * Confirm a transaction.
     */
    public void confirmTransaction(Long transactionId, String confirmedBy) throws SQLException {
        Transaction transaction = getTransaction(transactionId);

        if (transaction.isConfirmed()) {
            throw new SQLException("Transaction already confirmed: " + transactionId);
        }

        // Update status
        transactionDAO.updateStatus(transactionId, TransactionStatus.CONFIRMED, confirmedBy);

        // Update contact balance
        transaction.setStatus(TransactionStatus.CONFIRMED);
        updateContactBalance(transaction);

        // Audit log
        auditLogDAO.create(AuditLog.builder()
                .action("CONFIRM_TRANSACTION")
                .entityType("TRANSACTION")
                .entityId(transactionId)
                .performedBy(confirmedBy)
                .details("Transaction confirmed")
                .build());
    }

    /**
     * Reject a transaction.
     */
    public void rejectTransaction(Long transactionId, String rejectedBy) throws SQLException {
        Transaction transaction = getTransaction(transactionId);

        if (transaction.isConfirmed()) {
            throw new SQLException("Cannot reject confirmed transaction: " + transactionId);
        }

        // Update status
        transactionDAO.updateStatus(transactionId, TransactionStatus.REJECTED, rejectedBy);

        // Audit log
        auditLogDAO.create(AuditLog.builder()
                .action("REJECT_TRANSACTION")
                .entityType("TRANSACTION")
                .entityId(transactionId)
                .performedBy(rejectedBy)
                .details("Transaction rejected")
                .build());
    }

    /**
     * Update contact balance based on transaction.
     */
    private void updateContactBalance(Transaction transaction) throws SQLException {
        if (!transaction.isConfirmed()) {
            return;
        }

        BigDecimal balanceChange;
        if (transaction.getType() == TransactionType.BORROW) {
            // Customer borrows - increases balance (debt)
            balanceChange = transaction.getAmount();
        } else {
            // Customer deposits - decreases balance (payment)
            balanceChange = transaction.getAmount().negate();
        }

        contactService.recalculateBalance(transaction.getContactId(), balanceChange);
    }

    /**
     * Revert balance change when transaction moves from CONFIRMED to PENDING.
     */
    private void revertBalanceChange(Transaction transaction) throws SQLException {
        BigDecimal balanceChange;
        if (transaction.getType() == TransactionType.BORROW) {
            // Revert borrow - decrease balance
            balanceChange = transaction.getAmount().negate();
        } else {
            // Revert deposit - increase balance
            balanceChange = transaction.getAmount();
        }

        contactService.recalculateBalance(transaction.getContactId(), balanceChange);
    }
}
