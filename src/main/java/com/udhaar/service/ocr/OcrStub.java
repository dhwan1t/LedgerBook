package com.udhaar.service.ocr;

import java.io.File;

/**
 * Stub implementation of OCR service for testing.
 * Returns empty string or mock data.
 */
public class OcrStub implements OCRService {

    @Override
    public String extractText(File imageFile) throws Exception {
        // Stub implementation - returns empty string
        // In a real implementation, this would use an OCR library
        System.out.println("OCR Stub: Processing " + imageFile.getName());
        return "";
    }
}
