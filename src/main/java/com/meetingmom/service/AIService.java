package com.meetingmom.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.meetingmom.model.Task;
import com.meetingmom.model.UserStory;
import com.meetingmom.util.ConfigManager;
import okhttp3.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Service for interacting with AI models (OpenAI, Claude, etc.) to process meeting content.
 */
public class AIService {
    private static final Logger logger = LoggerFactory.getLogger(AIService.class);
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");
    
    private final OkHttpClient client;
    private final ObjectMapper objectMapper;
    private final ConfigManager config;
    private final String provider;
    private final String apiKey;
    private final String model;

    public AIService() {
        this.client = new OkHttpClient.Builder()
                .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
                .readTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
                .writeTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
                .build();
        this.objectMapper = new ObjectMapper();
        this.config = ConfigManager.getInstance();
        this.provider = config.getProperty("ai.provider", "openai");
        this.apiKey = config.getProperty("ai." + provider + ".api-key");
        this.model = config.getProperty("ai." + provider + ".model", getDefaultModel());
    }

    private String getDefaultModel() {
        return switch (provider) {
            case "openai" -> "gpt-4o";
            case "anthropic" -> "claude-3-5-sonnet-20241022";
            case "azure" -> "gpt-4";
            case "localhost" -> "gpt-4";
            default -> "gpt-4o";
        };
    }

    /**
     * Generate Minutes of Meeting from transcript.
     */
    public String generateMOM(String transcript, String meetingTitle) throws IOException {
        String prompt = String.format("""
            Generate comprehensive Minutes of Meeting for: %s
            
            Transcript:
            %s
            
            Format the output with:
            1. Meeting Summary
            2. Key Discussion Points
            3. Decisions Made
            4. Next Steps
            
            Keep it professional and concise.
            """, meetingTitle, transcript);

        return callAI(prompt);
    }

    /**
     * Extract tasks from transcript.
     */
    public List<Task> extractTasks(String transcript) throws IOException {
        String prompt = """
            Extract all action items and tasks from this meeting transcript.
            For each task, identify:
            - Title (brief, clear)
            - Description (what needs to be done)
            - Assigned person (if mentioned)
            - Priority (LOW, MEDIUM, HIGH, CRITICAL)
            - Due date (if mentioned, format: YYYY-MM-DD)
            
            Return ONLY a JSON array with this structure:
            [
              {
                "title": "string",
                "description": "string",
                "assignedTo": "string or null",
                "priority": "MEDIUM",
                "dueDate": "YYYY-MM-DD or null"
              }
            ]
            
            Transcript:
            """ + transcript;

        String response = callAI(prompt);
        return parseTasks(response);
    }

    /**
     * Generate user stories from transcript.
     */
    public List<UserStory> generateUserStories(String transcript) throws IOException {
        String prompt = """
            Based on this meeting transcript, generate user stories in Agile format.
            
            For each user story, provide:
            - Title (concise summary)
            - As a: (role/persona)
            - I want: (goal/action)
            - So that: (benefit/value)
            - Acceptance Criteria: (array of testable conditions)
            - Story Points: (estimated complexity: 1, 2, 3, 5, 8, 13)
            - Priority: (LOW, MEDIUM, HIGH, CRITICAL)
            
            Return ONLY a JSON array with this structure:
            [
              {
                "title": "string",
                "asA": "string",
                "iWant": "string",
                "soThat": "string",
                "acceptanceCriteria": ["criterion1", "criterion2"],
                "storyPoints": 5,
                "priority": "MEDIUM"
              }
            ]
            
            Transcript:
            """ + transcript;

        String response = callAI(prompt);
        return parseUserStories(response);
    }

    /**
     * Call AI API based on configured provider.
     */
    private String callAI(String prompt) throws IOException {
        return switch (provider) {
            case "openai" -> callOpenAI(prompt);
            case "anthropic" -> callAnthropic(prompt);
            case "azure" -> callAzureOpenAI(prompt);
            case "localhost" -> callLocalhost(prompt);
            default -> throw new IllegalStateException("Unsupported AI provider: " + provider);
        };
    }

    private String callOpenAI(String prompt) throws IOException {
        String url = config.getProperty("ai.openai.endpoint", "https://api.openai.com/v1/chat/completions");
        
        String jsonBody = String.format("""
            {
              "model": "%s",
              "messages": [
                {
                  "role": "user",
                  "content": %s
                }
              ],
              "temperature": 0.7
            }
            """, model, objectMapper.writeValueAsString(prompt));

        Request request = new Request.Builder()
                .url(url)
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .post(RequestBody.create(jsonBody, JSON))
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("AI API call failed: " + response.code() + " - " + response.message());
            }
            
