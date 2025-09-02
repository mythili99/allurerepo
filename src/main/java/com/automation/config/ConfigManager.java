package com.automation.config;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Singleton ConfigManager for managing distributed configuration properties
 * Supports multiple environment configurations with fallback hierarchy
 */
public class ConfigManager {
    private static final Logger logger = LogManager.getLogger(ConfigManager.class);
    private static ConfigManager instance;
    private final Properties properties;
    
    private static final String DEFAULT_CONFIG = "application.properties";
    private static final String CONFIG_PATH = "src/test/resources/";
    
    private ConfigManager() {
        properties = new Properties();
        loadConfiguration();
    }
    
    public static synchronized ConfigManager getInstance() {
        if (instance == null) {
            instance = new ConfigManager();
        }
        return instance;
    }
    
    /**
     * Load configuration with hierarchy: default -> environment -> system properties
     */
    private void loadConfiguration() {
        try {
            // 1. Load default application.properties
            loadProperties(DEFAULT_CONFIG);
            logger.info("Loaded default configuration: {}", DEFAULT_CONFIG);
            
            // 2. Load environment-specific properties
            String environment = getSystemProperty("environment", "qa");
            String envConfig = environment + ".properties";
            loadProperties(envConfig);
            logger.info("Loaded environment configuration: {}", envConfig);
            
            // 3. Load env2.properties if it exists (additional environment)
            loadProperties("env2.properties");
            logger.info("Loaded env2 configuration if available");
            
            // 4. Override with system properties
            overrideWithSystemProperties();
            logger.info("Configuration loading completed");
            
        } catch (Exception e) {
            logger.error("Error loading configuration", e);
            throw new RuntimeException("Failed to load configuration", e);
        }
    }
    
    /**
     * Load properties from file
     */
    private void loadProperties(String fileName) {
        try (InputStream input = new FileInputStream(CONFIG_PATH + fileName)) {
            Properties fileProps = new Properties();
            fileProps.load(input);
            properties.putAll(fileProps);
            logger.debug("Loaded properties from: {}", fileName);
        } catch (IOException e) {
            logger.warn("Could not load properties from: {} - {}", fileName, e.getMessage());
        }
    }
    
    /**
     * Override properties with system properties
     */
    private void overrideWithSystemProperties() {
        Properties sysProps = System.getProperties();
        for (String key : sysProps.stringPropertyNames()) {
            if (key.startsWith("automation.")) {
                String configKey = key.substring("automation.".length());
                properties.setProperty(configKey, sysProps.getProperty(key));
                logger.debug("System property override: {} = {}", configKey, sysProps.getProperty(key));
            }
        }
    }
    
    /**
     * Get property value with default
     */
    public String getProperty(String key, String defaultValue) {
        String value = properties.getProperty(key);
        if (value == null) {
            logger.warn("Property not found: {}, using default: {}", key, defaultValue);
            return defaultValue;
        }
        return value;
    }
    
    /**
     * Get property value
     */
    public String getProperty(String key) {
        String value = properties.getProperty(key);
        if (value == null) {
            logger.error("Required property not found: {}", key);
            throw new RuntimeException("Required property not found: " + key);
        }
        return value;
    }
    
    /**
     * Get integer property
     */
    public int getIntProperty(String key, int defaultValue) {
        try {
            return Integer.parseInt(getProperty(key, String.valueOf(defaultValue)));
        } catch (NumberFormatException e) {
            logger.warn("Invalid integer property: {}, using default: {}", key, defaultValue);
            return defaultValue;
        }
    }
    
    /**
     * Get boolean property
     */
    public boolean getBooleanProperty(String key, boolean defaultValue) {
        return Boolean.parseBoolean(getProperty(key, String.valueOf(defaultValue)));
    }
    
    /**
     * Get system property with default
     */
    private String getSystemProperty(String key, String defaultValue) {
        return System.getProperty(key, defaultValue);
    }
    
    /**
     * Check if property exists
     */
    public boolean hasProperty(String key) {
        return properties.containsKey(key);
    }
    
    /**
     * Get all properties
     */
    public Properties getAllProperties() {
        return new Properties(properties);
    }
    
    /**
     * Reload configuration
     */
    public void reloadConfiguration() {
        properties.clear();
        loadConfiguration();
        logger.info("Configuration reloaded");
    }
}
