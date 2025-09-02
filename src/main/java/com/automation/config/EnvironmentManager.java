package com.automation.config;

import com.automation.config.LoggerManager;
import org.apache.logging.log4j.Logger;

import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

/**
 * Environment Manager for handling multiple environment configurations
 * Manages environment-specific properties and configurations
 */
public class EnvironmentManager {
    
    private static final Logger logger = LoggerManager.getLogger(EnvironmentManager.class);
    private static EnvironmentManager instance;
    private final ConfigManager configManager;
    private final Map<String, Properties> environmentProperties;
    private String currentEnvironment;
    
    private EnvironmentManager() {
        this.configManager = ConfigManager.getInstance();
        this.environmentProperties = new HashMap<>();
        this.currentEnvironment = getSystemProperty("environment", "qa");
        loadEnvironmentProperties();
    }
    
    /**
     * Get singleton instance of EnvironmentManager
     * @return EnvironmentManager instance
     */
    public static synchronized EnvironmentManager getInstance() {
        if (instance == null) {
            instance = new EnvironmentManager();
        }
        return instance;
    }
    
    /**
     * Load properties for all available environments
     */
    private void loadEnvironmentProperties() {
        try {
            // Load default application properties
            Properties defaultProps = new Properties();
            defaultProps.load(getClass().getClassLoader().getResourceAsStream("application.properties"));
            environmentProperties.put("default", defaultProps);
            
            // Load environment-specific properties
            String[] environments = {"qa", "dev", "staging", "prod", "env1", "env2"};
            
            for (String env : environments) {
                try {
                    Properties envProps = new Properties();
                    String envFile = env + ".properties";
                    envProps.load(getClass().getClassLoader().getResourceAsStream(envFile));
                    environmentProperties.put(env, envProps);
                    logger.info("Loaded properties for environment: {}", env);
                } catch (Exception e) {
                    logger.debug("No properties file found for environment: {}", env);
                }
            }
            
            logger.info("Environment properties loaded successfully. Current environment: {}", currentEnvironment);
            
        } catch (Exception e) {
            logger.error("Error loading environment properties", e);
            throw new RuntimeException("Failed to load environment properties", e);
        }
    }
    
    /**
     * Get property value for current environment
     * @param key Property key
     * @return Property value
     */
    public String getProperty(String key) {
        return getProperty(key, null);
    }
    
    /**
     * Get property value for current environment with default value
     * @param key Property key
     * @param defaultValue Default value if property not found
     * @return Property value
     */
    public String getProperty(String key, String defaultValue) {
        // First check system properties
        String systemValue = System.getProperty("automation." + key);
        if (systemValue != null) {
            logger.debug("Using system property for {}: {}", key, systemValue);
            return systemValue;
        }
        
        // Then check current environment properties
        Properties currentEnvProps = environmentProperties.get(currentEnvironment);
        if (currentEnvProps != null && currentEnvProps.containsKey(key)) {
            String value = currentEnvProps.getProperty(key);
            logger.debug("Using {} environment property for {}: {}", currentEnvironment, key, value);
            return value;
        }
        
        // Finally check default properties
        Properties defaultProps = environmentProperties.get("default");
        if (defaultProps != null && defaultProps.containsKey(key)) {
            String value = defaultProps.getProperty(key);
            logger.debug("Using default property for {}: {}", key, value);
            return value;
        }
        
        logger.debug("Property {} not found, using default value: {}", key, defaultValue);
        return defaultValue;
    }
    
