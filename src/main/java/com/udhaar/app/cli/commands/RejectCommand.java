package com.udhaar.app.cli.commands;

import com.udhaar.persistence.DatabaseManager;
import com.udhaar.service.ContactService;
import com.udhaar.service.TransactionService;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

/**
 * Command to reject a pending transaction.
 */
@Command(name = "reject", description = "Reject a pending transaction")
public class RejectCommand implements Runnable {

    @Option(names = { "-t", "--transaction-id" }, required = true, description = "Transaction ID to reject")
    private Long transactionId;

    @Option(names = { "--by" }, description = "Rejected by (default: shopkeeper)", defaultValue = "shopkeeper")
    private String rejectedBy;

    @Override
    public void run() {
        try {
            DatabaseManager dbManager = DatabaseManager.getInstance();
            ContactService contactService = new ContactService(dbManager);
            TransactionService transactionService = new TransactionService(dbManager, contactService);

            transactionService.rejectTransaction(transactionId, rejectedBy);

            System.out.println("✓ Transaction rejected successfully!");
            System.out.println("  Transaction ID: " + transactionId);
            System.out.println("  Rejected by: " + rejectedBy);
            System.out.println("  Contact balance was NOT updated.");

        } catch (Exception e) {
            System.err.println("✗ Failed to reject transaction: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
