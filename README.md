# 🚀 Enterprise Automation Framework

A **scalable, modular, reusable, and enterprise-level automation framework** that supports **UI, API, and Database testing** using **Cucumber (BDD)** and **TestNG** together.

## ✨ Key Features

- **🔧 Multi-Layer Architecture**: Clean separation of concerns with config, core, helpers, utils, pages, and tests
- **🌐 Multi-Browser Support**: Chrome, Firefox, Edge, Safari with WebDriverManager integration
- **📊 Comprehensive Reporting**: Allure Reports with step-by-step logging, screenshots, and attachments
- **📝 Centralized Logging**: Log4j2 with configurable log levels and file rotation
- **🔄 Robust Exception Handling**: Retry mechanisms and fallback strategies for common Selenium issues
- **📊 Data-Driven Testing**: Excel and JSON support with execution control via TestCaseID and Execute flag
- **⚡ Parallel Execution**: TestNG parallel execution with thread-safe WebDriver management
- **🏗️ Page Object Model**: POM without PageFactory for maintainable UI automation
- **🔌 Database Integration**: JDBC with connection pooling for database validation
- **🌍 Environment Management**: Distributed properties with environment-specific overrides
- **📦 JAR Packaging**: Reusable framework packaged as JAR for multiple projects

## 🏗️ Framework Architecture

```
src/
├── main/java/com/automation/
│   ├── core/                    # Core framework components
│   │   ├── ConfigManager.java   # Singleton configuration management
│   │   ├── LoggerManager.java   # Singleton logging management
│   │   ├── DriverFactory.java   # Singleton WebDriver management
│   │   └── DBConfig.java       # Database configuration
│   ├── helpers/                 # Selenium helper classes
│   │   ├── SeleniumHelper.java # High-level Selenium operations
│   │   ├── WaitHelper.java     # Explicit wait strategies
│   │   ├── ActionHelper.java   # Advanced user interactions
│   │   ├── DropdownHelper.java # Dropdown operations
│   │   └── JavaScriptHelper.java # JavaScript automation
│   ├── ui/                     # UI automation components
│   │   └── BasePage.java       # Base Page Object class
│   └── utils/                  # Utility classes
│       ├── ExcelUtil.java      # Excel operations
│       ├── TestDataProvider.java # TestNG DataProviders
│       └── ...                 # Other utilities
└── test/java/com/automation/
    ├── hooks/                  # Cucumber hooks
    ├── runners/                # Test runners
    ├── stepdefinitions/        # Cucumber step definitions
    └── tests/                  # TestNG test classes
```

## 🚀 Quick Start

### 1. Prerequisites

- Java 11 or higher
- Maven 3.6+
- Chrome/Firefox/Edge browser
- MySQL (for database testing)

### 2. Clone and Setup

```bash
git clone <repository-url>
cd enterprise-automation-framework
mvn clean install
```

### 3. Configuration

1. **Environment Setup**: Set environment variable or system property
   ```bash
   # Set environment
   export environment=qa
   
   # Or use system property
   mvn test -Denvironment=qa
   ```

2. **Browser Configuration**: Modify `src/test/resources/application.properties`
   ```properties
   browser=chrome
   headless=false
   ```

### 4. Run Tests

```bash
# Run all tests
mvn test

# Run specific test groups
mvn test -Dgroups=smoke
mvn test -Dgroups=ui,api

# Run with specific environment
mvn test -Denvironment=qa -Dbrowser=chrome

# Run with parallel execution
mvn test -Dparallel.execution=true -Dthread.count=3
```

### 5. View Reports

```bash
# Generate Allure report
mvn allure:report

# Open Allure report
mvn allure:serve
```

## 📊 Test Data Management

### Excel Structure

The framework uses Excel files with the following structure:

| TestCaseId | Execute | SearchTerm | ExpectedResult | Description |
|------------|---------|------------|----------------|-------------|
| TC001      | Y       | Selenium   | Selenium       | Basic search |
| TC002      | N       | TestNG     | TestNG         | Skipped test |

### JSON Structure

```json
{
  "uiTests": {
    "searchTests": [
      {
        "testCaseId": "UI_TC001",
        "execute": "Y",
        "searchTerm": "Selenium",
        "expectedResult": "Selenium"
      }
    ]
  }
}
```

## 🔧 Configuration Management

### Properties Hierarchy

1. **Default**: `application.properties`
2. **Environment**: `{environment}.properties` (e.g., `qa.properties`)
3. **System Properties**: Override with `-D` parameters

### Environment-Specific Config

```properties
# qa.properties
base.url=https://qa.example.com
db.enabled=true
parallel.execution=true
```

## 📝 Writing Tests

### 1. TestNG Test Class

```java
@Test(groups = {"ui", "smoke"})
public class SearchTest extends BaseTest {
    
    @Test(dataProvider = "searchTestData")
    public void testSearch(Map<String, String> testData) {
        String testCaseId = testData.get("TestCaseId");
        String searchTerm = testData.get("SearchTerm");
        String expectedResult = testData.get("ExpectedResult");
        
        // Test implementation
        SearchPage searchPage = new SearchPage();
        searchPage.search(searchTerm);
        
        // Update result in Excel
        TestDataProvider.updateTestResult(testCaseId, "PASS", "SearchData");
    }
}
```

### 2. Cucumber Feature

```gherkin
Feature: Google Search Functionality

Scenario Outline: Search with different terms
  Given I am on Google search page
  When I search for "<searchTerm>"
  Then I should see results containing "<expectedResult>"

Examples:
  | searchTerm | expectedResult |
  | Selenium   | Selenium       |
  | TestNG     | TestNG         |
```

