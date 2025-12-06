package com.udhaar.service;

import com.udhaar.model.AuditLog;
import com.udhaar.persistence.AuditLogDAO;
import com.udhaar.persistence.DatabaseManager;
import com.udhaar.util.FileUtils;
import com.udhaar.util.ZipUtils;

import java.io.File;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Service for backup and restore operations.
 */
public class BackupService {

    private final DatabaseManager dbManager;
    private final AuditLogDAO auditLogDAO;
    private static final String DATA_DIR = "data";
    private static final String BACKUP_DIR = "backups";

    public BackupService(DatabaseManager dbManager) {
        this.dbManager = dbManager;
        this.auditLogDAO = new AuditLogDAO(dbManager);
    }

    /**
     * Export backup as ZIP file.
     * Includes database file, proofs, and contact photos.
     */
    public File exportBackup(String outputPath, String performedBy) throws Exception {
        try {
            // Ensure backup directory exists
            File backupDir = new File(BACKUP_DIR);
            FileUtils.ensureDirectoryExists(backupDir);

            // Generate backup filename if not provided
            File backupFile;
            if (outputPath == null || outputPath.isEmpty()) {
                String timestamp = LocalDateTime.now()
                        .format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
                backupFile = new File(backupDir, "udhaar_backup_" + timestamp + ".zip");
            } else {
                backupFile = new File(outputPath);
            }

            // Close database connection to ensure file is not locked
            dbManager.close();

            // Create ZIP of data directory
            File dataDir = new File(DATA_DIR);
            if (!dataDir.exists()) {
                throw new Exception("Data directory does not exist: " + DATA_DIR);
            }

            ZipUtils.zipDirectory(dataDir, backupFile);

            // Reopen database connection
            dbManager.getConnection();

            // Audit log
            auditLogDAO.create(AuditLog.builder()
                    .action("EXPORT_BACKUP")
                    .entityType("SYSTEM")
                    .entityId(0L)
                    .performedBy(performedBy)
                    .details(String.format("Exported backup to: %s", backupFile.getAbsolutePath()))
                    .build());

            System.out.println("Backup created successfully: " + backupFile.getAbsolutePath());
            return backupFile;

        } catch (Exception e) {
            // Ensure database connection is restored
            try {
                dbManager.getConnection();
            } catch (SQLException ex) {
                // Log but don't throw
                System.err.println("Failed to restore database connection: " + ex.getMessage());
            }
            throw new Exception("Failed to export backup", e);
        }
    }

    /**
     * Restore from backup ZIP file.
     * Creates a backup of current state before restoring.
     */
    public void restoreBackup(File backupFile, String performedBy) throws Exception {
        try {
            // Validate backup file
            if (!backupFile.exists()) {
                throw new Exception("Backup file does not exist: " + backupFile);
            }

            if (!ZipUtils.isValidZipFile(backupFile)) {
                throw new Exception("Invalid ZIP file: " + backupFile);
            }

            // Create backup of current state first
            System.out.println("Creating backup of current state before restore...");
            String timestamp = LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            File preRestoreBackup = new File(BACKUP_DIR,
                    "pre_restore_backup_" + timestamp + ".zip");

            File dataDir = new File(DATA_DIR);
            if (dataDir.exists()) {
                dbManager.close();
                ZipUtils.zipDirectory(dataDir, preRestoreBackup);
                System.out.println("Current state backed up to: " + preRestoreBackup.getAbsolutePath());
            }

            // Delete existing data directory
            if (dataDir.exists()) {
                System.out.println("Removing existing data directory...");
                FileUtils.deleteDirectory(dataDir);
            }

            // Extract backup
            System.out.println("Restoring from backup...");
            File parentDir = dataDir.getParentFile();
            if (parentDir == null) {
                parentDir = new File(".");
            }

            ZipUtils.unzip(backupFile, parentDir);

            // Reinitialize database connection
            DatabaseManager.resetInstance();
            DatabaseManager newDbManager = DatabaseManager.getInstance();
            newDbManager.getConnection();

            // Audit log
            AuditLogDAO newAuditLogDAO = new AuditLogDAO(newDbManager);
            newAuditLogDAO.create(AuditLog.builder()
                    .action("RESTORE_BACKUP")
                    .entityType("SYSTEM")
                    .entityId(0L)
                    .performedBy(performedBy)
                    .details(String.format("Restored from backup: %s", backupFile.getName()))
                    .build());

            System.out.println("Backup restored successfully!");
            System.out.println("Previous state saved to: " + preRestoreBackup.getAbsolutePath());

        } catch (Exception e) {
            throw new Exception("Failed to restore backup", e);
        }
    }

    /**
     * List available backups.
     */
    public File[] listBackups() {
        File backupDir = new File(BACKUP_DIR);
        if (!backupDir.exists()) {
            return new File[0];
        }

        File[] backups = backupDir.listFiles((dir, name) -> name.toLowerCase().endsWith(".zip"));

        return backups != null ? backups : new File[0];
    }
}
