package com.udhaar.app.cli.commands;

import com.udhaar.persistence.DatabaseManager;
import com.udhaar.service.BackupService;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

import java.io.File;

/**
 * Command to export backup.
 */
@Command(name = "export-backup", description = "Export backup of all data as ZIP file")
public class ExportBackupCommand implements Runnable {

    @Option(names = { "-o",
            "--output" }, description = "Output ZIP file path (default: backups/udhaar_backup_<timestamp>.zip)")
    private String outputPath;

    @Option(names = { "--by" }, description = "Performed by (default: admin)", defaultValue = "admin")
    private String performedBy;

    @Override
    public void run() {
        try {
            DatabaseManager dbManager = DatabaseManager.getInstance();
            BackupService backupService = new BackupService(dbManager);

            System.out.println("Creating backup...");
            File backupFile = backupService.exportBackup(outputPath, performedBy);

            System.out.println("\n✓ Backup exported successfully!");
            System.out.println("  File: " + backupFile.getAbsolutePath());
            System.out.println("  Size: " + (backupFile.length() / 1024) + " KB");

        } catch (Exception e) {
            System.err.println("✗ Failed to export backup: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
