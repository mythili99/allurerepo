package com.automation.stepdefinitions.ui;

import com.automation.config.LoggerManager;
import com.automation.hooks.Hooks;
import com.automation.ui.pages.GoogleSearchPage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;

import java.util.List;
import java.util.Map;

/**
 * Step definitions for Google Search UI tests
 * Handles Google search functionality testing
 */
public class GoogleSearchStepDefinitions {
    
    private static final Logger logger = LoggerManager.getLogger(GoogleSearchStepDefinitions.class);
    private final WebDriver driver;
    private GoogleSearchPage googleSearchPage;
    
    public GoogleSearchStepDefinitions() {
        this.driver = Hooks.getDriver();
        this.googleSearchPage = new GoogleSearchPage(driver);
    }
    
    /**
     * User navigates to Google homepage
     */
    @Given("I am on the Google homepage")
    public void i_am_on_the_google_homepage() {
        logger.info("Navigating to Google homepage");
        googleSearchPage.navigateToGoogle();
        Assert.assertTrue("Google homepage should be loaded", googleSearchPage.isGoogleHomepageLoaded());
        logger.info("Successfully navigated to Google homepage");
    }
    
    /**
     * User searches for a specific term
     * @param searchTerm Search term to enter
     */
    @When("I search for {string}")
    public void i_search_for(String searchTerm) {
        logger.info("Searching for: {}", searchTerm);
        googleSearchPage.enterSearchTerm(searchTerm);
        googleSearchPage.clickSearchButton();
        logger.info("Search completed for: {}", searchTerm);
    }
    
    /**
     * User searches for a term from test data
     * @param dataTable Test data containing search information
     */
    @When("I search using the following data:")
    public void i_search_using_the_following_data(io.cucumber.datatable.DataTable dataTable) {
        List<Map<String, String>> searchData = dataTable.asMaps(String.class, String.class);
        
        for (Map<String, String> data : searchData) {
            String searchTerm = data.get("searchTerm");
            String expectedResult = data.get("expectedResult");
            
            logger.info("Searching for: {} (expected: {})", searchTerm, expectedResult);
            
            // Perform search
            googleSearchPage.enterSearchTerm(searchTerm);
            googleSearchPage.clickSearchButton();
            
            // Verify results
            if (expectedResult != null && !expectedResult.isEmpty()) {
                Assert.assertTrue("Search results should contain: " + expectedResult,
                    googleSearchPage.isSearchResultPresent(expectedResult));
            }
            
            // Navigate back to homepage for next search
            googleSearchPage.navigateToGoogle();
        }
    }
    
    /**
     * User clicks on the search button
     */
    @When("I click the search button")
    public void i_click_the_search_button() {
        logger.info("Clicking search button");
        googleSearchPage.clickSearchButton();
        logger.info("Search button clicked");
    }
    
    /**
     * User presses Enter key in search box
     */
    @When("I press Enter in the search box")
    public void i_press_enter_in_the_search_box() {
        logger.info("Pressing Enter in search box");
        googleSearchPage.pressEnterInSearchBox();
        logger.info("Enter key pressed in search box");
    }
    
    /**
     * User enters search term in the search box
     * @param searchTerm Search term to enter
     */
    @When("I enter {string} in the search box")
    public void i_enter_in_the_search_box(String searchTerm) {
        logger.info("Entering search term: {}", searchTerm);
        googleSearchPage.enterSearchTerm(searchTerm);
        logger.info("Search term entered: {}", searchTerm);
    }
    
    /**
     * User clears the search box
     */
    @When("I clear the search box")
    public void i_clear_the_search_box() {
        logger.info("Clearing search box");
        googleSearchPage.clearSearchBox();
        logger.info("Search box cleared");
    }
    
    /**
     * Verify that search results are displayed
     */
    @Then("I should see search results")
    public void i_should_see_search_results() {
        logger.info("Verifying search results are displayed");
        Assert.assertTrue("Search results should be displayed", googleSearchPage.areSearchResultsDisplayed());
        logger.info("Search results are displayed successfully");
    }
    
    /**
     * Verify that no search results are displayed
     */
    @Then("I should see no search results")
    public void i_should_see_no_search_results() {
        logger.info("Verifying no search results are displayed");
        Assert.assertFalse("No search results should be displayed", googleSearchPage.areSearchResultsDisplayed());
        logger.info("No search results are displayed as expected");
    }
    
    /**
     * Verify that search results contain specific text
     * @param expectedText Expected text in search results
     */
    @Then("I should see search results containing {string}")
    public void i_should_see_search_results_containing(String expectedText) {
        logger.info("Verifying search results contain: {}", expectedText);
        Assert.assertTrue("Search results should contain: " + expectedText,
            googleSearchPage.isSearchResultPresent(expectedText));
        logger.info("Search results contain expected text: {}", expectedText);
    }
    
