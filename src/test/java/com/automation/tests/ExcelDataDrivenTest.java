package com.automation.tests;

import com.automation.config.ConfigManager;
import com.automation.config.LoggerManager;
import com.automation.utils.ExcelUtil;
import com.automation.utils.JsonUtil;
import io.qameta.allure.Description;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * TestNG test class demonstrating Excel-driven data testing
 * Uses DataProvider with HashMaps and 2D arrays for comprehensive data validation
 */
public class ExcelDataDrivenTest {

    private static final Logger logger = LoggerManager.getLogger(ExcelDataDrivenTest.class);
    private ConfigManager configManager;
    private ExcelUtil excelUtil;
    private JsonUtil jsonUtil;

    @BeforeClass
    public void setUp() {
        configManager = ConfigManager.getInstance();
        excelUtil = new ExcelUtil();
        jsonUtil = new JsonUtil();
        logger.info("ExcelDataDrivenTest setup completed");
    }

    /**
     * DataProvider that reads test data from Excel file
     * Returns 2D array of HashMaps for flexible data handling
     * 
     * @return 2D array of test data HashMaps
     */
    @DataProvider(name = "excelTestData")
    public Object[][] getExcelTestData() {
        try {
            String excelPath = configManager.getProperty("test.data.excel.path", "src/test/resources/testdata/TestData.xlsx");
            String sheetName = configManager.getProperty("test.data.excel.sheet", "TestData");
            
            logger.info("Reading test data from Excel: {} - Sheet: {}", excelPath, sheetName);
            
            // Read all data from Excel
            List<Map<String, String>> allData = ExcelUtil.readSheetAsMaps(excelPath, sheetName);
            
            // Filter data based on Execute flag
            List<Map<String, String>> filteredData = ExcelUtil.readExecutableData(excelPath, sheetName);
            
            logger.info("Filtered {} test cases from {} total records", filteredData.size(), allData.size());
            
            // Convert to 2D array format
            Object[][] testData = new Object[filteredData.size()][1];
            
            for (int i = 0; i < filteredData.size(); i++) {
                testData[i][0] = filteredData.get(i);
            }
            
            return testData;
            
        } catch (Exception e) {
            logger.error("Error reading Excel test data", e);
            return new Object[0][0];
        }
    }

    /**
     * DataProvider for large dataset testing
     * Simulates large dataset scenarios
     * 
     * @return 2D array of large dataset test data
     */
    @DataProvider(name = "largeDatasetTestData")
    public Object[][] getLargeDatasetTestData() {
        try {
            // Simulate large dataset - in real scenario, this would come from Excel/DB
            Object[][] testData = new Object[100][1];
            
            for (int i = 0; i < 100; i++) {
                Map<String, String> testCase = new HashMap<>();
                testCase.put("TestCaseId", "LARGE_" + String.format("%03d", i + 1));
                testCase.put("Execute", "Y");
                testCase.put("TestType", "LargeDataset");
                testCase.put("DataSize", "Large");
                testCase.put("ExpectedResult", "Success");
                testCase.put("Priority", i % 3 == 0 ? "High" : (i % 3 == 1 ? "Medium" : "Low"));
                testCase.put("Category", "Performance");
                
                testData[i][0] = testCase;
            }
            
            logger.info("Generated {} large dataset test cases", testData.length);
            return testData;
            
        } catch (Exception e) {
            logger.error("Error generating large dataset test data", e);
            return new Object[0][0];
        }
    }

    /**
     * Test method for Excel-driven data validation
     * 
     * @param testData HashMap containing test case data
     */
    @Test(dataProvider = "excelTestData", description = "Excel-driven data validation test")
    @Description("Validates test data from Excel file using DataProvider")
    @Severity(SeverityLevel.CRITICAL)
    public void testExcelDataValidation(Map<String, String> testData) {
        try {
            String testCaseId = testData.get("TestCaseId");
            String executeFlag = testData.get("Execute");
            String expectedResult = testData.get("ExpectedResult");
            
            logger.info("Executing test case: {} with Execute flag: {}", testCaseId, executeFlag);
            
            // Validate test case data
            Assert.assertNotNull(testCaseId, "TestCaseId should not be null");
            Assert.assertEquals(executeFlag, "Y", "Execute flag should be Y for active test cases");
            Assert.assertNotNull(expectedResult, "ExpectedResult should not be null");
            
            // Simulate test execution based on test data
            boolean testResult = simulateTestExecution(testData);
            
            // Validate test result
            Assert.assertTrue(testResult, "Test execution should be successful for test case: " + testCaseId);
            
            logger.info("Test case {} executed successfully", testCaseId);
            
        } catch (Exception e) {
            logger.error("Error executing test case: {}", testData.get("TestCaseId"), e);
            Assert.fail("Test case execution failed: " + e.getMessage());
        }
    }

