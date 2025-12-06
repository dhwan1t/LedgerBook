package com.udhaar.service.ocr;

import java.io.File;

/**
 * ML Kit OCR adapter (commented stub).
 * 
 * To use real ML Kit OCR:
 * 1. Add ML Kit dependency to build.gradle.kts:
 * implementation("com.google.mlkit:text-recognition:16.0.0")
 * 
 * 2. Uncomment and implement the code below
 * 
 * 3. Note: ML Kit is primarily for Android. For desktop Java, consider:
 * - Tesseract OCR (https://github.com/tesseract-ocr/tesseract)
 * - Tess4J (Java wrapper for Tesseract)
 */
public class OcrMlKitHelper implements OCRService {

    @Override
    public String extractText(File imageFile) throws Exception {
        throw new UnsupportedOperationException(
                "ML Kit OCR not implemented. " +
                        "Please use OcrStub for testing or implement with Tesseract/Tess4J for production.");

        /*
         * Example implementation with Tess4J:
         * 
         * Tesseract tesseract = new Tesseract();
         * tesseract.setDatapath("/path/to/tessdata");
         * tesseract.setLanguage("eng");
         * String result = tesseract.doOCR(imageFile);
         * return result;
         */
    }
}
