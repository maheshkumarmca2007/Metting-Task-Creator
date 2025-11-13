package com.meetingmom.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a meeting with its details and generated content.
 */
public class Meeting {
    private String id;
    private String title;
    private LocalDateTime dateTime;
    private List<String> participants;
    private String transcript;
    private String minutesOfMeeting;
    private List<Task> tasks;
    private List<UserStory> userStories;
    private String videoFilePath;
    private String audioFilePath;

    public Meeting() {
        this.participants = new ArrayList<>();
        this.tasks = new ArrayList<>();
        this.userStories = new ArrayList<>();
    }

    public Meeting(String title, LocalDateTime dateTime) {
        this();
        this.title = title;
        this.dateTime = dateTime;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public void setDateTime(LocalDateTime dateTime) {
        this.dateTime = dateTime;
    }

    public List<String> getParticipants() {
        return participants;
    }

    public void setParticipants(List<String> participants) {
        this.participants = participants;
    }

    public void addParticipant(String participant) {
        this.participants.add(participant);
    }

    public String getTranscript() {
        return transcript;
    }

    public void setTranscript(String transcript) {
        this.transcript = transcript;
    }

    public String getMinutesOfMeeting() {
        return minutesOfMeeting;
    }

    public void setMinutesOfMeeting(String minutesOfMeeting) {
        this.minutesOfMeeting = minutesOfMeeting;
    }

    public List<Task> getTasks() {
        return tasks;
    }

    public void setTasks(List<Task> tasks) {
        this.tasks = tasks;
    }

    public void addTask(Task task) {
        this.tasks.add(task);
    }

    public List<UserStory> getUserStories() {
        return userStories;
    }

    public void setUserStories(List<UserStory> userStories) {
        this.userStories = userStories;
    }

    public void addUserStory(UserStory userStory) {
        this.userStories.add(userStory);
    }

    public String getVideoFilePath() {
        return videoFilePath;
    }

    public void setVideoFilePath(String videoFilePath) {
        this.videoFilePath = videoFilePath;
    }

    public String getAudioFilePath() {
        return audioFilePath;
    }

    public void setAudioFilePath(String audioFilePath) {
        this.audioFilePath = audioFilePath;
    }

    @Override
    public String toString() {
        return "Meeting{" +
                "id='" + id + '\'' +
                ", title='" + title + '\'' +
                ", dateTime=" + dateTime +
                ", participants=" + participants.size() +
                ", tasks=" + tasks.size() +
                ", userStories=" + userStories.size() +
                '}';
    }
}
