package com.automation.ui.pages;

import com.automation.config.LoggerManager;
import com.automation.ui.BasePage;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * Google Search Page Object
 * Handles Google search page interactions
 */
public class GoogleSearchPage extends BasePage {
    
    private static final Logger logger = LoggerManager.getLogger(GoogleSearchPage.class);
    
    // Page locators
    private static final By SEARCH_BOX = By.name("q");
    private static final By SEARCH_BUTTON = By.name("btnK");
    private static final By SEARCH_SUGGESTIONS = By.cssSelector("ul[role='listbox'] li");
    private static final By SEARCH_RESULTS = By.cssSelector("div#search div.g");
    private static final By SEARCH_RESULT_TITLES = By.cssSelector("div#search div.g h3");
    private static final By SEARCH_RESULT_LINKS = By.cssSelector("div#search div.g a[href]");
    private static final By SEARCH_RESULT_DESCRIPTIONS = By.cssSelector("div#search div.g span");
    private static final By GOOGLE_LOGO = By.cssSelector("img[alt='Google']");
    private static final By FEELING_LUCKY_BUTTON = By.name("btnI");
    private static final By SEARCH_RESULTS_CONTAINER = By.id("search");
    private static final By NO_RESULTS_MESSAGE = By.cssSelector("div#search div[role='heading']");
    
    public GoogleSearchPage(WebDriver driver) {
        super(driver);
        logger.info("GoogleSearchPage initialized");
    }
    
    /**
     * Navigate to Google homepage
     */
    public void navigateToGoogle() {
        logger.info("Navigating to Google homepage");
        navigateTo("https://www.google.com");
        waitForPageLoad();
        logger.info("Successfully navigated to Google homepage");
    }
    
    /**
     * Check if Google homepage is loaded
     * @return true if Google homepage is loaded
     */
    public boolean isGoogleHomepageLoaded() {
        try {
            boolean isLoaded = isElementDisplayed(GOOGLE_LOGO) && isElementDisplayed(SEARCH_BOX);
            logger.debug("Google homepage loaded: {}", isLoaded);
            return isLoaded;
        } catch (Exception e) {
            logger.error("Error checking if Google homepage is loaded", e);
            return false;
        }
    }
    
    /**
     * Enter search term in the search box
     * @param searchTerm Search term to enter
     */
    public void enterSearchTerm(String searchTerm) {
        logger.info("Entering search term: {}", searchTerm);
        clearAndType(SEARCH_BOX, searchTerm);
        logger.info("Search term entered: {}", searchTerm);
    }
    
    /**
     * Get text from search box
     * @return Text in search box
     */
    public String getSearchBoxText() {
        try {
            String text = getText(SEARCH_BOX);
            logger.debug("Search box text: {}", text);
            return text;
        } catch (Exception e) {
            logger.error("Error getting search box text", e);
            return "";
        }
    }
    
    /**
     * Clear search box
     */
    public void clearSearchBox() {
        logger.info("Clearing search box");
        clear(SEARCH_BOX);
        logger.info("Search box cleared");
    }
    
    /**
     * Check if search box is empty
     * @return true if search box is empty
     */
    public boolean isSearchBoxEmpty() {
        try {
            String text = getSearchBoxText();
            boolean isEmpty = text == null || text.trim().isEmpty();
            logger.debug("Search box is empty: {}", isEmpty);
            return isEmpty;
        } catch (Exception e) {
            logger.error("Error checking if search box is empty", e);
            return false;
        }
    }
    
    /**
     * Click search button
     */
    public void clickSearchButton() {
        logger.info("Clicking search button");
        smartClick(SEARCH_BUTTON);
        waitForPageLoad();
        logger.info("Search button clicked");
    }
    
    /**
     * Click "I'm Feeling Lucky" button
     */
    public void clickFeelingLuckyButton() {
        logger.info("Clicking 'I'm Feeling Lucky' button");
        smartClick(FEELING_LUCKY_BUTTON);
        waitForPageLoad();
        logger.info("'I'm Feeling Lucky' button clicked");
    }
    
    /**
     * Press Enter key in search box
     */
    public void pressEnterInSearchBox() {
        logger.info("Pressing Enter in search box");
        pressEnter(SEARCH_BOX);
        waitForPageLoad();
        logger.info("Enter key pressed in search box");
    }
    
