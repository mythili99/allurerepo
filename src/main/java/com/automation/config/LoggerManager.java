package com.automation.config;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.core.config.Configurator;

/**
 * Singleton LoggerManager for centralized logging management
 * Provides consistent logging across the framework
 */
public class LoggerManager {
    private static LoggerManager instance;
    private static final String LOG_CONFIG_FILE = "log4j2.xml";
    
    private LoggerManager() {
        initializeLogging();
    }
    
    public static synchronized LoggerManager getInstance() {
        if (instance == null) {
            instance = new LoggerManager();
        }
        return instance;
    }
    
    /**
     * Initialize logging configuration
     */
    private void initializeLogging() {
        try {
            // Load log4j2 configuration if available
            if (getClass().getClassLoader().getResource(LOG_CONFIG_FILE) != null) {
                Configurator.initialize(LOG_CONFIG_FILE);
            }
        } catch (Exception e) {
            System.err.println("Warning: Could not initialize custom logging configuration: " + e.getMessage());
        }
    }
    
    /**
     * Get logger for a class
     */
    public static Logger getLogger(Class<?> clazz) {
        return LogManager.getLogger(clazz);
    }
    
    /**
     * Get logger by name
     */
    public Logger getLogger(String name) {
        return LogManager.getLogger(name);
    }
    
    /**
     * Get root logger
     */
    public Logger getRootLogger() {
        return LogManager.getRootLogger();
    }
    
    /**
     * Shutdown logging system
     */
    public void shutdown() {
        LogManager.shutdown();
    }
}
