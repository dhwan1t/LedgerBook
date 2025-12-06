package com.udhaar.app.cli.commands;

import com.udhaar.model.Proof;
import com.udhaar.persistence.DatabaseManager;
import com.udhaar.service.ContactService;
import com.udhaar.service.ProofService;
import com.udhaar.service.TransactionService;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

import java.io.File;

/**
 * Command to attach proof to a transaction.
 */
@Command(name = "attach-proof", description = "Attach photo proof to a transaction")
public class AttachProofCommand implements Runnable {

    @Option(names = { "-t", "--transaction-id" }, required = true, description = "Transaction ID")
    private Long transactionId;

    @Option(names = { "-i", "--image" }, required = true, description = "Path to proof image")
    private String imagePath;

    @Option(names = { "--by" }, description = "Uploaded by (default: customer)", defaultValue = "customer")
    private String uploadedBy;

    @Override
    public void run() {
        try {
            DatabaseManager dbManager = DatabaseManager.getInstance();
            ContactService contactService = new ContactService(dbManager);
            ProofService proofService = new ProofService(dbManager);
            TransactionService transactionService = new TransactionService(dbManager, contactService);

            // Validate image file
            File imageFile = new File(imagePath);
            if (!imageFile.exists()) {
                System.err.println("✗ Image file not found: " + imagePath);
                return;
            }

            // Create proof
            Proof proof = proofService.createProof(imageFile, uploadedBy);

            // Attach to transaction
            transactionService.attachProof(transactionId, proof.getId(), uploadedBy);

            System.out.println("✓ Proof attached successfully!");
            System.out.println("  Proof ID: " + proof.getId());
            System.out.println("  Transaction ID: " + transactionId);
            System.out.println("  Image saved to: " + proof.getImagePath());
            System.out.println("  Transaction status set to: PENDING");
            System.out.println("\nℹ Transaction requires confirmation. Use 'confirm' command to approve.");

        } catch (Exception e) {
            System.err.println("✗ Failed to attach proof: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
