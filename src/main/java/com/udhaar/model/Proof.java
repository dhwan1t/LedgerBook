package com.udhaar.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Represents photo proof for a transaction.
 * Proof images are stored in the file system and referenced by path.
 */
public class Proof {

    private Long id;
    private Long transactionId;
    private String imagePath;
    private String uploadedBy;
    private LocalDateTime uploadedAt;
    private String ocrText; // Optional OCR extracted text

    // Constructors
    public Proof() {
        this.uploadedAt = LocalDateTime.now();
    }

    public Proof(Long id, Long transactionId, String imagePath,
            String uploadedBy, LocalDateTime uploadedAt, String ocrText) {
        this.id = id;
        this.transactionId = transactionId;
        this.imagePath = imagePath;
        this.uploadedBy = uploadedBy;
        this.uploadedAt = uploadedAt;
        this.ocrText = ocrText;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(Long transactionId) {
        this.transactionId = transactionId;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public String getUploadedBy() {
        return uploadedBy;
    }

    public void setUploadedBy(String uploadedBy) {
        this.uploadedBy = uploadedBy;
    }

    public LocalDateTime getUploadedAt() {
        return uploadedAt;
    }

    public void setUploadedAt(LocalDateTime uploadedAt) {
        this.uploadedAt = uploadedAt;
    }

    public String getOcrText() {
        return ocrText;
    }

    public void setOcrText(String ocrText) {
        this.ocrText = ocrText;
    }

    // Helper methods
    public boolean hasOcrText() {
        return ocrText != null && !ocrText.trim().isEmpty();
    }

    // Builder pattern
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private Long transactionId;
        private String imagePath;
        private String uploadedBy;
        private LocalDateTime uploadedAt;
        private String ocrText;

        public Builder id(Long id) {
            this.id = id;
            return this;
        }

        public Builder transactionId(Long transactionId) {
            this.transactionId = transactionId;
            return this;
        }

        public Builder imagePath(String imagePath) {
            this.imagePath = imagePath;
            return this;
        }

        public Builder uploadedBy(String uploadedBy) {
            this.uploadedBy = uploadedBy;
            return this;
        }

        public Builder uploadedAt(LocalDateTime uploadedAt) {
            this.uploadedAt = uploadedAt;
            return this;
        }

        public Builder ocrText(String ocrText) {
            this.ocrText = ocrText;
            return this;
        }

        public Proof build() {
            Proof proof = new Proof();
            proof.id = this.id;
            proof.transactionId = this.transactionId;
            proof.imagePath = this.imagePath;
            proof.uploadedBy = this.uploadedBy;
            proof.uploadedAt = this.uploadedAt != null ? this.uploadedAt : LocalDateTime.now();
            proof.ocrText = this.ocrText;
            return proof;
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        Proof proof = (Proof) o;
        return Objects.equals(id, proof.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Proof{" +
                "id=" + id +
                ", transactionId=" + transactionId +
                ", imagePath='" + imagePath + '\'' +
                ", uploadedBy='" + uploadedBy + '\'' +
                ", uploadedAt=" + uploadedAt +
                ", hasOcrText=" + hasOcrText() +
                '}';
    }
}
