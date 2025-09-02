package com.automation.core;

import org.apache.logging.log4j.Logger;

/**
 * Singleton DBConfig for managing database connection properties
 * Provides centralized database configuration management
 */
public class DBConfig {
    private static final Logger logger = LoggerManager.getInstance().getLogger(DBConfig.class);
    private static DBConfig instance;
    private final ConfigManager configManager;
    
    private DBConfig() {
        configManager = ConfigManager.getInstance();
    }
    
    public static synchronized DBConfig getInstance() {
        if (instance == null) {
            instance = new DBConfig();
        }
        return instance;
    }
    
    /**
     * Get database URL
     */
    public String getDatabaseUrl() {
        return configManager.getProperty("db.url");
    }
    
    /**
     * Get database username
     */
    public String getDatabaseUsername() {
        return configManager.getProperty("db.username");
    }
    
    /**
     * Get database password
     */
    public String getDatabasePassword() {
        return configManager.getProperty("db.password");
    }
    
    /**
     * Get database driver class
     */
    public String getDatabaseDriver() {
        return configManager.getProperty("db.driver", "com.mysql.cj.jdbc.Driver");
    }
    
    /**
     * Get connection pool size
     */
    public int getConnectionPoolSize() {
        return configManager.getIntProperty("db.pool.size", 10);
    }
    
    /**
     * Get connection timeout
     */
    public int getConnectionTimeout() {
        return configManager.getIntProperty("db.connection.timeout", 30);
    }
    
    /**
     * Get idle timeout
     */
    public int getIdleTimeout() {
        return configManager.getIntProperty("db.idle.timeout", 600);
    }
    
    /**
     * Get max lifetime
     */
    public int getMaxLifetime() {
        return configManager.getIntProperty("db.max.lifetime", 1800);
    }
    
    /**
     * Check if database is enabled
     */
    public boolean isDatabaseEnabled() {
        return configManager.getBooleanProperty("db.enabled", false);
    }
    
    /**
     * Get all database properties as string
     */
    public String getDatabaseInfo() {
        return String.format("Database: %s, Pool: %d, Timeout: %d", 
            getDatabaseUrl(), getConnectionPoolSize(), getConnectionTimeout());
    }
}
