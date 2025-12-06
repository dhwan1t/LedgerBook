package com.udhaar.service.stt;

import java.io.File;

/**
 * Vosk STT adapter (commented stub).
 * 
 * To use real Vosk Speech-to-Text:
 * 1. Add Vosk dependency to build.gradle.kts:
 * implementation("com.alphacephei:vosk:0.3.45")
 * 
 * 2. Download a Vosk model from https://alphacephei.com/vosk/models
 * 
 * 3. Uncomment and implement the code below
 */
public class VoskAdapter implements SpeechToTextService {

    @Override
    public String transcribe(File audioFile) throws Exception {
        throw new UnsupportedOperationException(
                "Vosk STT not implemented. " +
                        "Please use SttStub for testing or implement with Vosk library for production.");

        /*
         * Example implementation with Vosk:
         * 
         * Model model = new Model("/path/to/vosk-model");
         * Recognizer recognizer = new Recognizer(model, 16000);
         * 
         * try (InputStream ais = new FileInputStream(audioFile)) {
         * byte[] buffer = new byte[4096];
         * int nbytes;
         * while ((nbytes = ais.read(buffer)) >= 0) {
         * recognizer.acceptWaveForm(buffer, nbytes);
         * }
         * }
         * 
         * String result = recognizer.getFinalResult();
         * return result;
         */
    }
}
