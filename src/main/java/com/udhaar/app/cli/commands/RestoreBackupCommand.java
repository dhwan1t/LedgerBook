package com.udhaar.app.cli.commands;

import com.udhaar.persistence.DatabaseManager;
import com.udhaar.service.BackupService;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

import java.io.File;
import java.util.Scanner;

/**
 * Command to restore from backup.
 */
@Command(name = "restore-backup", description = "Restore data from a backup ZIP file")
public class RestoreBackupCommand implements Runnable {

    @Option(names = { "-i", "--input" }, required = true, description = "Input backup ZIP file path")
    private String inputPath;

    @Option(names = { "--by" }, description = "Performed by (default: admin)", defaultValue = "admin")
    private String performedBy;

    @Option(names = { "-y", "--yes" }, description = "Skip confirmation prompt", defaultValue = "false")
    private boolean skipConfirmation;

    @Override
    public void run() {
        try {
            File backupFile = new File(inputPath);
            if (!backupFile.exists()) {
                System.err.println("✗ Backup file not found: " + inputPath);
                return;
            }

            // Confirmation prompt
            if (!skipConfirmation) {
                System.out.println("⚠ WARNING: This will replace all existing data!");
                System.out.println("  A backup of the current state will be created first.");
                System.out.print("\nDo you want to continue? (yes/no): ");

                Scanner scanner = new Scanner(System.in);
                String response = scanner.nextLine().trim().toLowerCase();

                if (!response.equals("yes") && !response.equals("y")) {
                    System.out.println("Restore cancelled.");
                    return;
                }
            }

            DatabaseManager dbManager = DatabaseManager.getInstance();
            BackupService backupService = new BackupService(dbManager);

            backupService.restoreBackup(backupFile, performedBy);

            System.out.println("\n✓ Backup restored successfully!");

        } catch (Exception e) {
            System.err.println("✗ Failed to restore backup: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
