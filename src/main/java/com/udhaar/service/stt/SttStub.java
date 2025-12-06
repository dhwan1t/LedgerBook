package com.udhaar.service.stt;

import java.io.File;

/**
 * Stub implementation of Speech-to-Text service for testing.
 * Returns simple test phrases.
 */
public class SttStub implements SpeechToTextService {

    @Override
    public String transcribe(File audioFile) throws Exception {
        // Stub implementation - returns test phrase
        System.out.println("STT Stub: Processing " + audioFile.getName());
        return "Test transcription: Add transaction for 500 rupees";
    }
}
