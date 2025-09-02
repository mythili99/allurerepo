package com.automation.hooks;

import com.automation.config.ConfigManager;
import com.automation.config.DriverFactory;
import com.automation.config.LoggerManager;
import com.automation.config.EnvironmentManager;
import com.automation.db.DBUtil;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Cucumber Hooks for test setup and teardown
 * Handles driver initialization, configuration setup, and cleanup
 */
public class Hooks {
    
    private static final Logger logger = LoggerManager.getLogger(Hooks.class);
    private static final ConfigManager configManager = ConfigManager.getInstance();
    private static final EnvironmentManager environmentManager = EnvironmentManager.getInstance();
    private static final DriverFactory driverFactory = DriverFactory.getInstance();
    
    private WebDriver driver;
    private static boolean isGlobalSetupDone = false;
    
    /**
     * Global setup before all scenarios
     */
    @Before(order = 1)
    public void globalSetup() {
        if (!isGlobalSetupDone) {
            logger.info("=== Starting Global Test Setup ===");
            
            // Initialize configuration
            logger.info("Initializing configuration...");
            String environment = System.getProperty("environment", "qa");
            environmentManager.setCurrentEnvironment(environment);
            
            // Setup database connection if enabled
            if (configManager.getBooleanProperty("db.enabled", false)) {
                logger.info("Initializing database connection...");
                try {
                    DBUtil.getInstance();
                    logger.info("Database connection initialized successfully");
                } catch (Exception e) {
                    logger.error("Failed to initialize database connection", e);
                }
            }
            
            // Create necessary directories
            createTestDirectories();
            
            isGlobalSetupDone = true;
            logger.info("=== Global Test Setup Completed ===");
        }
    }
    
    /**
     * Setup for UI tests
     */
    @Before(value = "@ui", order = 2)
    public void uiTestSetup(Scenario scenario) {
        logger.info("=== Starting UI Test Setup for Scenario: {} ===", scenario.getName());
        
        try {
            // Initialize WebDriver
            driver = driverFactory.getDriver();
            logger.info("WebDriver initialized successfully");
            
            // Navigate to base URL
            String baseUrl = configManager.getProperty("base.url");
            if (baseUrl != null) {
                driver.get(baseUrl);
                logger.info("Navigated to base URL: {}", baseUrl);
            }
            
            // Store driver in scenario context for step definitions
            scenario.attach(driver.toString(), "text/plain", "WebDriver Info");
            
        } catch (Exception e) {
            logger.error("Error during UI test setup", e);
            throw new RuntimeException("UI test setup failed", e);
        }
        
        logger.info("=== UI Test Setup Completed ===");
    }
    
    /**
     * Setup for API tests
     */
    @Before(value = "@api", order = 2)
    public void apiTestSetup(Scenario scenario) {
        logger.info("=== Starting API Test Setup for Scenario: {} ===", scenario.getName());
        
        try {
            // API setup is typically handled by the API classes themselves
            // This hook can be used for any API-specific setup
            String apiBaseUrl = configManager.getProperty("api.base.url");
            logger.info("API Base URL configured: {}", apiBaseUrl);
            
            // Store API info in scenario context
            scenario.attach(apiBaseUrl, "text/plain", "API Base URL");
            
        } catch (Exception e) {
            logger.error("Error during API test setup", e);
            throw new RuntimeException("API test setup failed", e);
        }
        
        logger.info("=== API Test Setup Completed ===");
    }
    
    /**
     * Setup for Database tests
     */
    @Before(value = "@db", order = 2)
    public void dbTestSetup(Scenario scenario) {
        logger.info("=== Starting Database Test Setup for Scenario: {} ===", scenario.getName());
        
        try {
            // Verify database connection
            if (DBUtil.getInstance().isConnectionValid()) {
                logger.info("Database connection verified successfully");
            } else {
                throw new RuntimeException("Database connection is not valid");
            }
            
            // Store DB info in scenario context
            String dbUrl = configManager.getProperty("db.url");
            scenario.attach(dbUrl, "text/plain", "Database URL");
            
        } catch (Exception e) {
            logger.error("Error during database test setup", e);
            throw new RuntimeException("Database test setup failed", e);
        }
        
        logger.info("=== Database Test Setup Completed ===");
    }
    
    /**
     * Cleanup after UI tests
     */
    @After(value = "@ui", order = 1)
    public void uiTestCleanup(Scenario scenario) {
        logger.info("=== Starting UI Test Cleanup for Scenario: {} ===", scenario.getName());
        
        try {
            if (driver != null) {
                // Take screenshot on failure
                if (scenario.isFailed()) {
                    takeScreenshot(scenario);
                }
                
                // Quit driver
                driverFactory.quitDriver();
                driver = null;
                logger.info("WebDriver quit successfully");
            }
            
        } catch (Exception e) {
            logger.error("Error during UI test cleanup", e);
        }
        
        logger.info("=== UI Test Cleanup Completed ===");
    }
    
