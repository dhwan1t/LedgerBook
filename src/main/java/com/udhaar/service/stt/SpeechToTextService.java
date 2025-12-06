package com.udhaar.service.stt;

import java.io.File;

/**
 * Interface for Speech-to-Text services.
 * Implementations can use Vosk, Google Speech API, or other STT engines.
 */
public interface SpeechToTextService {

    /**
     * Transcribe audio file to text.
     * 
     * @param audioFile The audio file to transcribe
     * @return Transcribed text
     * @throws Exception if transcription fails
     */
    String transcribe(File audioFile) throws Exception;
}
