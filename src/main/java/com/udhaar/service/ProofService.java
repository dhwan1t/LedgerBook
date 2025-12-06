package com.udhaar.service;

import com.udhaar.model.AuditLog;
import com.udhaar.model.Proof;
import com.udhaar.persistence.AuditLogDAO;
import com.udhaar.persistence.DatabaseManager;
import com.udhaar.persistence.ProofDAO;
import com.udhaar.service.ocr.OCRService;
import com.udhaar.service.ocr.OcrStub;
import com.udhaar.util.FileUtils;
import com.udhaar.util.ImageUtils;

import java.io.File;
import java.sql.SQLException;
import java.util.UUID;

/**
 * Service for managing proof images.
 */
public class ProofService {

    private final ProofDAO proofDAO;
    private final AuditLogDAO auditLogDAO;
    private final OCRService ocrService;
    private static final String PROOFS_DIR = "data/proofs";

    public ProofService(DatabaseManager dbManager) {
        this(dbManager, new OcrStub());
    }

    public ProofService(DatabaseManager dbManager, OCRService ocrService) {
        this.proofDAO = new ProofDAO(dbManager);
        this.auditLogDAO = new AuditLogDAO(dbManager);
        this.ocrService = ocrService;
    }

    /**
     * Save proof image and create proof record.
     */
    public Proof createProof(File imageFile, String uploadedBy) throws SQLException {
        try {
            // Validate image
            if (!FileUtils.isValidImageFile(imageFile)) {
                throw new SQLException("Invalid image file: " + imageFile.getName());
            }

            if (!ImageUtils.isValidImage(imageFile)) {
                throw new SQLException("Corrupt or invalid image file");
            }

            // Create proofs directory
            File proofsDir = new File(PROOFS_DIR);
            FileUtils.ensureDirectoryExists(proofsDir);

            // Generate unique filename
            String extension = FileUtils.getFileExtension(imageFile);
            String newFileName = UUID.randomUUID().toString() + "." + extension;

            // Copy image to proofs directory
            File savedImage = FileUtils.copyFileWithName(imageFile, proofsDir, newFileName);

            // Create proof record
            Proof proof = Proof.builder()
                    .imagePath(savedImage.getAbsolutePath())
                    .uploadedBy(uploadedBy)
                    .build();

            proof = proofDAO.create(proof);

            // Try OCR extraction (non-blocking)
            try {
                String ocrText = ocrService.extractText(savedImage);
                if (ocrText != null && !ocrText.trim().isEmpty()) {
                    proofDAO.updateOcrText(proof.getId(), ocrText);
                    proof.setOcrText(ocrText);
                }
            } catch (Exception e) {
                // OCR failure is non-critical
                System.err.println("OCR extraction failed: " + e.getMessage());
            }

            // Audit log
            auditLogDAO.create(AuditLog.builder()
                    .action("CREATE_PROOF")
                    .entityType("PROOF")
                    .entityId(proof.getId())
                    .performedBy(uploadedBy)
                    .details(String.format("Uploaded proof image: %s", newFileName))
                    .build());

            return proof;

        } catch (Exception e) {
            throw new SQLException("Failed to create proof", e);
        }
    }

    /**
     * Get proof by ID.
     */
    public Proof getProof(Long id) throws SQLException {
        return proofDAO.findById(id)
                .orElseThrow(() -> new SQLException("Proof not found: " + id));
    }

    /**
     * Attach proof to transaction.
     */
    public void attachProofToTransaction(Long proofId, Long transactionId) throws SQLException {
        proofDAO.linkToTransaction(proofId, transactionId);

        // Audit log
        auditLogDAO.create(AuditLog.builder()
                .action("LINK_PROOF_TO_TRANSACTION")
                .entityType("PROOF")
                .entityId(proofId)
                .performedBy("system")
                .details(String.format("Linked to transaction %d", transactionId))
                .build());
    }

    /**
     * Delete proof and its image file.
     */
    public void deleteProof(Long proofId, String deletedBy) throws SQLException {
        Proof proof = getProof(proofId);

        // Delete image file
        File imageFile = new File(proof.getImagePath());
        FileUtils.deleteFile(imageFile);

        // Delete database record
        proofDAO.delete(proofId);

        // Audit log
        auditLogDAO.create(AuditLog.builder()
                .action("DELETE_PROOF")
                .entityType("PROOF")
                .entityId(proofId)
                .performedBy(deletedBy)
                .details("Deleted proof and image file")
                .build());
    }
}
