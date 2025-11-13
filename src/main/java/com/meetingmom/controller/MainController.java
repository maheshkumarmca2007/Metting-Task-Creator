package com.meetingmom.controller;

import com.meetingmom.model.Meeting;
import com.meetingmom.model.Task;
import com.meetingmom.model.UserStory;
import com.meetingmom.service.MOMService;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.util.concurrent.CompletableFuture;

/**
 * Controller for the main application view.
 */
public class MainController {
    private static final Logger logger = LoggerFactory.getLogger(MainController.class);

    @FXML private TextField meetingTitleField;
    @FXML private TextArea transcriptArea;
    @FXML private TextArea momArea;
    @FXML private ListView<Task> taskListView;
    @FXML private ListView<UserStory> storyListView;
    @FXML private Button processButton;
    @FXML private Button loadTranscriptButton;
    @FXML private ProgressIndicator progressIndicator;
    @FXML private Label statusLabel;

    private final MOMService momService;
    private Meeting currentMeeting;

    public MainController() {
        this.momService = new MOMService();
    }

    @FXML
    public void initialize() {
        logger.info("Initializing MainController");
        
        // Setup task list display
        taskListView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Task task, boolean empty) {
                super.updateItem(task, empty);
                if (empty || task == null) {
                    setText(null);
                } else {
                    setText(String.format("[%s] %s - %s",
                            task.getPriority(),
                            task.getTitle(),
                            task.getAssignedTo() != null ? task.getAssignedTo() : "Unassigned"));
                }
            }
        });

        // Setup user story list display
        storyListView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(UserStory story, boolean empty) {
                super.updateItem(story, empty);
                if (empty || story == null) {
                    setText(null);
                } else {
                    setText(String.format("[%d pts] %s", story.getStoryPoints(), story.getTitle()));
                }
            }
        });

        progressIndicator.setVisible(false);
        statusLabel.setText("Ready");
    }

    @FXML
    private void handleLoadTranscript() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Load Transcript");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Text Files", "*.txt"),
                new FileChooser.ExtensionFilter("All Files", "*.*")
        );

        File file = fileChooser.showOpenDialog(transcriptArea.getScene().getWindow());
        if (file != null) {
            try {
                String content = Files.readString(file.toPath());
                transcriptArea.setText(content);
                statusLabel.setText("Transcript loaded: " + file.getName());
            } catch (IOException e) {
                logger.error("Failed to load transcript file", e);
                showError("Failed to load transcript", e.getMessage());
            }
        }
    }

    @FXML
    private void handleProcess() {
        String title = meetingTitleField.getText().trim();
        String transcript = transcriptArea.getText().trim();

        if (title.isEmpty()) {
            showWarning("Missing Information", "Please enter a meeting title");
            return;
        }

        if (transcript.isEmpty()) {
            showWarning("Missing Information", "Please enter or load a transcript");
            return;
        }

        // Create meeting object
        currentMeeting = new Meeting(title, LocalDateTime.now());
        currentMeeting.setTranscript(transcript);

        // Process in background
        setProcessing(true);
        CompletableFuture.runAsync(() -> {
            try {
                momService.processMeeting(currentMeeting);
                Platform.runLater(this::displayResults);
            } catch (Exception e) {
                logger.error("Failed to process meeting", e);
                Platform.runLater(() -> {
                    setProcessing(false);
                    showError("Processing Failed", e.getMessage());
                });
            }
        });
    }

    private void displayResults() {
        momArea.setText(currentMeeting.getMinutesOfMeeting());
        taskListView.getItems().setAll(currentMeeting.getTasks());
        storyListView.getItems().setAll(currentMeeting.getUserStories());
        
        setProcessing(false);
        statusLabel.setText(String.format("Complete: %d tasks, %d stories",
                currentMeeting.getTasks().size(),
                currentMeeting.getUserStories().size()));
    }

    private void setProcessing(boolean processing) {
        processButton.setDisable(processing);
        loadTranscriptButton.setDisable(processing);
        transcriptArea.setDisable(processing);
        meetingTitleField.setDisable(processing);
        progressIndicator.setVisible(processing);
        
        if (processing) {
            statusLabel.setText("Processing with AI...");
        }
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showWarning(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Warning");
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
