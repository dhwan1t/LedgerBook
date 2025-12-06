package com.udhaar.app.cli.commands;

import com.udhaar.persistence.DatabaseManager;
import picocli.CommandLine.Command;

/**
 * Command to initialize the database.
 */
@Command(name = "init-db", description = "Initialize the database schema")
public class InitDbCommand implements Runnable {

    @Override
    public void run() {
        try {
            DatabaseManager dbManager = DatabaseManager.getInstance();
            dbManager.initializeSchema();
            System.out.println("✓ Database initialized successfully!");

        } catch (Exception e) {
            System.err.println("✗ Failed to initialize database: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