    /**
     * Verify that search results do not contain specific text
     * @param unexpectedText Text that should not be in search results
     */
    @Then("I should not see search results containing {string}")
    public void i_should_not_see_search_results_containing(String unexpectedText) {
        logger.info("Verifying search results do not contain: {}", unexpectedText);
        Assert.assertFalse("Search results should not contain: " + unexpectedText,
            googleSearchPage.isSearchResultPresent(unexpectedText));
        logger.info("Search results do not contain unexpected text: {}", unexpectedText);
    }
    
    /**
     * Verify that the search box is empty
     */
    @Then("the search box should be empty")
    public void the_search_box_should_be_empty() {
        logger.info("Verifying search box is empty");
        Assert.assertTrue("Search box should be empty", googleSearchPage.isSearchBoxEmpty());
        logger.info("Search box is empty as expected");
    }
    
    /**
     * Verify that the search box contains specific text
     * @param expectedText Expected text in search box
     */
    @Then("the search box should contain {string}")
    public void the_search_box_should_contain(String expectedText) {
        logger.info("Verifying search box contains: {}", expectedText);
        Assert.assertEquals("Search box should contain: " + expectedText,
            expectedText, googleSearchPage.getSearchBoxText());
        logger.info("Search box contains expected text: {}", expectedText);
    }
    
    /**
     * Verify that the page title contains specific text
     * @param expectedTitle Expected text in page title
     */
    @Then("the page title should contain {string}")
    public void the_page_title_should_contain(String expectedTitle) {
        logger.info("Verifying page title contains: {}", expectedTitle);
        String actualTitle = driver.getTitle();
        Assert.assertTrue("Page title should contain: " + expectedTitle,
            actualTitle.contains(expectedTitle));
        logger.info("Page title contains expected text: {}", expectedTitle);
    }
    
    /**
     * Verify that the current URL contains specific text
     * @param expectedUrl Expected text in URL
     */
    @Then("the URL should contain {string}")
    public void the_url_should_contain(String expectedUrl) {
        logger.info("Verifying URL contains: {}", expectedUrl);
        String actualUrl = driver.getCurrentUrl();
        Assert.assertTrue("URL should contain: " + expectedUrl,
            actualUrl.contains(expectedUrl));
        logger.info("URL contains expected text: {}", expectedUrl);
    }
    
    /**
     * Verify that search suggestions are displayed
     */
    @Then("I should see search suggestions")
    public void i_should_see_search_suggestions() {
        logger.info("Verifying search suggestions are displayed");
        Assert.assertTrue("Search suggestions should be displayed", googleSearchPage.areSearchSuggestionsDisplayed());
        logger.info("Search suggestions are displayed successfully");
    }
    
    /**
     * Verify that search suggestions are not displayed
     */
    @Then("I should not see search suggestions")
    public void i_should_not_see_search_suggestions() {
        logger.info("Verifying search suggestions are not displayed");
        Assert.assertFalse("Search suggestions should not be displayed", googleSearchPage.areSearchSuggestionsDisplayed());
        logger.info("Search suggestions are not displayed as expected");
    }
    
    /**
     * Verify that a specific number of search results are displayed
     * @param expectedCount Expected number of search results
     */
    @Then("I should see {int} search results")
    public void i_should_see_search_results(Integer expectedCount) {
        logger.info("Verifying {} search results are displayed", expectedCount);
        int actualCount = googleSearchPage.getSearchResultCount();
        Assert.assertEquals("Should see " + expectedCount + " search results",
            expectedCount.intValue(), actualCount);
        logger.info("Expected number of search results displayed: {}", expectedCount);
    }
    
    /**
     * Verify that at least a specific number of search results are displayed
     * @param minCount Minimum number of search results
     */
    @Then("I should see at least {int} search results")
    public void i_should_see_at_least_search_results(Integer minCount) {
        logger.info("Verifying at least {} search results are displayed", minCount);
        int actualCount = googleSearchPage.getSearchResultCount();
        Assert.assertTrue("Should see at least " + minCount + " search results",
            actualCount >= minCount.intValue());
        logger.info("At least expected number of search results displayed: {}", minCount);
    }
    
    /**
     * User clicks on a specific search result
     * @param resultIndex Index of the search result to click (1-based)
     */
    @When("I click on search result number {int}")
    public void i_click_on_search_result_number(Integer resultIndex) {
        logger.info("Clicking on search result number: {}", resultIndex);
        googleSearchPage.clickSearchResult(resultIndex);
        logger.info("Clicked on search result number: {}", resultIndex);
    }
    
    /**
     * User clicks on a search result containing specific text
     * @param resultText Text that the search result should contain
     */
    @When("I click on a search result containing {string}")
    public void i_click_on_a_search_result_containing(String resultText) {
        logger.info("Clicking on search result containing: {}", resultText);
        googleSearchPage.clickSearchResultContaining(resultText);
        logger.info("Clicked on search result containing: {}", resultText);
    }
    
    /**
     * Verify that the search results page is loaded
     */
    @Then("I should be on the search results page")
    public void i_should_be_on_the_search_results_page() {
        logger.info("Verifying search results page is loaded");
        Assert.assertTrue("Should be on search results page", googleSearchPage.isSearchResultsPageLoaded());
        logger.info("Successfully on search results page");
    }
}
