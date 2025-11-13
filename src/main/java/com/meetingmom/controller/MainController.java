package com.meetingmom.controller;

import com.meetingmom.model.Meeting;
import com.meetingmom.model.Task;
import com.meetingmom.model.UserStory;
import com.meetingmom.service.MOMService;
import com.meetingmom.service.TranscriptionService;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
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
    @FXML private ProgressIndicator progressIndicator;
    @FXML private Label statusLabel;
    
    // New UI elements
    @FXML private RadioButton transcriptRadio;
    @FXML private RadioButton videoRadio;
    @FXML private RadioButton audioRadio;
    @FXML private ToggleGroup inputSourceGroup;
    @FXML private VBox transcriptBox;
    @FXML private VBox fileUploadBox;
    @FXML private HBox filePathBox;
    @FXML private Label filePathLabel;
    @FXML private Button chooseFileButton;
    @FXML private Label transcriptionStatusLabel;

    private final MOMService momService;
    private final TranscriptionService transcriptionService;
    private Meeting currentMeeting;
    private File selectedMediaFile;

    public MainController() {
        this.momService = new MOMService();
        this.transcriptionService = new TranscriptionService();
    }

    @FXML
    public void initialize() {
        logger.info("Initializing MainController");
        
        // Setup input source toggle
        inputSourceGroup.selectedToggleProperty().addListener((obs, oldVal, newVal) -> {
            updateInputSourceVisibility();
        });
        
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
        updateInputSourceVisibility();
    }
    
    private void updateInputSourceVisibility() {
        if (transcriptRadio.isSelected()) {
            transcriptBox.setManaged(true);
            transcriptBox.setVisible(true);
            fileUploadBox.setManaged(false);
            fileUploadBox.setVisible(false);
            filePathBox.setManaged(false);
            filePathBox.setVisible(false);
        } else {
            transcriptBox.setManaged(false);
            transcriptBox.setVisible(false);
            fileUploadBox.setManaged(true);
            fileUploadBox.setVisible(true);
        }
        selectedMediaFile = null;
        filePathLabel.setText("");
        transcriptionStatusLabel.setText("");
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
    private void handleLoadVideo() {
        videoRadio.setSelected(true);
        handleChooseFile();
    }
    
    @FXML
    private void handleLoadAudio() {
        audioRadio.setSelected(true);
        handleChooseFile();
    }
    
    @FXML
    private void handleChooseFile() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Media File");
        
        if (videoRadio.isSelected()) {
            fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Video Files", "*.mp4", "*.mov", "*.avi", "*.webm")
            );
        } else if (audioRadio.isSelected()) {
            fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Audio Files", "*.mp3", "*.wav", "*.m4a", "*.webm")
            );
        }
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("All Files", "*.*")
        );
        
        File file = fileChooser.showOpenDialog(transcriptArea.getScene().getWindow());
        if (file != null) {
            selectedMediaFile = file;
            filePathLabel.setText(file.getName());
            filePathBox.setManaged(true);
            filePathBox.setVisible(true);
            statusLabel.setText("File selected: " + file.getName());
        }
    }
    
    @FXML
    private void handleConfigureAPI() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/config-dialog.fxml"));
            VBox root = loader.load();
            
            ConfigDialogController controller = loader.getController();
            
            Stage dialogStage = new Stage();
            dialogStage.setTitle("API Configuration");
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.initOwner(statusLabel.getScene().getWindow());
            dialogStage.setScene(new Scene(root));
            
            controller.setDialogStage(dialogStage);
            dialogStage.showAndWait();
            
            if (controller.isSaved()) {
                statusLabel.setText("Configuration saved successfully");
            }
        } catch (IOException e) {
            logger.error("Failed to open configuration dialog", e);
            showError("Configuration Error", "Failed to open configuration dialog: " + e.getMessage());
        }
    }
    
    @FXML
    private void handleAbout() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("About Meeting MOM Generator");
        alert.setHeaderText("Meeting MOM Generator v1.0.0");
        alert.setContentText("Process meeting transcripts, videos, and audio to generate Minutes of Meeting, tasks, and user stories using AI.\n\nSupports multiple AI providers including OpenAI, Anthropic, Azure OpenAI, and local endpoints.");
        alert.showAndWait();
    }
    
    @FXML
    private void handleExit() {
        Platform.exit();
    }

    @FXML
    private void handleProcess() {
        String title = meetingTitleField.getText().trim();

        if (title.isEmpty()) {
            showWarning("Missing Information", "Please enter a meeting title");
            return;
        }

        String transcript = "";
        
        // Get transcript based on input source
        if (transcriptRadio.isSelected()) {
            transcript = transcriptArea.getText().trim();
            if (transcript.isEmpty()) {
                showWarning("Missing Information", "Please enter or load a transcript");
                return;
            }
        } else if (videoRadio.isSelected() || audioRadio.isSelected()) {
            if (selectedMediaFile == null) {
                showWarning("Missing Information", "Please select a media file");
                return;
            }
            
            // Transcribe the file first
            setProcessing(true);
            transcriptionStatusLabel.setText("Transcribing audio/video...");
            
            CompletableFuture.supplyAsync(() -> {
                try {
                    return transcriptionService.transcribe(selectedMediaFile);
                } catch (IOException e) {
                    logger.error("Transcription failed", e);
                    throw new RuntimeException("Transcription failed: " + e.getMessage(), e);
                }
            }).thenAccept(transcribedText -> {
                Platform.runLater(() -> {
                    transcriptionStatusLabel.setText("Transcription complete!");
                    processTranscript(title, transcribedText);
                });
            }).exceptionally(ex -> {
                Platform.runLater(() -> {
                    setProcessing(false);
                    transcriptionStatusLabel.setText("");
                    showError("Transcription Failed", ex.getMessage());
                });
                return null;
            });
            return;
        }
        
        processTranscript(title, transcript);
    }
    
    private void processTranscript(String title, String transcript) {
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
        transcriptArea.setDisable(processing);
        meetingTitleField.setDisable(processing);
        transcriptRadio.setDisable(processing);
        videoRadio.setDisable(processing);
        audioRadio.setDisable(processing);
        if (chooseFileButton != null) {
            chooseFileButton.setDisable(processing);
        }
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
