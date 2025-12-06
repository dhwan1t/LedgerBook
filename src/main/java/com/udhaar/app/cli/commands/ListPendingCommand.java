package com.udhaar.app.cli.commands;

import com.udhaar.model.Contact;
import com.udhaar.model.Transaction;
import com.udhaar.persistence.ContactDAO;
import com.udhaar.persistence.DatabaseManager;
import com.udhaar.service.ContactService;
import com.udhaar.service.TransactionService;
import picocli.CommandLine.Command;

import java.util.List;

/**
 * Command to list pending transactions.
 */
@Command(name = "list-pending", description = "List all pending transactions awaiting confirmation")
public class ListPendingCommand implements Runnable {

    @Override
    public void run() {
        try {
            DatabaseManager dbManager = DatabaseManager.getInstance();
            ContactService contactService = new ContactService(dbManager);
            TransactionService transactionService = new TransactionService(dbManager, contactService);
            ContactDAO contactDAO = new ContactDAO(dbManager);

            List<Transaction> pendingTransactions = transactionService.listPendingTransactions();

            if (pendingTransactions.isEmpty()) {
                System.out.println("No pending transactions.");
                return;
            }

            System.out.println("\n" + "=".repeat(100));
            System.out.println("PENDING TRANSACTIONS");
            System.out.println("=".repeat(100));
            System.out.printf("%-5s %-20s %-10s %-12s %-15s %-20s%n",
                    "ID", "Contact", "Type", "Amount", "Created By", "Created At");
            System.out.println("-".repeat(100));

            for (Transaction transaction : pendingTransactions) {
                Contact contact = contactDAO.findById(transaction.getContactId()).orElse(null);
                String contactName = contact != null ? contact.getName() : "Unknown";

                System.out.printf("%-5d %-20s %-10s ₹%-11.2f %-15s %-20s%n",
                        transaction.getId(),
                        truncate(contactName, 20),
                        transaction.getType(),
                        transaction.getAmount(),
                        truncate(transaction.getCreatedBy(), 15),
                        transaction.getCreatedAt().toString().substring(0, 19));

                if (transaction.getNote() != null && !transaction.getNote().isEmpty()) {
                    System.out.println("      Note: " + transaction.getNote());
                }
                if (transaction.hasProof()) {
                    System.out.println("      Proof ID: " + transaction.getProofId());
                }
            }

            System.out.println("=".repeat(100));
            System.out.println("Total pending: " + pendingTransactions.size());
            System.out.println(
                    "\nℹ Use 'confirm --transaction-id <ID>' to approve or 'reject --transaction-id <ID>' to reject");

        } catch (Exception e) {
            System.err.println("✗ Failed to list pending transactions: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private String truncate(String str, int maxLength) {
        if (str == null)
            return "N/A";
        if (str.length() <= maxLength) {
            return str;
        }
        return str.substring(0, maxLength - 3) + "...";
    }
}