            String responseBody = response.body().string();
            JsonNode root = objectMapper.readTree(responseBody);
            return root.path("choices").get(0).path("message").path("content").asText();
        }
    }

    private String callAnthropic(String prompt) throws IOException {
        String url = config.getProperty("ai.anthropic.endpoint", "https://api.anthropic.com/v1/messages");
        
        String jsonBody = String.format("""
            {
              "model": "%s",
              "max_tokens": 4096,
              "messages": [
                {
                  "role": "user",
                  "content": %s
                }
              ]
            }
            """, model, objectMapper.writeValueAsString(prompt));

        Request request = new Request.Builder()
                .url(url)
                .header("x-api-key", apiKey)
                .header("anthropic-version", "2023-06-01")
                .header("Content-Type", "application/json")
                .post(RequestBody.create(jsonBody, JSON))
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("AI API call failed: " + response.code() + " - " + response.message());
            }
            
            String responseBody = response.body().string();
            JsonNode root = objectMapper.readTree(responseBody);
            return root.path("content").get(0).path("text").asText();
        }
    }

    private String callAzureOpenAI(String prompt) throws IOException {
        String endpoint = config.getProperty("ai.azure.endpoint");
        String deploymentName = config.getProperty("ai.azure.deployment-name");
        String url = endpoint + "/openai/deployments/" + deploymentName + "/chat/completions?api-version=2024-02-15-preview";
        
        String jsonBody = String.format("""
            {
              "messages": [
                {
                  "role": "user",
                  "content": %s
                }
              ],
              "temperature": 0.7
            }
            """, objectMapper.writeValueAsString(prompt));

        Request request = new Request.Builder()
                .url(url)
                .header("api-key", apiKey)
                .header("Content-Type", "application/json")
                .post(RequestBody.create(jsonBody, JSON))
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("AI API call failed: " + response.code() + " - " + response.message());
            }
            
            String responseBody = response.body().string();
            JsonNode root = objectMapper.readTree(responseBody);
            return root.path("choices").get(0).path("message").path("content").asText();
        }
    }

    private String callLocalhost(String prompt) throws IOException {
        String url = config.getProperty("ai.localhost.endpoint", "http://localhost:4000/v1/chat/completions");
        
        String jsonBody = String.format("""
            {
              "model": "%s",
              "messages": [
                {
                  "role": "user",
                  "content": %s
                }
              ],
              "temperature": 0.7
            }
            """, model, objectMapper.writeValueAsString(prompt));

        Request.Builder requestBuilder = new Request.Builder()
                .url(url)
                .header("Content-Type", "application/json")
                .post(RequestBody.create(jsonBody, JSON));
        
        // Add API key header if provided (optional for localhost)
        if (apiKey != null && !apiKey.isEmpty()) {
            requestBuilder.header("Authorization", "Bearer " + apiKey);
        }

        try (Response response = client.newCall(requestBuilder.build()).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("AI API call failed: " + response.code() + " - " + response.message());
            }
            
            String responseBody = response.body().string();
            JsonNode root = objectMapper.readTree(responseBody);
            return root.path("choices").get(0).path("message").path("content").asText();
        }
    }

    private List<Task> parseTasks(String jsonResponse) {
        List<Task> tasks = new ArrayList<>();
        try {
            // Extract JSON array from response (might be wrapped in markdown code blocks)
            String jsonArray = extractJson(jsonResponse);
            JsonNode root = objectMapper.readTree(jsonArray);
            
            for (JsonNode node : root) {
                Task task = new Task();
                task.setTitle(node.path("title").asText());
                task.setDescription(node.path("description").asText());
                
                if (node.has("assignedTo") && !node.path("assignedTo").isNull()) {
                    task.setAssignedTo(node.path("assignedTo").asText());
                }
                
                if (node.has("priority")) {
                    task.setPriority(Task.Priority.valueOf(node.path("priority").asText()));
                }
                
                if (node.has("dueDate") && !node.path("dueDate").isNull()) {
                    String dateStr = node.path("dueDate").asText();
                    task.setDueDate(LocalDate.parse(dateStr, DateTimeFormatter.ISO_LOCAL_DATE));
                }
                
                tasks.add(task);
            }
        } catch (Exception e) {
            logger.error("Failed to parse tasks from AI response", e);
        }
        return tasks;
    }

    private List<UserStory> parseUserStories(String jsonResponse) {
        List<UserStory> stories = new ArrayList<>();
        try {
            String jsonArray = extractJson(jsonResponse);
            JsonNode root = objectMapper.readTree(jsonArray);
            
            for (JsonNode node : root) {
                UserStory story = new UserStory();
                story.setTitle(node.path("title").asText());
                story.setAsA(node.path("asA").asText());
                story.setIWant(node.path("iWant").asText());
                story.setSoThat(node.path("soThat").asText());
                
                if (node.has("storyPoints")) {
                    story.setStoryPoints(node.path("storyPoints").asInt());
                }
                
                if (node.has("priority")) {
                    story.setPriority(UserStory.Priority.valueOf(node.path("priority").asText()));
                }
                
                if (node.has("acceptanceCriteria")) {
                    List<String> criteria = new ArrayList<>();
                    for (JsonNode criterion : node.path("acceptanceCriteria")) {
                        criteria.add(criterion.asText());
                    }
                    story.setAcceptanceCriteria(criteria);
                }
                
                stories.add(story);
            }
        } catch (Exception e) {
            logger.error("Failed to parse user stories from AI response", e);
        }
        return stories;
    }

    private String extractJson(String response) {
        // Remove markdown code blocks if present
        String cleaned = response.trim();
        if (cleaned.startsWith("```json")) {
            cleaned = cleaned.substring(7);
        } else if (cleaned.startsWith("```")) {
            cleaned = cleaned.substring(3);
        }
        if (cleaned.endsWith("```")) {
            cleaned = cleaned.substring(0, cleaned.length() - 3);
        }
        return cleaned.trim();
    }
}
