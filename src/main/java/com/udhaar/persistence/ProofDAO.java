package com.udhaar.persistence;

import com.udhaar.model.Proof;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for Proof entities.
 */
public class ProofDAO {

    private final DatabaseManager dbManager;

    public ProofDAO(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    /**
     * Create a new proof record.
     */
    public Proof create(Proof proof) throws SQLException {
        String sql = "INSERT INTO proofs (transaction_id, image_path, uploaded_by, uploaded_at, ocr_text) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = dbManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setObject(1, proof.getTransactionId());
            pstmt.setString(2, proof.getImagePath());
            pstmt.setString(3, proof.getUploadedBy());
            pstmt.setString(4, proof.getUploadedAt().toString());
            pstmt.setString(5, proof.getOcrText());

            pstmt.executeUpdate();

            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    proof.setId(rs.getLong(1));
                }
            }
        }

        return proof;
    }

    /**
     * Find a proof by ID.
     */
    public Optional<Proof> findById(Long id) throws SQLException {
        String sql = "SELECT * FROM proofs WHERE id = ?";

        try (Connection conn = dbManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, id);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToProof(rs));
                }
            }
        }

        return Optional.empty();
    }

    /**
     * Find proof by transaction ID.
     */
    public Optional<Proof> findByTransactionId(Long transactionId) throws SQLException {
        String sql = "SELECT * FROM proofs WHERE transaction_id = ?";

        try (Connection conn = dbManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, transactionId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToProof(rs));
                }
            }
        }

        return Optional.empty();
    }

    /**
     * Find all proofs.
     */
    public List<Proof> findAll() throws SQLException {
        String sql = "SELECT * FROM proofs ORDER BY uploaded_at DESC";

        List<Proof> proofs = new ArrayList<>();

        try (Connection conn = dbManager.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                proofs.add(mapResultSetToProof(rs));
            }
        }

        return proofs;
    }

    /**
     * Update OCR text for a proof.
     */
    public void updateOcrText(Long proofId, String ocrText) throws SQLException {
        String sql = "UPDATE proofs SET ocr_text = ? WHERE id = ?";

        try (Connection conn = dbManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, ocrText);
            pstmt.setLong(2, proofId);

            pstmt.executeUpdate();
        }
    }

    /**
     * Link proof to transaction.
     */
    public void linkToTransaction(Long proofId, Long transactionId) throws SQLException {
        String sql = "UPDATE proofs SET transaction_id = ? WHERE id = ?";

        try (Connection conn = dbManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, transactionId);
            pstmt.setLong(2, proofId);

            pstmt.executeUpdate();
        }
    }

    /**
     * Delete a proof record.
     */
    public void delete(Long id) throws SQLException {
        String sql = "DELETE FROM proofs WHERE id = ?";

        try (Connection conn = dbManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, id);
            pstmt.executeUpdate();
        }
    }

    /**
     * Map ResultSet row to Proof object.
     */
    private Proof mapResultSetToProof(ResultSet rs) throws SQLException {
        Long transactionId = rs.getObject("transaction_id", Long.class);

        return Proof.builder()
                .id(rs.getLong("id"))
                .transactionId(transactionId)
                .imagePath(rs.getString("image_path"))
                .uploadedBy(rs.getString("uploaded_by"))
                .uploadedAt(LocalDateTime.parse(rs.getString("uploaded_at")))
                .ocrText(rs.getString("ocr_text"))
                .build();
    }
}
