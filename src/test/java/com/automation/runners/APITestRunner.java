package com.automation.runners;

import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;
import org.junit.runner.RunWith;

/**
 * API Test Runner for Cucumber tests
 * Executes API-related feature files
 */
@RunWith(Cucumber.class)
@CucumberOptions(
        features = "src/test/resources/features/api",
        glue = {
                "com.automation.stepdefinitions.api",
                "com.automation.hooks"
        },
        plugin = {
                "pretty",
                "html:target/cucumber-reports/api",
                "json:target/cucumber-reports/api/cucumber.json",
                "junit:target/cucumber-reports/api/cucumber.xml",
                "io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm"
        },
        tags = "@api",
        monochrome = true,
        dryRun = false
)
public class APITestRunner {
    // This class is used to run API tests
}
