package com.udhaar.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Represents a transaction in the Udhaar ledger.
 * Transactions can be either BORROW (customer takes credit) or DEPOSIT
 * (customer pays back).
 */
public class Transaction {

    public enum TransactionType {
        BORROW, // Customer borrows money (increases balance)
        DEPOSIT // Customer deposits money (decreases balance)
    }

    public enum TransactionStatus {
        PENDING, // Awaiting confirmation (has proof attached)
        CONFIRMED, // Confirmed by both parties
        REJECTED // Rejected during confirmation
    }

    private Long id;
    private Long contactId;
    private BigDecimal amount;
    private TransactionType type;
    private TransactionStatus status;
    private String createdBy;
    private LocalDateTime createdAt;
    private String confirmedBy;
    private LocalDateTime confirmedAt;
    private Long proofId;
    private String note;

    // Constructors
    public Transaction() {
        this.status = TransactionStatus.CONFIRMED; // Default to CONFIRMED if no proof
        this.createdAt = LocalDateTime.now();
    }

    public Transaction(Long id, Long contactId, BigDecimal amount, TransactionType type,
            TransactionStatus status, String createdBy, LocalDateTime createdAt,
            String confirmedBy, LocalDateTime confirmedAt, Long proofId, String note) {
        this.id = id;
        this.contactId = contactId;
        this.amount = amount;
        this.type = type;
        this.status = status;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
        this.confirmedBy = confirmedBy;
        this.confirmedAt = confirmedAt;
        this.proofId = proofId;
        this.note = note;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getContactId() {
        return contactId;
    }

    public void setContactId(Long contactId) {
        this.contactId = contactId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public TransactionType getType() {
        return type;
    }

    public void setType(TransactionType type) {
        this.type = type;
    }

    public TransactionStatus getStatus() {
        return status;
    }

    public void setStatus(TransactionStatus status) {
        this.status = status;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getConfirmedBy() {
        return confirmedBy;
    }

    public void setConfirmedBy(String confirmedBy) {
        this.confirmedBy = confirmedBy;
    }

    public LocalDateTime getConfirmedAt() {
        return confirmedAt;
    }

    public void setConfirmedAt(LocalDateTime confirmedAt) {
        this.confirmedAt = confirmedAt;
    }

    public Long getProofId() {
        return proofId;
    }

    public void setProofId(Long proofId) {
        this.proofId = proofId;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    // Helper methods
    public boolean isPending() {
        return status == TransactionStatus.PENDING;
    }

    public boolean isConfirmed() {
        return status == TransactionStatus.CONFIRMED;
    }

    public boolean isRejected() {
        return status == TransactionStatus.REJECTED;
    }

    public boolean hasProof() {
        return proofId != null;
    }

    public void confirm(String confirmedBy) {
        this.status = TransactionStatus.CONFIRMED;
        this.confirmedBy = confirmedBy;
        this.confirmedAt = LocalDateTime.now();
    }

    public void reject(String rejectedBy) {
        this.status = TransactionStatus.REJECTED;
        this.confirmedBy = rejectedBy;
        this.confirmedAt = LocalDateTime.now();
    }

    // Builder pattern
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private Long contactId;
        private BigDecimal amount;
        private TransactionType type;
        private TransactionStatus status;
        private String createdBy;
        private LocalDateTime createdAt;
        private String confirmedBy;
        private LocalDateTime confirmedAt;
        private Long proofId;
        private String note;

        public Builder id(Long id) {
            this.id = id;
            return this;
        }

        public Builder contactId(Long contactId) {
            this.contactId = contactId;
            return this;
        }

        public Builder amount(BigDecimal amount) {
            this.amount = amount;
            return this;
        }

        public Builder type(TransactionType type) {
            this.type = type;
            return this;
        }

        public Builder status(TransactionStatus status) {
            this.status = status;
            return this;
        }

        public Builder createdBy(String createdBy) {
            this.createdBy = createdBy;
            return this;
        }

        public Builder createdAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public Builder confirmedBy(String confirmedBy) {
            this.confirmedBy = confirmedBy;
            return this;
        }

        public Builder confirmedAt(LocalDateTime confirmedAt) {
            this.confirmedAt = confirmedAt;
            return this;
        }

        public Builder proofId(Long proofId) {
            this.proofId = proofId;
            return this;
        }

        public Builder note(String note) {
            this.note = note;
            return this;
        }

        public Transaction build() {
            Transaction transaction = new Transaction();
            transaction.id = this.id;
            transaction.contactId = this.contactId;
            transaction.amount = this.amount;
            transaction.type = this.type;
            transaction.status = this.status != null ? this.status : TransactionStatus.CONFIRMED;
            transaction.createdBy = this.createdBy;
            transaction.createdAt = this.createdAt != null ? this.createdAt : LocalDateTime.now();
            transaction.confirmedBy = this.confirmedBy;
            transaction.confirmedAt = this.confirmedAt;
            transaction.proofId = this.proofId;
            transaction.note = this.note;
            return transaction;
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        Transaction that = (Transaction) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Transaction{" +
                "id=" + id +
                ", contactId=" + contactId +
                ", amount=" + amount +
                ", type=" + type +
                ", status=" + status +
                ", createdBy='" + createdBy + '\'' +
                ", createdAt=" + createdAt +
                ", confirmedBy='" + confirmedBy + '\'' +
                ", confirmedAt=" + confirmedAt +
                ", proofId=" + proofId +
                ", note='" + note + '\'' +
                '}';
    }
}
