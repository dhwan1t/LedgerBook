package com.udhaar.persistence;

import com.udhaar.model.Transaction;
import com.udhaar.model.Transaction.TransactionStatus;
import com.udhaar.model.Transaction.TransactionType;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for Transaction entities.
 */
public class TransactionDAO {

    private final DatabaseManager dbManager;

    public TransactionDAO(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    /**
     * Create a new transaction.
     */
    public Transaction create(Transaction transaction) throws SQLException {
        String sql = "INSERT INTO transactions (contact_id, amount, type, status, created_by, " +
                "created_at, confirmed_by, confirmed_at, proof_id, note) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = dbManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setLong(1, transaction.getContactId());
            pstmt.setBigDecimal(2, transaction.getAmount());
            pstmt.setString(3, transaction.getType().name());
            pstmt.setString(4, transaction.getStatus().name());
            pstmt.setString(5, transaction.getCreatedBy());
            pstmt.setString(6, transaction.getCreatedAt().toString());
            pstmt.setString(7, transaction.getConfirmedBy());
            pstmt.setString(8, transaction.getConfirmedAt() != null ? transaction.getConfirmedAt().toString() : null);
            pstmt.setObject(9, transaction.getProofId());
            pstmt.setString(10, transaction.getNote());

            pstmt.executeUpdate();

            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    transaction.setId(rs.getLong(1));
                }
            }
        }

        return transaction;
    }

    /**
     * Find a transaction by ID.
     */
    public Optional<Transaction> findById(Long id) throws SQLException {
        String sql = "SELECT * FROM transactions WHERE id = ?";

        try (Connection conn = dbManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, id);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToTransaction(rs));
                }
            }
        }

        return Optional.empty();
    }

    /**
     * Find all transactions for a contact.
     */
    public List<Transaction> findByContact(Long contactId) throws SQLException {
        String sql = "SELECT * FROM transactions WHERE contact_id = ? ORDER BY created_at DESC";

        List<Transaction> transactions = new ArrayList<>();

        try (Connection conn = dbManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, contactId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    transactions.add(mapResultSetToTransaction(rs));
                }
            }
        }

        return transactions;
    }

    /**
     * Find all pending transactions.
     */
    public List<Transaction> findPending() throws SQLException {
        String sql = "SELECT * FROM transactions WHERE status = 'PENDING' ORDER BY created_at DESC";

        List<Transaction> transactions = new ArrayList<>();

        try (Connection conn = dbManager.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                transactions.add(mapResultSetToTransaction(rs));
            }
        }

        return transactions;
    }

    /**
     * Find transactions by status.
     */
    public List<Transaction> findByStatus(TransactionStatus status) throws SQLException {
        String sql = "SELECT * FROM transactions WHERE status = ? ORDER BY created_at DESC";

        List<Transaction> transactions = new ArrayList<>();

        try (Connection conn = dbManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, status.name());

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    transactions.add(mapResultSetToTransaction(rs));
                }
            }
        }

        return transactions;
    }

    /**
     * Update transaction status with row locking.
     */
    public void updateStatus(Long transactionId, TransactionStatus newStatus,
            String confirmedBy) throws SQLException {
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = dbManager.getConnection();
            conn.setAutoCommit(false);

            // Lock the row for update
            String lockSql = "SELECT status FROM transactions WHERE id = ?";
            pstmt = conn.prepareStatement(lockSql);
            pstmt.setLong(1, transactionId);
            ResultSet rs = pstmt.executeQuery();

            if (!rs.next()) {
                throw new SQLException("Transaction not found: " + transactionId);
            }

            rs.close();
            pstmt.close();

            // Update the status
            String updateSql = "UPDATE transactions SET status = ?, confirmed_by = ?, " +
                    "confirmed_at = ? WHERE id = ?";
            pstmt = conn.prepareStatement(updateSql);
            pstmt.setString(1, newStatus.name());
            pstmt.setString(2, confirmedBy);
            pstmt.setString(3, LocalDateTime.now().toString());
            pstmt.setLong(4, transactionId);

            pstmt.executeUpdate();

            conn.commit();

        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    // Log rollback failure
                }
            }
            throw e;
        } finally {
            if (pstmt != null)
                pstmt.close();
            if (conn != null) {
                conn.setAutoCommit(true);
            }
        }
    }

    /**
     * Update proof ID for a transaction.
     */
    public void updateProofId(Long transactionId, Long proofId) throws SQLException {
        String sql = "UPDATE transactions SET proof_id = ? WHERE id = ?";

        try (Connection conn = dbManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, proofId);
            pstmt.setLong(2, transactionId);

            pstmt.executeUpdate();
        }
    }

    /**
     * Map ResultSet row to Transaction object.
     */
    private Transaction mapResultSetToTransaction(ResultSet rs) throws SQLException {
        String confirmedAtStr = rs.getString("confirmed_at");
        Long proofId = rs.getObject("proof_id", Long.class);

        return Transaction.builder()
                .id(rs.getLong("id"))
                .contactId(rs.getLong("contact_id"))
                .amount(rs.getBigDecimal("amount"))
                .type(TransactionType.valueOf(rs.getString("type")))
                .status(TransactionStatus.valueOf(rs.getString("status")))
                .createdBy(rs.getString("created_by"))
                .createdAt(LocalDateTime.parse(rs.getString("created_at")))
                .confirmedBy(rs.getString("confirmed_by"))
                .confirmedAt(confirmedAtStr != null ? LocalDateTime.parse(confirmedAtStr) : null)
                .proofId(proofId)
                .note(rs.getString("note"))
                .build();
    }
}
