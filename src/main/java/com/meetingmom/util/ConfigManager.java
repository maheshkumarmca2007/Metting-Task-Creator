package com.meetingmom.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Manages application configuration from application.properties and user config.
 */
public class ConfigManager {
    private static final Logger logger = LoggerFactory.getLogger(ConfigManager.class);
    private static ConfigManager instance;
    private final Properties properties;
    private static final String USER_CONFIG_DIR = System.getProperty("user.home") + "/.meetingmom";
    private static final String USER_CONFIG_FILE = USER_CONFIG_DIR + "/config.properties";

    private ConfigManager() {
        properties = new Properties();
        loadProperties();
    }

    public static synchronized ConfigManager getInstance() {
        if (instance == null) {
            instance = new ConfigManager();
        }
        return instance;
    }

    private void loadProperties() {
        // Load default properties from classpath
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("application.properties")) {
            if (input == null) {
                logger.warn("application.properties not found, using defaults");
            } else {
                properties.load(input);
                logger.info("Default configuration loaded");
            }
        } catch (IOException e) {
            logger.error("Failed to load default configuration", e);
        }
        
        // Load user-specific properties (overrides defaults)
        File userConfigFile = new File(USER_CONFIG_FILE);
        if (userConfigFile.exists()) {
            try (FileInputStream fis = new FileInputStream(userConfigFile)) {
                properties.load(fis);
                logger.info("User configuration loaded from: {}", USER_CONFIG_FILE);
            } catch (IOException e) {
                logger.error("Failed to load user configuration", e);
            }
        } else {
            logger.info("No user configuration found at: {}", USER_CONFIG_FILE);
        }
    }
    
    /**
     * Reload configuration from files
     */
    public void reload() {
        properties.clear();
        loadProperties();
        logger.info("Configuration reloaded");
    }

    public String getProperty(String key) {
        return properties.getProperty(key);
    }

    public String getProperty(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }

    public int getIntProperty(String key, int defaultValue) {
        String value = properties.getProperty(key);
        if (value == null) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            logger.warn("Invalid integer value for {}: {}", key, value);
            return defaultValue;
        }
    }

    public boolean getBooleanProperty(String key, boolean defaultValue) {
        String value = properties.getProperty(key);
        if (value == null) {
            return defaultValue;
        }
        return Boolean.parseBoolean(value);
    }
}
