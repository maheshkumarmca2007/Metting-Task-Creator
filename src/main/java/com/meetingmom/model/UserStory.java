package com.meetingmom.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a user story in Agile format.
 */
public class UserStory {
    private String id;
    private String title;
    private String asA;          // Role/persona
    private String iWant;        // Goal/action
    private String soThat;       // Benefit/value
    private List<String> acceptanceCriteria;
    private int storyPoints;
    private Priority priority;
    private String relatedMeetingId;

    public enum Priority {
        LOW, MEDIUM, HIGH, CRITICAL
    }

    public UserStory() {
        this.acceptanceCriteria = new ArrayList<>();
        this.priority = Priority.MEDIUM;
        this.storyPoints = 0;
    }

    public UserStory(String asA, String iWant, String soThat) {
        this();
        this.asA = asA;
        this.iWant = iWant;
        this.soThat = soThat;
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

    public String getAsA() {
        return asA;
    }

    public void setAsA(String asA) {
        this.asA = asA;
    }

    public String getIWant() {
        return iWant;
    }

    public void setIWant(String iWant) {
        this.iWant = iWant;
    }

    public String getSoThat() {
        return soThat;
    }

    public void setSoThat(String soThat) {
        this.soThat = soThat;
    }

    public List<String> getAcceptanceCriteria() {
        return acceptanceCriteria;
    }

    public void setAcceptanceCriteria(List<String> acceptanceCriteria) {
        this.acceptanceCriteria = acceptanceCriteria;
    }

    public void addAcceptanceCriterion(String criterion) {
        this.acceptanceCriteria.add(criterion);
    }

    public int getStoryPoints() {
        return storyPoints;
    }

    public void setStoryPoints(int storyPoints) {
        this.storyPoints = storyPoints;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public String getRelatedMeetingId() {
        return relatedMeetingId;
    }

    public void setRelatedMeetingId(String relatedMeetingId) {
        this.relatedMeetingId = relatedMeetingId;
    }

    /**
     * Get formatted user story text.
     */
    public String getFormattedStory() {
        return String.format("As a %s, I want %s, so that %s", asA, iWant, soThat);
    }

    @Override
    public String toString() {
        return "UserStory{" +
                "title='" + title + '\'' +
                ", story='" + getFormattedStory() + '\'' +
                ", priority=" + priority +
                ", storyPoints=" + storyPoints +
                '}';
    }
}
