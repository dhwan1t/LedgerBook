package com.udhaar.persistence;

import com.udhaar.model.AuditLog;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for AuditLog entities.
 */
public class AuditLogDAO {

    private final DatabaseManager dbManager;

    public AuditLogDAO(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    /**
     * Create a new audit log entry.
     */
    public AuditLog create(AuditLog auditLog) throws SQLException {
        String sql = "INSERT INTO audit_logs (action, entity_type, entity_id, performed_by, timestamp, details) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = dbManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, auditLog.getAction());
            pstmt.setString(2, auditLog.getEntityType());
            pstmt.setLong(3, auditLog.getEntityId());
            pstmt.setString(4, auditLog.getPerformedBy());
            pstmt.setString(5, auditLog.getTimestamp().toString());
            pstmt.setString(6, auditLog.getDetails());

            pstmt.executeUpdate();

            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    auditLog.setId(rs.getLong(1));
                }
            }
        }

        return auditLog;
    }

    /**
     * Find audit logs by entity.
     */
    public List<AuditLog> findByEntity(String entityType, Long entityId) throws SQLException {
        String sql = "SELECT * FROM audit_logs WHERE entity_type = ? AND entity_id = ? " +
                "ORDER BY timestamp DESC";

        List<AuditLog> logs = new ArrayList<>();

        try (Connection conn = dbManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, entityType);
            pstmt.setLong(2, entityId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    logs.add(mapResultSetToAuditLog(rs));
                }
            }
        }

        return logs;
    }

    /**
     * Find audit logs by action.
     */
    public List<AuditLog> findByAction(String action) throws SQLException {
        String sql = "SELECT * FROM audit_logs WHERE action = ? ORDER BY timestamp DESC";

        List<AuditLog> logs = new ArrayList<>();

        try (Connection conn = dbManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, action);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    logs.add(mapResultSetToAuditLog(rs));
                }
            }
        }

        return logs;
    }

    /**
     * Find audit logs within a time range.
     */
    public List<AuditLog> findByTimeRange(LocalDateTime start, LocalDateTime end) throws SQLException {
        String sql = "SELECT * FROM audit_logs WHERE timestamp BETWEEN ? AND ? " +
                "ORDER BY timestamp DESC";

        List<AuditLog> logs = new ArrayList<>();

        try (Connection conn = dbManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, start.toString());
            pstmt.setString(2, end.toString());

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    logs.add(mapResultSetToAuditLog(rs));
                }
            }
        }

        return logs;
    }

    /**
     * Find recent audit logs.
     */
    public List<AuditLog> findRecent(int limit) throws SQLException {
        String sql = "SELECT * FROM audit_logs ORDER BY timestamp DESC LIMIT ?";

        List<AuditLog> logs = new ArrayList<>();

        try (Connection conn = dbManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, limit);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    logs.add(mapResultSetToAuditLog(rs));
                }
            }
        }

        return logs;
    }

    /**
     * Map ResultSet row to AuditLog object.
     */
    private AuditLog mapResultSetToAuditLog(ResultSet rs) throws SQLException {
        return AuditLog.builder()
                .id(rs.getLong("id"))
                .action(rs.getString("action"))
                .entityType(rs.getString("entity_type"))
                .entityId(rs.getLong("entity_id"))
                .performedBy(rs.getString("performed_by"))
                .timestamp(LocalDateTime.parse(rs.getString("timestamp")))
                .details(rs.getString("details"))
                .build();
    }
}
