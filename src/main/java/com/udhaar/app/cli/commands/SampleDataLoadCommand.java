package com.udhaar.app.cli.commands;

import com.udhaar.model.Contact;
import com.udhaar.model.Transaction;
import com.udhaar.model.Transaction.TransactionType;
import com.udhaar.persistence.DatabaseManager;
import com.udhaar.service.ContactService;
import com.udhaar.service.TransactionService;
import picocli.CommandLine.Command;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Command to load sample data for testing.
 */
@Command(name = "sample-data-load", description = "Load sample contacts and transactions for testing")
public class SampleDataLoadCommand implements Runnable {

    private static final Random random = new Random();

    @Override
    public void run() {
        try {
            DatabaseManager dbManager = DatabaseManager.getInstance();
            ContactService contactService = new ContactService(dbManager);
            TransactionService transactionService = new TransactionService(dbManager, contactService);

            System.out.println("Loading sample data...\n");

            // Create sample contacts
            List<Contact> contacts = new ArrayList<>();
            String[] names = { "Mohan Kumar", "Rita Sharma", "Suresh Patel", "Priya Singh", "Amit Verma" };
            String[] phones = { "9876543210", "9876543211", "9876543212", "9876543213", "9876543214" };

            System.out.println("Creating sample contacts...");
            for (int i = 0; i < names.length; i++) {
                Contact contact = contactService.createContact(names[i], phones[i], null, "admin");
                contacts.add(contact);
                System.out.println("  ✓ Created: " + contact.getName() + " (ID: " + contact.getId() + ")");
            }

            // Create sample transactions
            System.out.println("\nCreating sample transactions...");
            String[] notes = {
                    "Groceries purchase",
                    "Medicine from pharmacy",
                    "School supplies",
                    "Monthly payment",
                    "Partial payment",
                    "Vegetables and fruits",
                    "Dairy products",
                    "Stationery items",
                    "Household items",
                    "Payment received"
            };

            int transactionCount = 0;
            for (Contact contact : contacts) {
                // Create 2 transactions per contact
                for (int i = 0; i < 2; i++) {
                    TransactionType type = random.nextBoolean() ? TransactionType.BORROW : TransactionType.DEPOSIT;
                    BigDecimal amount = BigDecimal.valueOf(100 + random.nextInt(900)); // 100-1000
                    String note = notes[transactionCount % notes.length];

                    String createdBy = type == TransactionType.BORROW ? "shopkeeper" : "customer";

                    Transaction transaction = transactionService.createTransaction(
                            contact.getId(), amount, type, note, createdBy);

                    System.out.println("  ✓ Created " + type + " transaction: ₹" + amount +
                            " for " + contact.getName() + " (ID: " + transaction.getId() + ")");
                    transactionCount++;
                }
            }

            System.out.println("\n✓ Sample data loaded successfully!");
            System.out.println("  Contacts created: " + contacts.size());
            System.out.println("  Transactions created: " + transactionCount);
            System.out.println("\nℹ Use 'list-contacts' to view all contacts");
            System.out.println("ℹ Use 'list-pending' to view pending transactions");

        } catch (Exception e) {
            System.err.println("✗ Failed to load sample data: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