    /**
     * Cleanup after API tests
     */
    @After(value = "@api", order = 1)
    public void apiTestCleanup(Scenario scenario) {
        logger.info("=== Starting API Test Cleanup for Scenario: {} ===", scenario.getName());
        
        try {
            // API cleanup is typically handled by the API classes themselves
            // This hook can be used for any API-specific cleanup
            logger.info("API test cleanup completed");
            
        } catch (Exception e) {
            logger.error("Error during API test cleanup", e);
        }
        
        logger.info("=== API Test Cleanup Completed ===");
    }
    
    /**
     * Cleanup after Database tests
     */
    @After(value = "@db", order = 1)
    public void dbTestCleanup(Scenario scenario) {
        logger.info("=== Starting Database Test Cleanup for Scenario: {} ===", scenario.getName());
        
        try {
            // Database cleanup is typically handled by the DBUtil class
            // This hook can be used for any database-specific cleanup
            logger.info("Database test cleanup completed");
            
        } catch (Exception e) {
            logger.error("Error during database test cleanup", e);
        }
        
        logger.info("=== Database Test Cleanup Completed ===");
    }
    
    /**
     * Global cleanup after all scenarios
     */
    @After(order = 1000)
    public void globalCleanup() {
        logger.info("=== Starting Global Test Cleanup ===");
        
        try {
            // Close all remaining drivers
            driverFactory.quitAllDrivers();
            logger.info("All WebDrivers closed");
            
            // Close database connections
            if (configManager.getBooleanProperty("db.enabled", false)) {
                try {
                    DBUtil.getInstance().closeAllConnections();
                    logger.info("Database connections closed");
                } catch (Exception e) {
                    logger.error("Error closing database connections", e);
                }
            }
            
        } catch (Exception e) {
            logger.error("Error during global cleanup", e);
        }
        
        logger.info("=== Global Test Cleanup Completed ===");
    }
    
    /**
     * Take screenshot and attach to scenario
     * @param scenario Cucumber scenario
     */
    private void takeScreenshot(Scenario scenario) {
        try {
            if (driver != null) {
                TakesScreenshot takesScreenshot = (TakesScreenshot) driver;
                byte[] screenshot = takesScreenshot.getScreenshotAs(OutputType.BYTES);
                
                // Attach screenshot to scenario
                scenario.attach(screenshot, "image/png", "Screenshot on Failure");
                
                // Save screenshot to file
                String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
                String fileName = String.format("screenshot_%s_%s.png", 
                    scenario.getName().replaceAll("[^a-zA-Z0-9]", "_"), timestamp);
                
                String screenshotDir = configManager.getProperty("screenshot.directory", "target/screenshots");
                createDirectoryIfNotExists(screenshotDir);
                
                String filePath = Paths.get(screenshotDir, fileName).toString();
                Files.write(Paths.get(filePath), screenshot);
                
                logger.info("Screenshot saved: {}", filePath);
            }
        } catch (Exception e) {
            logger.error("Error taking screenshot", e);
        }
    }
    
    /**
     * Create necessary test directories
     */
    private void createTestDirectories() {
        String[] directories = {
            configManager.getProperty("screenshot.directory", "target/screenshots"),
            configManager.getProperty("allure.results.directory", "target/allure-results"),
            configManager.getProperty("log.file.path", "target/logs"),
            configManager.getProperty("test.data.path", "src/test/resources/testdata")
        };
        
        for (String dir : directories) {
            createDirectoryIfNotExists(dir);
        }
    }
    
    /**
     * Create directory if it doesn't exist
     * @param dirPath Directory path
     */
    private void createDirectoryIfNotExists(String dirPath) {
        try {
            File dir = new File(dirPath);
            if (!dir.exists()) {
                boolean created = dir.mkdirs();
                if (created) {
                    logger.info("Created directory: {}", dirPath);
                } else {
                    logger.warn("Failed to create directory: {}", dirPath);
                }
            }
        } catch (Exception e) {
            logger.error("Error creating directory: {}", dirPath, e);
        }
    }
    
    /**
     * Get current WebDriver instance
     * @return WebDriver instance
     */
    public static WebDriver getDriver() {
        return DriverFactory.getInstance().getDriver();
    }
    
    /**
     * Get current environment
     * @return Current environment name
     */
    public static String getCurrentEnvironment() {
        return environmentManager.getCurrentEnvironment();
    }
    
    /**
     * Get configuration manager instance
     * @return ConfigManager instance
     */
    public static ConfigManager getConfigManager() {
        return configManager;
    }
    
    /**
     * Get environment manager instance
     * @return EnvironmentManager instance
     */
    public static EnvironmentManager getEnvironmentManager() {
        return environmentManager;
    }
}