    /**
     * Test method for large dataset validation
     * 
     * @param testData HashMap containing large dataset test case data
     */
    @Test(dataProvider = "largeDatasetTestData", description = "Large dataset validation test")
    @Description("Validates large dataset scenarios using DataProvider")
    @Severity(SeverityLevel.NORMAL)
    public void testLargeDatasetValidation(Map<String, String> testData) {
        try {
            String testCaseId = testData.get("TestCaseId");
            String testType = testData.get("TestType");
            String dataSize = testData.get("DataSize");
            String priority = testData.get("Priority");
            
            logger.info("Executing large dataset test case: {} - Type: {} - Size: {} - Priority: {}", 
                       testCaseId, testType, dataSize, priority);
            
            // Validate large dataset test case data
            Assert.assertNotNull(testCaseId, "TestCaseId should not be null");
            Assert.assertEquals(testType, "LargeDataset", "TestType should be LargeDataset");
            Assert.assertEquals(dataSize, "Large", "DataSize should be Large");
            Assert.assertNotNull(priority, "Priority should not be null");
            
            // Simulate large dataset test execution
            boolean testResult = simulateLargeDatasetTest(testData);
            
            // Validate test result
            Assert.assertTrue(testResult, "Large dataset test execution should be successful for test case: " + testCaseId);
            
            logger.info("Large dataset test case {} executed successfully", testCaseId);
            
        } catch (Exception e) {
            logger.error("Error executing large dataset test case: {}", testData.get("TestCaseId"), e);
            Assert.fail("Large dataset test case execution failed: " + e.getMessage());
        }
    }

    /**
     * Test method for data provider validation
     * Validates that DataProvider is working correctly
     */
    @Test(description = "DataProvider validation test")
    @Description("Validates that DataProvider is working correctly")
    @Severity(SeverityLevel.MINOR)
    public void testDataProviderValidation() {
        try {
            // Test Excel DataProvider
            Object[][] excelData = getExcelTestData();
            Assert.assertTrue(excelData.length > 0, "Excel DataProvider should return test data");
            
            // Test Large Dataset DataProvider
            Object[][] largeData = getLargeDatasetTestData();
            Assert.assertTrue(largeData.length > 0, "Large Dataset DataProvider should return test data");
            
            logger.info("DataProvider validation completed successfully");
            
        } catch (Exception e) {
            logger.error("Error validating DataProvider", e);
            Assert.fail("DataProvider validation failed: " + e.getMessage());
        }
    }

    /**
     * Simulate test execution based on test data
     * 
     * @param testData Test case data
     * @return Test execution result
     */
    private boolean simulateTestExecution(Map<String, String> testData) {
        try {
            // Simulate test execution logic
            String testCaseId = testData.get("TestCaseId");
            String expectedResult = testData.get("ExpectedResult");
            
            // Simulate different test scenarios based on test case ID
            if (testCaseId.contains("VALIDATION")) {
                return validateTestData(testData);
            } else if (testCaseId.contains("PERFORMANCE")) {
                return performanceTest(testData);
            } else if (testCaseId.contains("FUNCTIONAL")) {
                return functionalTest(testData);
            } else {
                return basicTest(testData);
            }
            
        } catch (Exception e) {
            logger.error("Error simulating test execution", e);
            return false;
        }
    }

    /**
     * Simulate large dataset test execution
     * 
     * @param testData Large dataset test case data
     * @return Test execution result
     */
    private boolean simulateLargeDatasetTest(Map<String, String> testData) {
        try {
            // Simulate large dataset test execution
            String testCaseId = testData.get("TestCaseId");
            String priority = testData.get("Priority");
            
            // Simulate different priority-based test execution
            switch (priority) {
                case "High":
                    return highPriorityTest(testData);
                case "Medium":
                    return mediumPriorityTest(testData);
                case "Low":
                    return lowPriorityTest(testData);
                default:
                    return basicTest(testData);
            }
            
        } catch (Exception e) {
            logger.error("Error simulating large dataset test execution", e);
            return false;
        }
    }

    /**
     * Simulate validation test
     */
    private boolean validateTestData(Map<String, String> testData) {
        // Simulate validation logic
        return testData.containsKey("TestCaseId") && testData.containsKey("ExpectedResult");
    }

    /**
     * Simulate performance test
     */
    private boolean performanceTest(Map<String, String> testData) {
        // Simulate performance test logic
        return testData.containsKey("TestCaseId");
    }

    /**
     * Simulate functional test
     */
    private boolean functionalTest(Map<String, String> testData) {
        // Simulate functional test logic
        return testData.containsKey("TestCaseId");
    }

    /**
     * Simulate basic test
     */
    private boolean basicTest(Map<String, String> testData) {
        // Simulate basic test logic
        return testData.containsKey("TestCaseId");
    }

    /**
     * Simulate high priority test
     */
    private boolean highPriorityTest(Map<String, String> testData) {
        // Simulate high priority test logic
        return testData.containsKey("TestCaseId") && testData.get("Priority").equals("High");
    }

    /**
     * Simulate medium priority test
     */
    private boolean mediumPriorityTest(Map<String, String> testData) {
        // Simulate medium priority test logic
        return testData.containsKey("TestCaseId") && testData.get("Priority").equals("Medium");
    }

    /**
     * Simulate low priority test
     */
    private boolean lowPriorityTest(Map<String, String> testData) {
        // Simulate low priority test logic
        return testData.containsKey("TestCaseId") && testData.get("Priority").equals("Low");
    }
}
