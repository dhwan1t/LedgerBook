package com.udhaar.app.cli.commands;

import com.udhaar.persistence.DatabaseManager;
import com.udhaar.service.ContactService;
import com.udhaar.service.TransactionService;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

/**
 * Command to confirm a pending transaction.
 */
@Command(name = "confirm", description = "Confirm a pending transaction")
public class ConfirmCommand implements Runnable {

    @Option(names = { "-t", "--transaction-id" }, required = true, description = "Transaction ID to confirm")
    private Long transactionId;

    @Option(names = { "--by" }, description = "Confirmed by (default: shopkeeper)", defaultValue = "shopkeeper")
    private String confirmedBy;

    @Override
    public void run() {
        try {
            DatabaseManager dbManager = DatabaseManager.getInstance();
            ContactService contactService = new ContactService(dbManager);
            TransactionService transactionService = new TransactionService(dbManager, contactService);

            transactionService.confirmTransaction(transactionId, confirmedBy);

            System.out.println("✓ Transaction confirmed successfully!");
            System.out.println("  Transaction ID: " + transactionId);
            System.out.println("  Confirmed by: " + confirmedBy);
            System.out.println("  Contact balance has been updated.");

        } catch (Exception e) {
            System.err.println("✗ Failed to confirm transaction: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
