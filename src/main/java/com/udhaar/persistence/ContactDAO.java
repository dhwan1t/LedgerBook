package com.udhaar.persistence;

import com.udhaar.model.Contact;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for Contact entities.
 */
public class ContactDAO {

    private final DatabaseManager dbManager;

    public ContactDAO(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    /**
     * Create a new contact.
     */
    public Contact create(Contact contact) throws SQLException {
        String sql = "INSERT INTO contacts (name, phone, photo_path, balance, is_archived, created_at, updated_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = dbManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, contact.getName());
            pstmt.setString(2, contact.getPhone());
            pstmt.setString(3, contact.getPhotoPath());
            pstmt.setBigDecimal(4, contact.getBalance());
            pstmt.setInt(5, contact.isArchived() ? 1 : 0);
            pstmt.setString(6, contact.getCreatedAt().toString());
            pstmt.setString(7, contact.getUpdatedAt().toString());

            pstmt.executeUpdate();

            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    contact.setId(rs.getLong(1));
                }
            }
        }

        return contact;
    }

    /**
     * Find a contact by ID.
     */
    public Optional<Contact> findById(Long id) throws SQLException {
        String sql = "SELECT * FROM contacts WHERE id = ?";

        try (Connection conn = dbManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, id);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToContact(rs));
                }
            }
        }

        return Optional.empty();
    }

    /**
     * Find all contacts (optionally excluding archived).
     */
    public List<Contact> findAll(boolean includeArchived) throws SQLException {
        String sql = includeArchived
                ? "SELECT * FROM contacts ORDER BY name"
                : "SELECT * FROM contacts WHERE is_archived = 0 ORDER BY name";

        List<Contact> contacts = new ArrayList<>();

        try (Connection conn = dbManager.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                contacts.add(mapResultSetToContact(rs));
            }
        }

        return contacts;
    }

    /**
     * Update an existing contact.
     */
    public void update(Contact contact) throws SQLException {
        String sql = "UPDATE contacts SET name = ?, phone = ?, photo_path = ?, " +
                "balance = ?, is_archived = ?, updated_at = ? WHERE id = ?";

        try (Connection conn = dbManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, contact.getName());
            pstmt.setString(2, contact.getPhone());
            pstmt.setString(3, contact.getPhotoPath());
            pstmt.setBigDecimal(4, contact.getBalance());
            pstmt.setInt(5, contact.isArchived() ? 1 : 0);
            pstmt.setString(6, LocalDateTime.now().toString());
            pstmt.setLong(7, contact.getId());

            pstmt.executeUpdate();
        }
    }

    /**
     * Archive a contact (soft delete).
     */
    public void archive(Long id) throws SQLException {
        String sql = "UPDATE contacts SET is_archived = 1, updated_at = ? WHERE id = ?";

        try (Connection conn = dbManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, LocalDateTime.now().toString());
            pstmt.setLong(2, id);

            pstmt.executeUpdate();
        }
    }

    /**
     * Update contact balance.
     */
    public void updateBalance(Long contactId, BigDecimal newBalance) throws SQLException {
        String sql = "UPDATE contacts SET balance = ?, updated_at = ? WHERE id = ?";

        try (Connection conn = dbManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setBigDecimal(1, newBalance);
            pstmt.setString(2, LocalDateTime.now().toString());
            pstmt.setLong(3, contactId);

            pstmt.executeUpdate();
        }
    }

    /**
     * Map ResultSet row to Contact object.
     */
    private Contact mapResultSetToContact(ResultSet rs) throws SQLException {
        return Contact.builder()
                .id(rs.getLong("id"))
                .name(rs.getString("name"))
                .phone(rs.getString("phone"))
                .photoPath(rs.getString("photo_path"))
                .balance(rs.getBigDecimal("balance"))
                .isArchived(rs.getInt("is_archived") == 1)
                .createdAt(LocalDateTime.parse(rs.getString("created_at")))
                .updatedAt(LocalDateTime.parse(rs.getString("updated_at")))
                .build();
    }
}