    /**
     * Check if search suggestions are displayed
     * @return true if search suggestions are displayed
     */
    public boolean areSearchSuggestionsDisplayed() {
        try {
            boolean areDisplayed = isElementDisplayed(SEARCH_SUGGESTIONS);
            logger.debug("Search suggestions displayed: {}", areDisplayed);
            return areDisplayed;
        } catch (Exception e) {
            logger.error("Error checking if search suggestions are displayed", e);
            return false;
        }
    }
    
    /**
     * Get search suggestions
     * @return List of search suggestion texts
     */
    public List<String> getSearchSuggestions() {
        try {
            List<WebElement> suggestionElements = findElements(SEARCH_SUGGESTIONS);
            List<String> suggestions = suggestionElements.stream()
                    .map(WebElement::getText)
                    .toList();
            logger.debug("Found {} search suggestions", suggestions.size());
            return suggestions;
        } catch (Exception e) {
            logger.error("Error getting search suggestions", e);
            return List.of();
        }
    }
    
    /**
     * Click on a search suggestion
     * @param suggestionText Text of the suggestion to click
     */
    public void clickSearchSuggestion(String suggestionText) {
        logger.info("Clicking search suggestion: {}", suggestionText);
        try {
            List<WebElement> suggestions = findElements(SEARCH_SUGGESTIONS);
            for (WebElement suggestion : suggestions) {
                if (suggestion.getText().contains(suggestionText)) {
                    smartClick(suggestion);
                    waitForPageLoad();
                    logger.info("Clicked search suggestion: {}", suggestionText);
                    return;
                }
            }
            logger.warn("Search suggestion not found: {}", suggestionText);
        } catch (Exception e) {
            logger.error("Error clicking search suggestion: {}", suggestionText, e);
        }
    }
    
    /**
     * Check if search results are displayed
     * @return true if search results are displayed
     */
    public boolean areSearchResultsDisplayed() {
        try {
            boolean areDisplayed = isElementDisplayed(SEARCH_RESULTS_CONTAINER) && 
                                 findElements(SEARCH_RESULTS).size() > 0;
            logger.debug("Search results displayed: {}", areDisplayed);
            return areDisplayed;
        } catch (Exception e) {
            logger.error("Error checking if search results are displayed", e);
            return false;
        }
    }
    
    /**
     * Check if search results page is loaded
     * @return true if search results page is loaded
     */
    public boolean isSearchResultsPageLoaded() {
        try {
            boolean isLoaded = areSearchResultsDisplayed() || isElementDisplayed(NO_RESULTS_MESSAGE);
            logger.debug("Search results page loaded: {}", isLoaded);
            return isLoaded;
        } catch (Exception e) {
            logger.error("Error checking if search results page is loaded", e);
            return false;
        }
    }
    
    /**
     * Get count of search results
     * @return Number of search results
     */
    public int getSearchResultCount() {
        try {
            List<WebElement> results = findElements(SEARCH_RESULTS);
            int count = results.size();
            logger.debug("Search result count: {}", count);
            return count;
        } catch (Exception e) {
            logger.error("Error getting search result count", e);
            return 0;
        }
    }
    
    /**
     * Get search result titles
     * @return List of search result titles
     */
    public List<String> getSearchResultTitles() {
        try {
            List<WebElement> titleElements = findElements(SEARCH_RESULT_TITLES);
            List<String> titles = titleElements.stream()
                    .map(WebElement::getText)
                    .toList();
            logger.debug("Found {} search result titles", titles.size());
            return titles;
        } catch (Exception e) {
            logger.error("Error getting search result titles", e);
            return List.of();
        }
    }
    
    /**
     * Get search result links
     * @return List of search result URLs
     */
    public List<String> getSearchResultLinks() {
        try {
            List<WebElement> linkElements = findElements(SEARCH_RESULT_LINKS);
            List<String> links = linkElements.stream()
                    .map(element -> element.getAttribute("href"))
                    .toList();
            logger.debug("Found {} search result links", links.size());
            return links;
        } catch (Exception e) {
            logger.error("Error getting search result links", e);
            return List.of();
        }
    }
    