    /**
     * Get property value as integer
     * @param key Property key
     * @param defaultValue Default value if property not found
     * @return Property value as integer
     */
    public int getIntProperty(String key, int defaultValue) {
        String value = getProperty(key);
        if (value != null) {
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                logger.warn("Invalid integer value for property {}: {}, using default: {}", key, value, defaultValue);
            }
        }
        return defaultValue;
    }
    
    /**
     * Get property value as boolean
     * @param key Property key
     * @param defaultValue Default value if property not found
     * @return Property value as boolean
     */
    public boolean getBooleanProperty(String key, boolean defaultValue) {
        String value = getProperty(key);
        if (value != null) {
            return Boolean.parseBoolean(value);
        }
        return defaultValue;
    }
    
    /**
     * Get property value as long
     * @param key Property key
     * @param defaultValue Default value if property not found
     * @return Property value as long
     */
    public long getLongProperty(String key, long defaultValue) {
        String value = getProperty(key);
        if (value != null) {
            try {
                return Long.parseLong(value);
            } catch (NumberFormatException e) {
                logger.warn("Invalid long value for property {}: {}, using default: {}", key, value, defaultValue);
            }
        }
        return defaultValue;
    }
    
    /**
     * Get property value as double
     * @param key Property key
     * @param defaultValue Default value if property not found
     * @return Property value as double
     */
    public double getDoubleProperty(String key, double defaultValue) {
        String value = getProperty(key);
        if (value != null) {
            try {
                return Double.parseDouble(value);
            } catch (NumberFormatException e) {
                logger.warn("Invalid double value for property {}: {}, using default: {}", key, value, defaultValue);
            }
        }
        return defaultValue;
    }
    
    /**
     * Set current environment
     * @param environment Environment name
     */
    public void setCurrentEnvironment(String environment) {
        if (environmentProperties.containsKey(environment)) {
            this.currentEnvironment = environment;
            logger.info("Current environment set to: {}", environment);
        } else {
            logger.warn("Environment {} not found, keeping current environment: {}", environment, currentEnvironment);
        }
    }
    
    /**
     * Get current environment
     * @return Current environment name
     */
    public String getCurrentEnvironment() {
        return currentEnvironment;
    }
    
    /**
     * Get all available environments
     * @return Array of available environment names
     */
    public String[] getAvailableEnvironments() {
        return environmentProperties.keySet().toArray(new String[0]);
    }
    
    /**
     * Check if environment exists
     * @param environment Environment name
     * @return true if environment exists
     */
    public boolean environmentExists(String environment) {
        return environmentProperties.containsKey(environment);
    }
    
    /**
     * Get all properties for current environment
     * @return Properties object for current environment
     */
    public Properties getCurrentEnvironmentProperties() {
        Properties currentProps = new Properties();
        
        // Start with default properties
        Properties defaultProps = environmentProperties.get("default");
        if (defaultProps != null) {
            currentProps.putAll(defaultProps);
        }
        
        // Override with current environment properties
        Properties envProps = environmentProperties.get(currentEnvironment);
        if (envProps != null) {
            currentProps.putAll(envProps);
        }
        
        return currentProps;
    }
    
    /**
     * Get all properties for specific environment
     * @param environment Environment name
     * @return Properties object for specified environment
     */
    public Properties getEnvironmentProperties(String environment) {
        Properties envProps = new Properties();
        
        // Start with default properties
        Properties defaultProps = environmentProperties.get("default");
        if (defaultProps != null) {
            envProps.putAll(defaultProps);
        }
        
        // Override with specified environment properties
        Properties specificEnvProps = environmentProperties.get(environment);
        if (specificEnvProps != null) {
            envProps.putAll(specificEnvProps);
        }
        
        return envProps;
    }
    
    /**
     * Get environment-specific URL
     * @param urlType Type of URL (base, api, etc.)
     * @return Environment-specific URL
     */
    public String getEnvironmentUrl(String urlType) {
        String key = urlType + ".url";
        String url = getProperty(key);
        
        if (url == null) {
            logger.warn("URL not found for type: {} in environment: {}", urlType, currentEnvironment);
            return null;
        }
        
        logger.debug("Retrieved {} URL for environment {}: {}", urlType, currentEnvironment, url);
        return url;
    }
    
    /**
     * Get environment-specific database configuration
     * @return Map containing database configuration
     */
    public Map<String, String> getDatabaseConfig() {
        Map<String, String> dbConfig = new HashMap<>();
        
        dbConfig.put("url", getProperty("db.url"));
        dbConfig.put("username", getProperty("db.username"));
        dbConfig.put("password", getProperty("db.password"));
        dbConfig.put("driver", getProperty("db.driver"));
        dbConfig.put("enabled", getProperty("db.enabled", "false"));
        
        return dbConfig;
    }
    
    /**
     * Get environment-specific browser configuration
     * @return Map containing browser configuration
     */
    public Map<String, String> getBrowserConfig() {
        Map<String, String> browserConfig = new HashMap<>();
        
        browserConfig.put("browser", getProperty("browser", "chrome"));
        browserConfig.put("headless", getProperty("headless", "false"));
        browserConfig.put("windowSize", getProperty("window.size", "1920x1080"));
        browserConfig.put("implicitWait", getProperty("implicit.wait", "10"));
        browserConfig.put("pageLoadTimeout", getProperty("page.load.timeout", "30"));
        
        return browserConfig;
    }
    
    /**
     * Get environment-specific test configuration
     * @return Map containing test configuration
     */
    public Map<String, String> getTestConfig() {
        Map<String, String> testConfig = new HashMap<>();
        
        testConfig.put("parallelExecution", getProperty("parallel.execution", "false"));
        testConfig.put("threadCount", getProperty("thread.count", "1"));
        testConfig.put("retryCount", getProperty("retry.count", "0"));
        testConfig.put("testDataPath", getProperty("test.data.path", "src/test/resources/testdata"));
        testConfig.put("screenshotPath", getProperty("screenshot.path", "target/screenshots"));
        
        return testConfig;
    }
    
    /**
     * Get system property with default value
     * @param key Property key
     * @param defaultValue Default value
     * @return System property value or default
     */
    private String getSystemProperty(String key, String defaultValue) {
        return System.getProperty(key, defaultValue);
    }
    
    /**
     * Reload environment properties
     */
    public void reloadEnvironmentProperties() {
        environmentProperties.clear();
        loadEnvironmentProperties();
        logger.info("Environment properties reloaded");
    }
    
    /**
     * Get environment summary
     * @return String containing environment information
     */
    public String getEnvironmentSummary() {
        StringBuilder summary = new StringBuilder();
        summary.append("Environment Manager Summary:\n");
        summary.append("Current Environment: ").append(currentEnvironment).append("\n");
        summary.append("Available Environments: ").append(String.join(", ", getAvailableEnvironments())).append("\n");
        summary.append("Properties loaded: ").append(environmentProperties.size()).append("\n");
        
        return summary.toString();
    }
}
