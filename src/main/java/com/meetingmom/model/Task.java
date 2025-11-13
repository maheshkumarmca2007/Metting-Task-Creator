package com.meetingmom.model;

import java.time.LocalDate;

/**
 * Represents an action item or task extracted from a meeting.
 */
public class Task {
    private String id;
    private String title;
    private String description;
    private String assignedTo;
    private Priority priority;
    private Status status;
    private LocalDate dueDate;
    private String relatedMeetingId;

    public enum Priority {
        LOW, MEDIUM, HIGH, CRITICAL
    }

    public enum Status {
        NOT_STARTED, IN_PROGRESS, COMPLETED, BLOCKED
    }

    public Task() {
        this.status = Status.NOT_STARTED;
        this.priority = Priority.MEDIUM;
    }

    public Task(String title, String description) {
        this();
        this.title = title;
        this.description = description;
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getAssignedTo() {
        return assignedTo;
    }

    public void setAssignedTo(String assignedTo) {
        this.assignedTo = assignedTo;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public String getRelatedMeetingId() {
        return relatedMeetingId;
    }

    public void setRelatedMeetingId(String relatedMeetingId) {
        this.relatedMeetingId = relatedMeetingId;
    }

    @Override
    public String toString() {
        return "Task{" +
                "title='" + title + '\'' +
                ", assignedTo='" + assignedTo + '\'' +
                ", priority=" + priority +
                ", status=" + status +
                ", dueDate=" + dueDate +
                '}';
    }
}
