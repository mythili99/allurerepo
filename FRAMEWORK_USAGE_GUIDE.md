# Enterprise Automation Framework - Usage Guide

## Table of Contents
1. [Framework Overview](#framework-overview)
2. [Project Structure](#project-structure)
3. [Getting Started](#getting-started)
4. [Configuration Management](#configuration-management)
5. [Data-Driven Testing](#data-driven-testing)
6. [Running Tests](#running-tests)
7. [Framework Components](#framework-components)
8. [Best Practices](#best-practices)
9. [Troubleshooting](#troubleshooting)

## Framework Overview

This is a scalable, modular, and enterprise-level automation framework that supports:
- **UI Testing** with Selenium WebDriver
- **API Testing** with RestAssured
- **Database Testing** with JDBC and HikariCP
- **BDD Testing** with Cucumber
- **Test Execution** with TestNG
- **Reporting** with Allure
- **Logging** with Log4j2
- **Parallel Execution** support
- **CI/CD Ready** configuration

## Project Structure

```
src/
├── main/java/com/automation/
│   ├── api/                    # API testing classes
│   │   ├── BaseAPI.java       # Base API operations
│   │   └── UserAPI.java       # User-specific API operations
│   ├── config/                 # Configuration management
│   │   ├── ConfigManager.java  # Singleton config manager
│   │   ├── DBConfig.java       # Database configuration
│   │   ├── DriverFactory.java  # WebDriver management
│   │   ├── EnvironmentManager.java # Environment management
│   │   └── LoggerManager.java  # Centralized logging
│   ├── ui/                     # UI testing classes
│   │   ├── BasePage.java       # Base page object
│   │   └── pages/              # Page objects
│   │       └── GoogleSearchPage.java
│   ├── utils/                   # Utility classes
│   │   ├── CsvUtil.java        # CSV operations
│   │   ├── DateTimeUtil.java   # Date/time utilities
│   │   ├── DBUtil.java         # Database utilities
│   │   ├── ExcelUtil.java      # Excel operations
│   │   ├── FileUtils.java      # File operations
│   │   ├── JsonUtil.java       # JSON operations
│   │   └── RandomUtils.java    # Random data generation
│   └── helpers/                 # Selenium helpers
│       ├── ActionHelper.java    # Actions class wrapper
│       ├── DropdownHelper.java  # Dropdown operations
│       ├── JavaScriptHelper.java # JavaScript execution
│       ├── SeleniumHelper.java  # Selenium utilities
│       └── WaitHelper.java      # Wait operations
└── test/
    ├── java/com/automation/
    │   ├── hooks/               # Cucumber hooks
    │   │   └── Hooks.java
    │   ├── runners/             # Test runners
    │   │   ├── UITestRunner.java
    │   │   └── APITestRunner.java
    │   ├── stepdefinitions/     # Step definitions
    │   │   ├── api/             # API step definitions
    │   │   └── ui/              # UI step definitions
    │   └── tests/               # TestNG tests
    │       └── ExcelDataDrivenTest.java
    └── resources/
        ├── features/             # Cucumber feature files
        │   ├── api/              # API features
        │   └── ui/               # UI features
        ├── testdata/             # Test data files
        │   ├── TestData.xlsx     # Excel test data
        │   └── TestData.json     # JSON test data
        └── properties/           # Configuration files
            ├── application.properties
            ├── qa.properties
            ├── dev.properties
            └── env2.properties
```

## Getting Started

### 1. Prerequisites
- Java 8 or higher
- Maven 3.6 or higher
- Chrome/Firefox browser
- Allure command-line tool (optional)

### 2. Setup
```bash
# Clone the repository
git clone <repository-url>
cd Framework-bdd

# Install dependencies
mvn clean install

# Verify setup
mvn test -Dtest=ExcelDataDrivenTest
```

### 3. Configuration
The framework uses a hierarchical configuration system:

1. **Default Configuration**: `application.properties`
2. **Environment-Specific**: `qa.properties`, `dev.properties`, `env2.properties`
3. **System Properties**: Override via command line

```bash
# Set environment
mvn test -Denvironment=qa

# Override specific properties
mvn test -Dbrowser=firefox -Dheadless=true
```

## Configuration Management

### ConfigManager
Singleton class for managing all configuration properties:

```java
ConfigManager config = ConfigManager.getInstance();
String baseUrl = config.getProperty("app.base.url");
int timeout = config.getIntProperty("selenium.timeout", 30);
boolean headless = config.getBooleanProperty("browser.headless", false);
```

### EnvironmentManager
Manages multiple environment configurations:

```java
EnvironmentManager envManager = EnvironmentManager.getInstance();
envManager.setCurrentEnvironment("qa");
String url = envManager.getEnvironmentUrl("base");
Map<String, String> dbConfig = envManager.getDatabaseConfig();
```

## Data-Driven Testing

### 1. Excel-Driven Testing with TestNG

The framework provides a comprehensive Excel utility for data-driven testing:

```java
@DataProvider(name = "excelTestData")
public Object[][] getExcelTestData() {
    String excelPath = "src/test/resources/testdata/TestData.xlsx";
    String sheetName = "TestData";
    
    // Read all data from Excel
    List<Map<String, String>> allData = ExcelUtil.readSheetAsMaps(excelPath, sheetName);
    
    // Filter data based on Execute flag
    List<Map<String, String>> filteredData = ExcelUtil.readExecutableData(excelPath, sheetName);
    
    // Convert to 2D array format for TestNG DataProvider
    Object[][] testData = new Object[filteredData.size()][1];
    for (int i = 0; i < filteredData.size(); i++) {
        testData[i][0] = filteredData.get(i);
    }
    
    return testData;
}

@Test(dataProvider = "excelTestData")
public void testExcelDataValidation(Map<String, String> testData) {
    String testCaseId = testData.get("TestCaseId");
    String executeFlag = testData.get("Execute");
    String expectedResult = testData.get("ExpectedResult");
    
    // Test logic here
    Assert.assertEquals(executeFlag, "Y", "Execute flag should be Y");
}
```

### 2. Excel File Structure

Your Excel file should have the following structure:

| TestCaseId | Execute | SearchTerm | ExpectedResult | TestType | Priority | Category |
|------------|---------|------------|----------------|----------|----------|----------|
| TC_001     | Y       | Selenium   | Selenium       | Functional | High | UI |
| TC_002     | Y       | TestNG     | TestNG         | Functional | High | UI |
| TC_003     | N       | Cucumber   | Cucumber       | Functional | Medium | UI |

**Key Points:**
- **TestCaseId**: Unique identifier for each test case
- **Execute**: Y = Run test, N = Skip test
- **Other columns**: Test-specific data

### 3. Large Dataset Testing

For large datasets, the framework provides a dedicated DataProvider:

```java
@DataProvider(name = "largeDatasetTestData")
public Object[][] getLargeDatasetTestData() {
    // Generate or read large dataset
    Object[][] testData = new Object[1000][1];
    
    for (int i = 0; i < 1000; i++) {
        Map<String, String> testCase = new HashMap<>();
        testCase.put("TestCaseId", "LARGE_" + String.format("%04d", i + 1));
        testCase.put("Execute", "Y");
        testCase.put("TestType", "LargeDataset");
        // ... other properties
        
        testData[i][0] = testCase;
    }
    
    return testData;
}
```

### 4. Cucumber Data-Driven Testing

The framework supports scenario outlines for large datasets:

```gherkin
@data-driven
Scenario Outline: Large dataset search tests
  When I search for "<searchTerm>"
  Then I should see search results
  And I should see search results containing "<expectedResult>"

  Examples:
    | searchTerm        | expectedResult |
    | Selenium          | Selenium       |
    | TestNG            | TestNG         |
    | Cucumber          | Cucumber       |
    # ... 20+ more examples
```

## Running Tests

### 1. TestNG Tests
```bash
# Run specific test class
mvn test -Dtest=ExcelDataDrivenTest

# Run with specific environment
mvn test -Dtest=ExcelDataDrivenTest -Denvironment=qa

# Run with parallel execution
mvn test -Dtest=ExcelDataDrivenTest -Dparallel.execution=true -Dthread.count=4
```

### 2. Cucumber Tests
```bash
# Run UI tests
mvn test -Dtest=UITestRunner

# Run API tests
mvn test -Dtest=APITestRunner

# Run specific tags
mvn test -Dtest=UITestRunner -Dcucumber.filter.tags="@smoke"
```

### 3. Allure Reporting
```bash
# Generate report
mvn allure:report

# Serve report
mvn allure:serve

# Generate and open report
mvn allure:report allure:open
```

## Framework Components

### 1. BasePage
Provides common Selenium operations with retry mechanisms:

```java
public class GoogleSearchPage extends BasePage {
    
    @FindBy(name = "q")
    private WebElement searchBox;
    
    @FindBy(name = "btnK")
    private WebElement searchButton;
    
    public void searchFor(String searchTerm) {
        // Uses BasePage methods with built-in retry and exception handling
        type(searchBox, searchTerm);
        click(searchButton);
    }
}
```

### 2. DBUtil
Database utility for connection management and query execution:

```java
DBUtil dbUtil = DBUtil.getInstance();

// Execute query
List<Map<String, Object>> results = dbUtil.executeQuery(
    "SELECT * FROM users WHERE status = ?", "active"
);

// Execute update
int affectedRows = dbUtil.executeUpdate(
    "UPDATE users SET last_login = ? WHERE id = ?", 
    new Date(), userId
);

// Validate results
Map<String, Object> expectedData = new HashMap<>();
expectedData.put("username", "testuser");
boolean isValid = dbUtil.validateQueryResults(
    "SELECT * FROM users WHERE username = ?", 
    expectedData, "testuser"
);
```

### 3. Utility Classes

#### ExcelUtil
```java
// Read Excel data
List<Map<String, String>> data = ExcelUtil.readSheetAsMaps(
    "path/to/file.xlsx", "Sheet1"
);

// Read executable data only
List<Map<String, String>> executableData = ExcelUtil.readExecutableData(
    "path/to/file.xlsx", "Sheet1"
);

// Get specific test data
Map<String, String> testData = ExcelUtil.getTestDataByTestCaseId(
    "path/to/file.xlsx", "Sheet1", "TC_001"
);

// Update test results
ExcelUtil.updateTestResult(
    "path/to/file.xlsx", "Sheet1", "TC_001", "Result", "PASS"
);
```

#### JsonUtil
```java
// Read JSON data
Map<String, Object> data = JsonUtil.readJsonFromFile("path/to/file.json");

// Write JSON data
JsonUtil.writeJsonToFile(data, "path/to/output.json");

// Parse JSON string
Map<String, Object> parsed = JsonUtil.parseJsonString(jsonString);
```

#### DateTimeUtil
```java
// Get current timestamp
String timestamp = DateTimeUtil.getCurrentTimestamp();

// Format date
String formatted = DateTimeUtil.formatDate(new Date(), "yyyy-MM-dd");

// Add days
Date futureDate = DateTimeUtil.addDays(new Date(), 7);
```

## Best Practices

### 1. Test Data Management
- Use Excel files with `TestCaseId` and `Execute` flags
- Separate test data by test type (UI, API, DB)
- Use meaningful test case IDs
- Document data structure and purpose

### 2. Configuration
- Use environment-specific property files
- Override via system properties for CI/CD
- Set sensible defaults in `application.properties`
- Use the singleton pattern for managers

### 3. Exception Handling
- The framework handles common Selenium exceptions automatically
- Use retry mechanisms for flaky elements
- Log all exceptions with context
- Provide meaningful error messages

### 4. Logging
- Use structured logging with Log4j2
- Log test steps, data, and results
- Include context information in log messages
- Use appropriate log levels (DEBUG, INFO, WARN, ERROR)

### 5. Parallel Execution
- Design tests to be independent
- Use thread-safe utilities
- Avoid shared state between tests
- Use appropriate thread counts

## Troubleshooting

### Common Issues

#### 1. Excel File Not Found
```
Error: Failed to read Excel file: src/test/resources/testdata/TestData.xlsx
```
**Solution**: Ensure the Excel file exists and the path is correct in configuration.

#### 2. Database Connection Failed
```
Error: Failed to initialize database connection pool
```
**Solution**: Check database configuration in properties files and ensure database is accessible.

#### 3. WebDriver Issues
```
Error: WebDriver initialization failed
```
**Solution**: Check browser configuration and ensure WebDriver binaries are available.

#### 4. Configuration Loading Issues
```
Error: Failed to load configuration
```
**Solution**: Verify property files exist and have correct format.

### Debug Mode
Enable debug logging for troubleshooting:

```properties
# In log4j2.xml or properties
log4j.rootLogger=DEBUG, console
```

### Performance Issues
- Use appropriate thread counts for parallel execution
- Optimize database queries
- Use connection pooling effectively
- Monitor memory usage

## Support and Maintenance

### Framework Updates
- Keep dependencies updated
- Monitor for security vulnerabilities
- Follow best practices for new features
- Maintain backward compatibility

### Documentation
- Update this guide as framework evolves
- Document new features and utilities
- Provide examples for common use cases
- Maintain troubleshooting section

### Community
- Share best practices with team
- Contribute improvements
- Report issues promptly
- Follow coding standards

---

This framework is designed to be enterprise-ready, scalable, and maintainable. Follow the guidelines in this document to ensure optimal usage and long-term success.
