package com.udhaar.app.cli.commands;

import com.udhaar.model.Transaction;
import com.udhaar.model.Transaction.TransactionType;
import com.udhaar.persistence.DatabaseManager;
import com.udhaar.service.ContactService;
import com.udhaar.service.TransactionService;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

import java.math.BigDecimal;

/**
 * Command to add a new transaction.
 */
@Command(name = "add-transaction", description = "Add a new transaction (borrow or deposit)")
public class AddTransactionCommand implements Runnable {

    @Option(names = { "-c", "--contact-id" }, required = true, description = "Contact ID")
    private Long contactId;

    @Option(names = { "-a", "--amount" }, required = true, description = "Transaction amount")
    private BigDecimal amount;

    @Option(names = { "-t", "--type" }, required = true, description = "Transaction type: BORROW or DEPOSIT")
    private String type;

    @Option(names = { "--note" }, description = "Transaction note")
    private String note;

    @Option(names = { "--by" }, description = "Created by (default: shopkeeper)", defaultValue = "shopkeeper")
    private String createdBy;

    @Override
    public void run() {
        try {
            DatabaseManager dbManager = DatabaseManager.getInstance();
            ContactService contactService = new ContactService(dbManager);
            TransactionService transactionService = new TransactionService(dbManager, contactService);

            // Validate transaction type
            TransactionType transactionType;
            try {
                transactionType = TransactionType.valueOf(type.toUpperCase());
            } catch (IllegalArgumentException e) {
                System.err.println("✗ Invalid transaction type. Must be BORROW or DEPOSIT");
                return;
            }

            // Validate amount
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                System.err.println("✗ Amount must be greater than zero");
                return;
            }

            // Create transaction
            Transaction transaction = transactionService.createTransaction(
                    contactId, amount, transactionType, note, createdBy);

            System.out.println("✓ Transaction created successfully!");
            System.out.println("  ID: " + transaction.getId());
            System.out.println("  Contact ID: " + transaction.getContactId());
            System.out.println("  Type: " + transaction.getType());
            System.out.println("  Amount: ₹" + transaction.getAmount());
            System.out.println("  Status: " + transaction.getStatus());
            if (note != null) {
                System.out.println("  Note: " + note);
            }

        } catch (Exception e) {
            System.err.println("✗ Failed to create transaction: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
