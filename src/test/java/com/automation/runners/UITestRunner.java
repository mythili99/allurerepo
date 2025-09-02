package com.automation.runners;

import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;
import org.junit.runner.RunWith;

/**
 * UI Test Runner for Cucumber tests
 * Executes UI-related feature files
 */
@RunWith(Cucumber.class)
@CucumberOptions(
        features = "src/test/resources/features/ui",
        glue = {
                "com.automation.stepdefinitions.ui",
                "com.automation.hooks"
        },
        plugin = {
                "pretty",
                "html:target/cucumber-reports/ui",
                "json:target/cucumber-reports/ui/cucumber.json",
                "junit:target/cucumber-reports/ui/cucumber.xml",
                "io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm"
        },
        tags = "@ui",
        monochrome = true,
        dryRun = false
)
public class UITestRunner {
    // This class is used to run UI tests
}