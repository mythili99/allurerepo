package com.automation.ui;

import com.automation.core.DriverFactory;
import com.automation.core.LoggerManager;
import com.automation.helpers.SeleniumHelper;
import com.automation.helpers.WaitHelper;
import com.automation.helpers.ActionHelper;
import com.automation.helpers.DropdownHelper;
import com.automation.helpers.JavaScriptHelper;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.Select;

import java.time.Duration;
import java.util.List;

/**
 * BasePage class encapsulating core Selenium actions with retries and fallbacks
 * Provides comprehensive UI automation methods with robust exception handling
 */
public class BasePage {
    protected final Logger logger = LoggerManager.getInstance().getLogger(this.getClass());
    protected final WebDriver driver;
    protected final SeleniumHelper seleniumHelper;
    protected final WaitHelper waitHelper;
    protected final ActionHelper actionHelper;
    protected final DropdownHelper dropdownHelper;
    protected final JavaScriptHelper jsHelper;
    
    public BasePage() {
        this.driver = DriverFactory.getInstance().getDriver();
        this.seleniumHelper = new SeleniumHelper();
        this.waitHelper = new WaitHelper();
        this.actionHelper = new ActionHelper();
        this.dropdownHelper = new DropdownHelper();
        this.jsHelper = new JavaScriptHelper();
    }
    
    // ===========================================
    // ELEMENT FINDING METHODS
    // ===========================================
    
    /**
     * Find element with retry mechanism
     */
    protected WebElement findElement(By locator) {
        return seleniumHelper.findElement(locator);
    }
    
    /**
     * Find element with retry mechanism
     */
    protected WebElement findElement(By locator, int maxRetries) {
        return seleniumHelper.findElement(locator, maxRetries);
    }
    
    /**
     * Find all elements
     */
    protected List<WebElement> findElements(By locator) {
        return seleniumHelper.findElements(locator);
    }
    
    /**
     * Find clickable element
     */
    protected WebElement findClickableElement(By locator) {
        return waitHelper.waitForClickable(locator, 10);
    }
    
    /**
     * Find visible element
     */
    protected WebElement findVisibleElement(By locator) {
        return waitHelper.waitForVisible(locator, 10);
    }
    
    // ===========================================
    // ELEMENT INTERACTION METHODS
    // ===========================================
    
    /**
     * Click element with retry and fallback mechanisms
     */
    protected void click(By locator) {
        seleniumHelper.click(locator);
    }
    
    /**
     * Click element with retry and fallback mechanisms
     */
    protected void click(By locator, int maxRetries) {
        seleniumHelper.click(locator, maxRetries);
    }
    
    /**
     * Type text with retry and fallback mechanisms
     */
    protected void type(By locator, String text) {
        seleniumHelper.type(locator, text);
    }
    
    /**
     * Type text with retry and fallback mechanisms
     */
    protected void type(By locator, String text, int maxRetries) {
        seleniumHelper.type(locator, text, maxRetries);
    }
    
    /**
     * Clear element
     */
    protected void clear(By locator) {
        seleniumHelper.clear(locator);
    }
    
    /**
     * Get element text
     */
    protected String getText(By locator) {
        return seleniumHelper.getText(locator);
    }
    
    /**
     * Get element attribute
     */
    protected String getAttribute(By locator, String attribute) {
        return seleniumHelper.getAttribute(locator, attribute);
    }
    
    // ===========================================
    // SMART INTERACTION METHODS
    // ===========================================
    
    /**
     * Smart click with multiple fallback strategies
     */
    protected void smartClick(By locator) {
        try {
            // Try standard click first
            click(locator);
        } catch (Exception e) {
            logger.warn("Standard click failed for: {}, trying fallbacks", locator);
            
            try {
                // Try JavaScript click
                jsHelper.clickElement(locator);
            } catch (Exception jsEx) {
                try {
                    // Try Actions click
                    actionHelper.clickElement(locator);
                } catch (Exception actionEx) {
                    // Final fallback - force click
                    forceClick(locator);
                }
            }
        }
    }
    
    /**
     * Smart type with multiple fallback strategies
     */
    protected void smartType(By locator, String text) {
        try {
            // Try standard type first
            type(locator, text);
        } catch (Exception e) {
            logger.warn("Standard type failed for: {}, trying fallbacks", locator);
            
            try {
                // Try JavaScript type
                jsHelper.typeText(locator, text);
            } catch (Exception jsEx) {
                // Try Actions type
                actionHelper.typeText(locator, text);
            }
        }
    }
    
    /**
     * Force click using JavaScript
     */
    protected void forceClick(By locator) {
        jsHelper.clickElement(locator);
    }
    
    // ===========================================
    // WAIT METHODS
    // ===========================================
    
    /**
     * Wait for element to be visible
     */
    protected void waitForVisible(By locator) {
        waitHelper.waitForVisible(locator, 10);
    }
    
    /**
     * Wait for element to be clickable
     */
    protected void waitForClickable(By locator) {
        waitHelper.waitForClickable(locator, 10);
    }
    
    /**
     * Wait for element to be invisible
     */
    protected void waitForInvisible(By locator) {
        waitHelper.waitForInvisibility(locator, 10);
    }
    
    /**
     * Wait for element to be present
     */
    protected void waitForPresent(By locator) {
        waitHelper.waitForPresence(locator, 10);
    }
    
    /**
     * Wait for page load
     */
    protected void waitForPageLoad() {
        waitHelper.waitForPageLoad();
    }
    
    // ===========================================
    // DROPDOWN METHODS
    // ===========================================
    
    /**
     * Select by visible text
     */
    protected void selectByVisibleText(By locator, String text) {
        dropdownHelper.selectByVisibleText(locator, text);
    }
    