    /**
     * Get search result descriptions
     * @return List of search result descriptions
     */
    public List<String> getSearchResultDescriptions() {
        try {
            List<WebElement> descriptionElements = findElements(SEARCH_RESULT_DESCRIPTIONS);
            List<String> descriptions = descriptionElements.stream()
                    .map(WebElement::getText)
                    .toList();
            logger.debug("Found {} search result descriptions", descriptions.size());
            return descriptions;
        } catch (Exception e) {
            logger.error("Error getting search result descriptions", e);
            return List.of();
        }
    }
    
    /**
     * Check if a specific search result is present
     * @param resultText Text to search for in results
     * @return true if result is found
     */
    public boolean isSearchResultPresent(String resultText) {
        try {
            List<String> titles = getSearchResultTitles();
            List<String> descriptions = getSearchResultDescriptions();
            
            boolean foundInTitles = titles.stream().anyMatch(title -> 
                title.toLowerCase().contains(resultText.toLowerCase()));
            boolean foundInDescriptions = descriptions.stream().anyMatch(description -> 
                description.toLowerCase().contains(resultText.toLowerCase()));
            
            boolean isPresent = foundInTitles || foundInDescriptions;
            logger.debug("Search result '{}' present: {}", resultText, isPresent);
            return isPresent;
        } catch (Exception e) {
            logger.error("Error checking if search result is present: {}", resultText, e);
            return false;
        }
    }
    
    /**
     * Click on a specific search result by index
     * @param resultIndex Index of the result to click (1-based)
     */
    public void clickSearchResult(int resultIndex) {
        logger.info("Clicking search result number: {}", resultIndex);
        try {
            List<WebElement> results = findElements(SEARCH_RESULTS);
            if (resultIndex > 0 && resultIndex <= results.size()) {
                WebElement result = results.get(resultIndex - 1);
                WebElement link = result.findElement(By.cssSelector("a[href]"));
                smartClick(link);
                waitForPageLoad();
                logger.info("Clicked search result number: {}", resultIndex);
            } else {
                logger.warn("Invalid search result index: {}", resultIndex);
            }
        } catch (Exception e) {
            logger.error("Error clicking search result number: {}", resultIndex, e);
        }
    }
    
    /**
     * Click on a search result containing specific text
     * @param resultText Text that the result should contain
     */
    public void clickSearchResultContaining(String resultText) {
        logger.info("Clicking search result containing: {}", resultText);
        try {
            List<WebElement> results = findElements(SEARCH_RESULTS);
            for (WebElement result : results) {
                String resultTitle = result.findElement(By.cssSelector("h3")).getText();
                if (resultTitle.toLowerCase().contains(resultText.toLowerCase())) {
                    WebElement link = result.findElement(By.cssSelector("a[href]"));
                    smartClick(link);
                    waitForPageLoad();
                    logger.info("Clicked search result containing: {}", resultText);
                    return;
                }
            }
            logger.warn("Search result containing '{}' not found", resultText);
        } catch (Exception e) {
            logger.error("Error clicking search result containing: {}", resultText, e);
        }
    }
    
    /**
     * Get the current page title
     * @return Page title
     */
    public String getPageTitle() {
        try {
            String title = driver.getTitle();
            logger.debug("Page title: {}", title);
            return title;
        } catch (Exception e) {
            logger.error("Error getting page title", e);
            return "";
        }
    }
    
    /**
     * Get the current URL
     * @return Current URL
     */
    public String getCurrentUrl() {
        try {
            String url = driver.getCurrentUrl();
            logger.debug("Current URL: {}", url);
            return url;
        } catch (Exception e) {
            logger.error("Error getting current URL", e);
            return "";
        }
    }
    
    /**
     * Wait for search results to load
     */
    public void waitForSearchResults() {
        logger.info("Waiting for search results to load");
        try {
            waitForVisible(SEARCH_RESULTS_CONTAINER, 10);
            logger.info("Search results loaded");
        } catch (Exception e) {
            logger.error("Error waiting for search results", e);
        }
    }
    
    /**
     * Perform a complete search operation
     * @param searchTerm Search term
     * @return true if search was successful
     */
    public boolean performSearch(String searchTerm) {
        logger.info("Performing complete search for: {}", searchTerm);
        try {
            enterSearchTerm(searchTerm);
            clickSearchButton();
            waitForSearchResults();
            boolean success = areSearchResultsDisplayed();
            logger.info("Search completed successfully: {}", success);
            return success;
        } catch (Exception e) {
            logger.error("Error performing search for: {}", searchTerm, e);
            return false;
        }
    }
}
