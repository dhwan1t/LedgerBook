package com.udhaar.service.ocr;

import java.io.File;

/**
 * Interface for OCR (Optical Character Recognition) services.
 * Implementations can use ML Kit, Tesseract, or other OCR engines.
 */
public interface OCRService {

    /**
     * Extract text from an image file.
     * 
     * @param imageFile The image file to process
     * @return Extracted text, or empty string if no text found
     * @throws Exception if OCR processing fails
     */
    String extractText(File imageFile) throws Exception;
}
