package com.automation.core;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.safari.SafariDriver;
import org.openqa.selenium.safari.SafariOptions;
import org.openqa.selenium.remote.RemoteWebDriver;

import java.net.URL;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Singleton DriverFactory for managing WebDriver instances
 * Supports multiple browsers, OS, parallel execution, and fallback mechanisms
 */
public class DriverFactory {
    private static final Logger logger = LoggerManager.getInstance().getLogger(DriverFactory.class);
    private static DriverFactory instance;
    private final ConcurrentMap<String, WebDriver> drivers;
    private final ConfigManager configManager;
    
    private DriverFactory() {
        drivers = new ConcurrentHashMap<>();
        configManager = ConfigManager.getInstance();
    }
    
    public static synchronized DriverFactory getInstance() {
        if (instance == null) {
            instance = new DriverFactory();
        }
        return instance;
    }
    
    /**
     * Get WebDriver instance for current thread
     */
    public WebDriver getDriver() {
        String threadId = Thread.currentThread().getName();
        return drivers.computeIfAbsent(threadId, k -> createDriver());
    }
    
    /**
     * Create new WebDriver instance
     */
    private WebDriver createDriver() {
        String browser = configManager.getProperty("browser", "chrome");
        boolean headless = configManager.getBooleanProperty("headless", false);
        boolean remote = configManager.getBooleanProperty("remote", false);
        
        logger.info("Creating WebDriver for browser: {}, headless: {}, remote: {}", browser, headless, remote);
        
        try {
            WebDriver driver;
            
            if (remote) {
                driver = createRemoteDriver(browser, headless);
            } else {
                driver = createLocalDriver(browser, headless);
            }
            
            // Configure driver
            configureDriver(driver);
            logger.info("WebDriver created successfully for browser: {}", browser);
            
            return driver;
            
        } catch (Exception e) {
            logger.error("Failed to create WebDriver for browser: {}", browser, e);
            throw new RuntimeException("WebDriver creation failed", e);
        }
    }
    
    /**
     * Create local WebDriver instance
     */
    private WebDriver createLocalDriver(String browser, boolean headless) {
        switch (browser.toLowerCase()) {
            case "chrome":
                return createChromeDriver(headless);
            case "firefox":
                return createFirefoxDriver(headless);
            case "edge":
                return createEdgeDriver(headless);
            case "safari":
                return createSafariDriver(headless);
            default:
                logger.warn("Unsupported browser: {}, falling back to Chrome", browser);
                return createChromeDriver(headless);
        }
    }
    
    /**
     * Create Chrome WebDriver
     */
    private WebDriver createChromeDriver(boolean headless) {
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        
        if (headless) {
            options.addArguments("--headless");
        }
        
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--disable-gpu");
        options.addArguments("--window-size=1920,1080");
        
        return new ChromeDriver(options);
    }
    
    /**
     * Create Firefox WebDriver
     */
    private WebDriver createFirefoxDriver(boolean headless) {
        WebDriverManager.firefoxdriver().setup();
        FirefoxOptions options = new FirefoxOptions();
        
        if (headless) {
            options.addArguments("--headless");
        }
        
        return new FirefoxDriver(options);
    }
    
    /**
     * Create Edge WebDriver
     */
    private WebDriver createEdgeDriver(boolean headless) {
        WebDriverManager.edgedriver().setup();
        EdgeOptions options = new EdgeOptions();
        
        if (headless) {
            options.addArguments("--headless");
        }
        
        return new EdgeDriver(options);
    }
    
    /**
     * Create Safari WebDriver
     */
    private WebDriver createSafariDriver(boolean headless) {
        if (headless) {
            logger.warn("Safari headless mode not supported, using normal mode");
        }
        
        SafariOptions options = new SafariOptions();
        return new SafariDriver(options);
    }
    
    /**
     * Create remote WebDriver instance
     */
    private WebDriver createRemoteDriver(String browser, boolean headless) {
        try {
            String hubUrl = configManager.getProperty("selenium.hub.url");
            URL hub = new URL(hubUrl);
            
            org.openqa.selenium.Capabilities capabilities;
            switch (browser.toLowerCase()) {
                case "chrome":
                    capabilities = new ChromeOptions();
                    break;
                case "firefox":
                    capabilities = new FirefoxOptions();
                    break;
                case "edge":
                    capabilities = new EdgeOptions();
                    break;
                default:
                    capabilities = new ChromeOptions();
            }
            
            return new RemoteWebDriver(hub, capabilities);
            
        } catch (Exception e) {
            logger.error("Failed to create remote WebDriver", e);
            throw new RuntimeException("Remote WebDriver creation failed", e);
        }
    }
    
    /**
     * Configure WebDriver with common settings
     */
    private void configureDriver(WebDriver driver) {
        int implicitWait = configManager.getIntProperty("implicit.wait", 10);
        int pageLoadTimeout = configManager.getIntProperty("page.load.timeout", 30);
        int scriptTimeout = configManager.getIntProperty("script.timeout", 30);
        
        driver.manage().timeouts().implicitlyWait(java.time.Duration.ofSeconds(implicitWait));
        driver.manage().timeouts().pageLoadTimeout(java.time.Duration.ofSeconds(pageLoadTimeout));
        driver.manage().timeouts().scriptTimeout(java.time.Duration.ofSeconds(scriptTimeout));
        
        driver.manage().window().maximize();
    }
    
    /**
     * Quit WebDriver for current thread
     */
    public void quitDriver() {
        String threadId = Thread.currentThread().getName();
        WebDriver driver = drivers.get(threadId);
        
        if (driver != null) {
            try {
                driver.quit();
                drivers.remove(threadId);
                logger.info("WebDriver quit successfully for thread: {}", threadId);
            } catch (Exception e) {
                logger.error("Error quitting WebDriver for thread: {}", threadId, e);
            }
        }
    }
    
    /**
     * Quit all WebDriver instances
     */
    public void quitAllDrivers() {
        drivers.forEach((threadId, driver) -> {
            try {
                driver.quit();
                logger.info("WebDriver quit for thread: {}", threadId);
            } catch (Exception e) {
                logger.error("Error quitting WebDriver for thread: {}", threadId, e);
            }
        });
        drivers.clear();
        logger.info("All WebDrivers quit successfully");
    }
    
    /**
     * Get current WebDriver without creating new one
     */
    public WebDriver getCurrentDriver() {
        String threadId = Thread.currentThread().getName();
        return drivers.get(threadId);
    }
    
    /**
     * Check if driver exists for current thread
     */
    public boolean hasDriver() {
        String threadId = Thread.currentThread().getName();
        return drivers.containsKey(threadId);
    }
    
    /**
     * Get total number of active drivers
     */
    public int getActiveDriverCount() {
        return drivers.size();
    }
}
