package com.udhaar.app.cli.commands;

import com.udhaar.model.Contact;
import com.udhaar.persistence.DatabaseManager;
import com.udhaar.service.ContactService;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

import java.io.File;

/**
 * Command to add a new contact.
 */
@Command(name = "add-contact", description = "Add a new contact to the ledger")
public class AddContactCommand implements Runnable {

    @Option(names = { "-n", "--name" }, required = true, description = "Contact name")
    private String name;

    @Option(names = { "-p", "--phone" }, description = "Contact phone number")
    private String phone;

    @Option(names = { "--photo" }, description = "Path to contact photo")
    private String photoPath;

    @Option(names = { "--by" }, description = "Created by (default: shopkeeper)", defaultValue = "shopkeeper")
    private String createdBy;

    @Override
    public void run() {
        try {
            DatabaseManager dbManager = DatabaseManager.getInstance();
            ContactService contactService = new ContactService(dbManager);

            File photoFile = null;
            if (photoPath != null && !photoPath.isEmpty()) {
                photoFile = new File(photoPath);
                if (!photoFile.exists()) {
                    System.err.println("✗ Photo file not found: " + photoPath);
                    return;
                }
            }

            Contact contact = contactService.createContact(name, phone, photoFile, createdBy);

            System.out.println("✓ Contact created successfully!");
            System.out.println("  ID: " + contact.getId());
            System.out.println("  Name: " + contact.getName());
            System.out.println("  Phone: " + (contact.getPhone() != null ? contact.getPhone() : "N/A"));
            System.out.println("  Balance: ₹" + contact.getBalance());

        } catch (Exception e) {
            System.err.println("✗ Failed to create contact: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