### 3. Step Definitions

```java
@Given("I am on Google search page")
public void iAmOnGoogleSearchPage() {
    searchPage.navigateToSearchPage();
}

@When("I search for {string}")
public void iSearchFor(String searchTerm) {
    searchPage.search(searchTerm);
}
```

## 🎯 Page Object Model

### BasePage Class

```java
public class SearchPage extends BasePage {
    
    @FindBy(name = "q")
    private WebElement searchBox;
    
    @FindBy(name = "btnK")
    private WebElement searchButton;
    
    public void search(String term) {
        type(searchBox, term);
        click(searchButton);
    }
    
    public void waitForResults() {
        waitForVisible(By.id("search"));
    }
}
```

### Using BasePage Methods

The `BasePage` class provides comprehensive methods that can be used anywhere:

```java
// Element finding with retry
WebElement element = findElement(By.id("search"));

// Smart interactions with fallbacks
smartClick(By.id("button"));
smartType(By.id("input"), "text");

// Wait strategies
waitForVisible(By.id("element"));
waitForClickable(By.id("button"));

// JavaScript operations
jsHelper.scrollToElement(By.id("element"));
jsHelper.highlightElement(By.id("element"));
```

## 🔄 Exception Handling

### Built-in Retry Mechanisms

The framework automatically handles common Selenium exceptions:

- **StaleElementReferenceException**: Automatic retry with element refresh
- **ElementClickInterceptedException**: JavaScript fallback for clicking
- **NoSuchElementException**: Retry with configurable attempts
- **TimeoutException**: Configurable timeouts with fallback strategies

### Fallback Strategies

1. **Standard Selenium**: Primary interaction method
2. **JavaScript**: Fallback for complex interactions
3. **Actions Class**: Advanced user interactions
4. **Custom Retry**: Configurable retry logic

## 📊 Reporting

### Allure Reports

- **Step-by-step logging**: Every action is logged with timestamps
- **Screenshot capture**: Automatic screenshots on failure
- **Environment information**: Browser, OS, and configuration details
- **Test execution details**: Duration, retry information, and status
- **Custom attachments**: Logs, requests/responses, and custom data

### Report Features

```java
// Add custom steps
Allure.step("Performing search operation");

// Attach screenshots
Allure.addAttachment("Screenshot", "image/png", 
    new ByteArrayInputStream(screenshotBytes));

// Add custom descriptions
Allure.description("This test validates search functionality");
```

## 🗄️ Database Testing

### Database Configuration

```properties
db.enabled=true
db.url=jdbc:mysql://localhost:3306/testdb
db.username=root
db.password=password
db.pool.size=10
```

### Database Operations

```java
@Test(groups = {"database"})
public void testDatabaseValidation() {
    String sql = "SELECT * FROM users WHERE id = ?";
    List<Map<String, Object>> results = DbUtils.query(sql, 1);
    
    Assert.assertEquals(results.size(), 1);
    Assert.assertEquals(results.get(0).get("name"), "John Doe");
}
```

## 🚀 CI/CD Integration

### Maven Commands

```bash
# Clean and compile
mvn clean compile

# Run tests with specific configuration
mvn test -Denvironment=qa -Dbrowser=chrome -Dheadless=true

# Generate reports
mvn allure:report

# Package as JAR
mvn package
```

### CI/CD Pipeline Example

```yaml
# GitHub Actions
- name: Run Tests
  run: |
    mvn test -Denvironment=qa -Dbrowser=chrome -Dheadless=true
    
- name: Generate Reports
  run: mvn allure:report
    
- name: Upload Results
  uses: actions/upload-artifact@v2
  with:
    name: test-results
    path: target/allure-results
```

## 🔧 Customization

### Adding New Helpers

```java
public class CustomHelper {
    private final WebDriver driver;
    private final Logger logger;
    
    public CustomHelper() {
        this.driver = DriverFactory.getInstance().getDriver();
        this.logger = LoggerManager.getInstance().getLogger(this.getClass());
    }
    
    // Custom methods
}
```

### Adding New Utilities

```java
public class CustomUtil {
    public static void customOperation() {
        // Implementation
    }
}
```

## 📚 Best Practices

### 1. Test Organization

- Use descriptive test names
- Group tests by functionality
- Use appropriate test groups (smoke, regression, ui, api)
- Keep tests independent and isolated

### 2. Page Objects

- Extend `BasePage` for all page objects
- Use descriptive locator names
- Implement business logic methods
- Keep page objects focused and single-purpose

### 3. Data Management

- Use TestCaseID for test identification
- Implement Execute flag for test control
- Store test data in appropriate format (Excel/JSON)
- Update test results in data files

### 4. Exception Handling

- Let framework handle common exceptions
- Add custom exception handling when needed
- Use appropriate wait strategies
- Implement fallback mechanisms

## 🐛 Troubleshooting

### Common Issues

1. **WebDriver Issues**: Check browser compatibility and WebDriverManager setup
2. **Configuration Issues**: Verify properties files and environment variables
3. **Test Data Issues**: Check Excel file format and sheet names
4. **Reporting Issues**: Verify Allure configuration and dependencies

### Debug Mode

```bash
# Enable debug logging
mvn test -Dlog.level=DEBUG

# Run single test
mvn test -Dtest=SearchTest#testSearch

# Enable verbose output
mvn test -X
```

## 📞 Support

For questions and support:

- **Documentation**: Check this README and framework documentation
- **Issues**: Report bugs and feature requests
- **Contributions**: Submit pull requests for improvements

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.

---

**Built with ❤️ for enterprise automation testing**
