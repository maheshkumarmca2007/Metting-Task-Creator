package com.meetingmom.service;

import com.meetingmom.model.Meeting;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

/**
 * Service for processing transcripts and generating MOM.
 */
public class MOMService {
    private static final Logger logger = LoggerFactory.getLogger(MOMService.class);
    private final AIService aiService;

    public MOMService() {
        this.aiService = new AIService();
    }

    /**
     * Process meeting and generate all content (MOM, tasks, user stories).
     */
    public void processMeeting(Meeting meeting) throws IOException {
        if (meeting.getTranscript() == null || meeting.getTranscript().isEmpty()) {
            throw new IllegalArgumentException("Meeting transcript is required");
        }

        logger.info("Processing meeting: {}", meeting.getTitle());

        // Generate Minutes of Meeting
        logger.info("Generating MOM...");
        String mom = aiService.generateMOM(meeting.getTranscript(), meeting.getTitle());
        meeting.setMinutesOfMeeting(mom);

        // Extract tasks
        logger.info("Extracting tasks...");
        var tasks = aiService.extractTasks(meeting.getTranscript());
        meeting.setTasks(tasks);
        logger.info("Found {} tasks", tasks.size());

        // Generate user stories
        logger.info("Generating user stories...");
        var stories = aiService.generateUserStories(meeting.getTranscript());
        meeting.setUserStories(stories);
        logger.info("Generated {} user stories", stories.size());

        logger.info("Meeting processing complete");
    }

    /**
     * Regenerate only MOM.
     */
    public void regenerateMOM(Meeting meeting) throws IOException {
        String mom = aiService.generateMOM(meeting.getTranscript(), meeting.getTitle());
        meeting.setMinutesOfMeeting(mom);
    }

    /**
     * Regenerate only tasks.
     */
    public void regenerateTasks(Meeting meeting) throws IOException {
        var tasks = aiService.extractTasks(meeting.getTranscript());
        meeting.setTasks(tasks);
    }

    /**
     * Regenerate only user stories.
     */
    public void regenerateUserStories(Meeting meeting) throws IOException {
        var stories = aiService.generateUserStories(meeting.getTranscript());
        meeting.setUserStories(stories);
    }
}
