package com.meetingmom.controller;

import com.meetingmom.util.ConfigManager;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

public class ConfigDialogController {
    
    private static final Logger logger = LoggerFactory.getLogger(ConfigDialogController.class);
    
    @FXML private ComboBox<String> aiProviderComboBox;
    
    // OpenAI fields
    @FXML private VBox openaiBox;
    @FXML private PasswordField openaiApiKeyField;
    @FXML private TextField openaiModelField;
    
    // Anthropic fields
    @FXML private VBox anthropicBox;
    @FXML private PasswordField anthropicApiKeyField;
    @FXML private TextField anthropicModelField;
    
    // Azure fields
    @FXML private VBox azureBox;
    @FXML private PasswordField azureApiKeyField;
    @FXML private TextField azureEndpointField;
    @FXML private TextField azureDeploymentField;
    
    // Localhost fields
    @FXML private VBox localhostBox;
    @FXML private TextField localhostEndpointField;
    @FXML private TextField localhostModelField;
    
    // JIRA fields
    @FXML private CheckBox jiraEnabledCheckbox;
    @FXML private GridPane jiraConfigBox;
    @FXML private TextField jiraUrlField;
    @FXML private TextField jiraEmailField;
    @FXML private PasswordField jiraApiTokenField;
    @FXML private TextField jiraProjectKeyField;
    
    @FXML private Button testConnectionButton;
    @FXML private Button saveButton;
    @FXML private Button cancelButton;
    
    private Stage dialogStage;
    private boolean saved = false;
    
    @FXML
    public void initialize() {
        logger.info("Initializing ConfigDialogController");
        
        // Populate AI provider choices
        aiProviderComboBox.getItems().addAll("localhost", "openai", "anthropic", "azure");
        
        // Load current configuration
        loadConfiguration();
        
        // Setup listeners
        aiProviderComboBox.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldVal, newVal) -> updateProviderVisibility(newVal)
        );
        
        jiraEnabledCheckbox.selectedProperty().addListener(
            (obs, oldVal, newVal) -> {
                jiraConfigBox.setManaged(newVal);
                jiraConfigBox.setVisible(newVal);
            }
        );
        
        // Set initial visibility
        String currentProvider = aiProviderComboBox.getValue();
        if (currentProvider != null) {
            updateProviderVisibility(currentProvider);
        }
    }
    
    private void loadConfiguration() {
        ConfigManager config = ConfigManager.getInstance();
        
        // Load AI provider
        String provider = config.getProperty("ai.provider", "localhost");
        aiProviderComboBox.setValue(provider);
        
        // Load OpenAI config
        openaiApiKeyField.setText(config.getProperty("ai.openai.api-key", ""));
        openaiModelField.setText(config.getProperty("ai.openai.model", "gpt-4"));
        
        // Load Anthropic config
        anthropicApiKeyField.setText(config.getProperty("ai.anthropic.api-key", ""));
        anthropicModelField.setText(config.getProperty("ai.anthropic.model", "claude-3-5-sonnet-20241022"));
        
        // Load Azure config
        azureApiKeyField.setText(config.getProperty("ai.azure.api-key", ""));
        azureEndpointField.setText(config.getProperty("ai.azure.endpoint", ""));
        azureDeploymentField.setText(config.getProperty("ai.azure.deployment", ""));
        
        // Load Localhost config
        localhostEndpointField.setText(config.getProperty("ai.localhost.endpoint", "http://localhost:4000/v1/chat/completions"));
        localhostModelField.setText(config.getProperty("ai.localhost.model", "gpt-4"));
        
        // Load JIRA config
        boolean jiraEnabled = Boolean.parseBoolean(config.getProperty("jira.enabled", "false"));
        jiraEnabledCheckbox.setSelected(jiraEnabled);
        jiraUrlField.setText(config.getProperty("jira.url", ""));
        jiraEmailField.setText(config.getProperty("jira.email", ""));
        jiraApiTokenField.setText(config.getProperty("jira.api-token", ""));
        jiraProjectKeyField.setText(config.getProperty("jira.project-key", ""));
    }
    
    private void updateProviderVisibility(String provider) {
        // Hide all provider boxes
        openaiBox.setManaged(false);
        openaiBox.setVisible(false);
        anthropicBox.setManaged(false);
        anthropicBox.setVisible(false);
        azureBox.setManaged(false);
        azureBox.setVisible(false);
        localhostBox.setManaged(false);
        localhostBox.setVisible(false);
        
        // Show selected provider box
        switch (provider.toLowerCase()) {
            case "openai":
                openaiBox.setManaged(true);
                openaiBox.setVisible(true);
                break;
            case "anthropic":
                anthropicBox.setManaged(true);
                anthropicBox.setVisible(true);
                break;
            case "azure":
                azureBox.setManaged(true);
                azureBox.setVisible(true);
                break;
            case "localhost":
                localhostBox.setManaged(true);
                localhostBox.setVisible(true);
                break;
        }
    }
    
    @FXML
    private void handleTestConnection() {
        logger.info("Testing connection...");
        // TODO: Implement connection test
        showAlert(Alert.AlertType.INFORMATION, "Test Connection", 
                 "Connection test not yet implemented. Configuration will be saved.");
    }
    
    @FXML
    private void handleSave() {
        logger.info("Saving configuration...");
        
        try {
            Properties props = new Properties();
            
            // Save AI provider
            String provider = aiProviderComboBox.getValue();
            props.setProperty("ai.provider", provider);
            
            // Save OpenAI config
            props.setProperty("ai.openai.api-key", openaiApiKeyField.getText());
            props.setProperty("ai.openai.model", openaiModelField.getText());
            
            // Save Anthropic config
            props.setProperty("ai.anthropic.api-key", anthropicApiKeyField.getText());
            props.setProperty("ai.anthropic.model", anthropicModelField.getText());
            
            // Save Azure config
            props.setProperty("ai.azure.api-key", azureApiKeyField.getText());
            props.setProperty("ai.azure.endpoint", azureEndpointField.getText());
            props.setProperty("ai.azure.deployment", azureDeploymentField.getText());
            
            // Save Localhost config
            props.setProperty("ai.localhost.endpoint", localhostEndpointField.getText());
            props.setProperty("ai.localhost.model", localhostModelField.getText());
            
            // Save JIRA config
            props.setProperty("jira.enabled", String.valueOf(jiraEnabledCheckbox.isSelected()));
            props.setProperty("jira.url", jiraUrlField.getText());
            props.setProperty("jira.email", jiraEmailField.getText());
            props.setProperty("jira.api-token", jiraApiTokenField.getText());
            props.setProperty("jira.project-key", jiraProjectKeyField.getText());
            
            // Save to file
            String configPath = System.getProperty("user.home") + "/.meetingmom/config.properties";
            java.io.File configFile = new java.io.File(configPath);
            configFile.getParentFile().mkdirs();
            
            try (FileOutputStream fos = new FileOutputStream(configFile)) {
                props.store(fos, "Meeting MOM Application Configuration");
            }
            
            // Reload configuration
            ConfigManager.getInstance().reload();
            
            saved = true;
            showAlert(Alert.AlertType.INFORMATION, "Success", "Configuration saved successfully!");
            closeDialog();
            
        } catch (IOException e) {
            logger.error("Error saving configuration", e);
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to save configuration: " + e.getMessage());
        }
    }
    
    @FXML
    private void handleCancel() {
        closeDialog();
    }
    
    private void closeDialog() {
        if (dialogStage != null) {
            dialogStage.close();
        }
    }
    
    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
    
    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }
    
    public boolean isSaved() {
        return saved;
    }
}