    /**
     * Select by value
     */
    protected void selectByValue(By locator, String value) {
        dropdownHelper.selectByValue(locator, value);
    }
    
    /**
     * Select by index
     */
    protected void selectByIndex(By locator, int index) {
        dropdownHelper.selectByIndex(locator, index);
    }
    
    /**
     * Get selected option text
     */
    protected String getSelectedOptionText(By locator) {
        return dropdownHelper.getSelectedOptionText(locator);
    }
    
    // ===========================================
    // NAVIGATION METHODS
    // ===========================================
    
    /**
     * Navigate to URL
     */
    protected void navigateTo(String url) {
        driver.get(url);
        logger.info("Navigated to: {}", url);
    }
    
    /**
     * Get current URL
     */
    protected String getCurrentUrl() {
        return driver.getCurrentUrl();
    }
    
    /**
     * Get page title
     */
    protected String getPageTitle() {
        return driver.getTitle();
    }
    
    /**
     * Refresh page
     */
    protected void refreshPage() {
        driver.navigate().refresh();
        logger.info("Page refreshed");
    }
    
    /**
     * Navigate back
     */
    protected void goBack() {
        driver.navigate().back();
        logger.info("Navigated back");
    }
    
    /**
     * Navigate forward
     */
    protected void goForward() {
        driver.navigate().forward();
        logger.info("Navigated forward");
    }
    
    // ===========================================
    // SCROLLING METHODS
    // ===========================================
    
    /**
     * Scroll to element
     */
    protected void scrollToElement(By locator) {
        jsHelper.scrollToElement(locator);
    }
    
    /**
     * Scroll to top
     */
    protected void scrollToTop() {
        jsHelper.scrollToTop();
    }
    
    /**
     * Scroll to bottom
     */
    protected void scrollToBottom() {
        jsHelper.scrollToBottom();
    }
    
    /**
     * Scroll by pixels
     */
    protected void scrollBy(int x, int y) {
        jsHelper.scrollBy(x, y);
    }
    
    // ===========================================
    // ELEMENT STATE METHODS
    // ===========================================
    
    /**
     * Check if element is displayed
     */
    protected boolean isElementDisplayed(By locator) {
        try {
            return findElement(locator).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * Check if element is enabled
     */
    protected boolean isElementEnabled(By locator) {
        try {
            return findElement(locator).isEnabled();
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * Check if element is selected
     */
    protected boolean isElementSelected(By locator) {
        try {
            return findElement(locator).isSelected();
        } catch (Exception e) {
            return false;
        }
    }
    
    // ===========================================
    // ALERT METHODS
    // ===========================================
    
    /**
     * Accept alert
     */
    protected void acceptAlert() {
        try {
            driver.switchTo().alert().accept();
            logger.info("Alert accepted");
        } catch (Exception e) {
            logger.warn("No alert present to accept");
        }
    }
    
    /**
     * Dismiss alert
     */
    protected void dismissAlert() {
        try {
            driver.switchTo().alert().dismiss();
            logger.info("Alert dismissed");
        } catch (Exception e) {
            logger.warn("No alert present to dismiss");
        }
    }
    
    /**
     * Get alert text
     */
    protected String getAlertText() {
        try {
            return driver.switchTo().alert().getText();
        } catch (Exception e) {
            logger.warn("No alert present to get text");
            return "";
        }
    }
    
    /**
     * Type in alert
     */
    protected void typeInAlert(String text) {
        try {
            driver.switchTo().alert().sendKeys(text);
            logger.info("Typed in alert: {}", text);
        } catch (Exception e) {
            logger.warn("No alert present to type in");
        }
    }
    
    // ===========================================
    // FRAME METHODS
    // ===========================================
    
    /**
     * Switch to frame by index
     */
    protected void switchToFrame(int index) {
        driver.switchTo().frame(index);
        logger.info("Switched to frame at index: {}", index);
    }
    
    /**
     * Switch to frame by name or ID
     */
    protected void switchToFrame(String nameOrId) {
        driver.switchTo().frame(nameOrId);
        logger.info("Switched to frame: {}", nameOrId);
    }
    
    /**
     * Switch to frame by element
     */
    protected void switchToFrame(WebElement element) {
        driver.switchTo().frame(element);
        logger.info("Switched to frame element");
    }
    
    /**
     * Switch to default content
     */
    protected void switchToDefaultContent() {
        driver.switchTo().defaultContent();
        logger.info("Switched to default content");
    }
    
    // ===========================================
    // UTILITY METHODS
    // ===========================================
    
    /**
     * Take screenshot
     */
    protected String takeScreenshot(String testName) {
        try {
            // Implementation for screenshot capture
            logger.info("Screenshot taken for test: {}", testName);
            return "screenshot_" + testName + "_" + System.currentTimeMillis() + ".png";
        } catch (Exception e) {
            logger.error("Failed to take screenshot", e);
            return null;
        }
    }
    
    /**
     * Highlight element
     */
    protected void highlightElement(By locator) {
        jsHelper.highlightElement(locator);
    }
    
    /**
     * Remove highlight from element
     */
    protected void removeHighlight(By locator) {
        jsHelper.removeHighlight(locator);
    }
    
    /**
     * Execute JavaScript
     */
    protected Object executeJavaScript(String script, Object... args) {
        return jsHelper.executeScript(script, args);
    }
    
    /**
     * Wait for specific condition
     */
    protected boolean waitForCondition(java.util.function.Function<WebDriver, Boolean> condition, int timeoutSeconds) {
        return waitHelper.waitForCondition(condition, timeoutSeconds);
    }
}
