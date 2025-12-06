package com.udhaar.app.cli.commands;

import com.udhaar.model.Contact;
import com.udhaar.persistence.DatabaseManager;
import com.udhaar.service.ContactService;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

import java.util.List;

/**
 * Command to list all contacts.
 */
@Command(name = "list-contacts", description = "List all contacts in the ledger")
public class ListContactsCommand implements Runnable {

    @Option(names = { "--include-archived" }, description = "Include archived contacts", defaultValue = "false")
    private boolean includeArchived;

    @Override
    public void run() {
        try {
            DatabaseManager dbManager = DatabaseManager.getInstance();
            ContactService contactService = new ContactService(dbManager);

            List<Contact> contacts = contactService.listContacts(includeArchived);

            if (contacts.isEmpty()) {
                System.out.println("No contacts found.");
                return;
            }

            System.out.println("\n" + "=".repeat(80));
            System.out.println("CONTACTS");
            System.out.println("=".repeat(80));
            System.out.printf("%-5s %-20s %-15s %-15s %-10s%n",
                    "ID", "Name", "Phone", "Balance", "Status");
            System.out.println("-".repeat(80));

            for (Contact contact : contacts) {
                String phone = contact.getPhone() != null ? contact.getPhone() : "N/A";
                String status = contact.isArchived() ? "ARCHIVED" : "ACTIVE";
                System.out.printf("%-5d %-20s %-15s ₹%-14.2f %-10s%n",
                        contact.getId(),
                        truncate(contact.getName(), 20),
                        truncate(phone, 15),
                        contact.getBalance(),
                        status);
            }

            System.out.println("=".repeat(80));
            System.out.println("Total contacts: " + contacts.size());

        } catch (Exception e) {
            System.err.println("✗ Failed to list contacts: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private String truncate(String str, int maxLength) {
        if (str.length() <= maxLength) {
            return str;
        }
        return str.substring(0, maxLength - 3) + "...";
    }
}
