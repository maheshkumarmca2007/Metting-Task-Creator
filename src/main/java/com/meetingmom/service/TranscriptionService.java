package com.meetingmom.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.meetingmom.util.ConfigManager;
import okhttp3.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.util.concurrent.TimeUnit;

/**
 * Service for transcribing audio and video files to text
 */
public class TranscriptionService {
    
    private static final Logger logger = LoggerFactory.getLogger(TranscriptionService.class);
    private final OkHttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final ConfigManager config;
    
    public TranscriptionService() {
        this.config = ConfigManager.getInstance();
        this.objectMapper = new ObjectMapper();
        this.httpClient = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(300, TimeUnit.SECONDS) // 5 minutes for large files
                .writeTimeout(300, TimeUnit.SECONDS)
                .build();
    }
    
    /**
     * Transcribe an audio or video file to text
     * @param file The audio or video file
     * @return The transcribed text
     * @throws IOException if transcription fails
     */
    public String transcribe(File file) throws IOException {
        logger.info("Transcribing file: {}", file.getName());
        
        String provider = config.getProperty("ai.provider", "localhost");
        
        switch (provider.toLowerCase()) {
            case "openai":
                return transcribeWithOpenAI(file);
            case "localhost":
                return transcribeWithLocalhost(file);
            default:
                throw new IOException("Transcription not supported for provider: " + provider);
        }
    }
    
    private String transcribeWithOpenAI(File file) throws IOException {
        String apiKey = config.getProperty("ai.openai.api-key");
        if (apiKey == null || apiKey.isEmpty()) {
            throw new IOException("OpenAI API key not configured");
        }
        
        RequestBody requestBody = new MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("file", file.getName(),
                        RequestBody.create(file, MediaType.parse("application/octet-stream")))
                .addFormDataPart("model", "whisper-1")
                .build();
        
        Request request = new Request.Builder()
                .url("https://api.openai.com/v1/audio/transcriptions")
                .header("Authorization", "Bearer " + apiKey)
                .post(requestBody)
                .build();
        
        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("OpenAI transcription failed: " + response.code() + " - " + response.message());
            }
            
            String responseBody = response.body().string();
            JsonNode jsonNode = objectMapper.readTree(responseBody);
            return jsonNode.get("text").asText();
        }
    }
    
    private String transcribeWithLocalhost(File file) throws IOException {
        String endpoint = config.getProperty("ai.localhost.endpoint", "http://localhost:4000/v1/chat/completions");
        
        // Try OpenAI-compatible transcription endpoint first
        String transcriptionEndpoint = endpoint.replace("/chat/completions", "/audio/transcriptions");
        
        RequestBody requestBody = new MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("file", file.getName(),
                        RequestBody.create(file, MediaType.parse("application/octet-stream")))
                .addFormDataPart("model", "whisper-1")
                .build();
        
        Request request = new Request.Builder()
                .url(transcriptionEndpoint)
                .post(requestBody)
                .build();
        
        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                logger.warn("Localhost transcription endpoint not available, using mock transcription");
                return getMockTranscription(file);
            }
            
            String responseBody = response.body().string();
            JsonNode jsonNode = objectMapper.readTree(responseBody);
            return jsonNode.get("text").asText();
        } catch (Exception e) {
            logger.warn("Localhost transcription failed, using mock transcription", e);
            return getMockTranscription(file);
        }
    }
    
    private String getMockTranscription(File file) {
        return "# Mock Transcription\n\n" +
               "This is a mock transcription for file: " + file.getName() + "\n\n" +
               "To enable real transcription, please configure:\n" +
               "1. OpenAI API with Whisper model, OR\n" +
               "2. A localhost endpoint that supports OpenAI-compatible transcription API\n\n" +
               "Meeting Discussion:\n" +
               "- Participant 1: We need to discuss the project timeline.\n" +
               "- Participant 2: I agree. Let's review the milestones.\n" +
               "- Participant 1: The first milestone is due next month.\n" +
               "- Participant 2: We should assign tasks to team members.\n" +
               "- Participant 1: Good idea. Let's create action items.\n\n" +
               "Action Items:\n" +
               "- Create project timeline\n" +
               "- Assign tasks to team members\n" +
               "- Schedule follow-up meeting\n";
    }
    
    /**
     * Check if a file is a supported audio or video format
     */
    public static boolean isSupportedFormat(File file) {
        String name = file.getName().toLowerCase();
        return name.endsWith(".mp3") || 
               name.endsWith(".mp4") || 
               name.endsWith(".mpeg") || 
               name.endsWith(".mpga") || 
               name.endsWith(".m4a") || 
               name.endsWith(".wav") || 
               name.endsWith(".webm") ||
               name.endsWith(".mov") ||
               name.endsWith(".avi");
    }
}
