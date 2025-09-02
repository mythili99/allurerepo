# Test Execution Commands

## 🚀 Quick Start Commands

### Basic Test Execution
```bash
# Run all tests
mvn clean test

# Run with specific browser
mvn test -Dbrowser=firefox

# Run in headless mode
mvn test -Dheadless=true

# Run with specific environment
mvn test -Denvironment=qa
```

## 📋 TestNG Commands

### Run Specific Test Classes
```bash
# Run UI tests only
mvn test -Dtest=SampleUITest

# Run Excel data provider tests
mvn test -Dtest=ExcelDataProviderSampleTest

# Run specific test method
mvn test -Dtest=SampleUITest#testGoogleSearch
```

### Run with Test Groups
```bash
# Run smoke tests
mvn test -Dgroups=smoke

# Run UI tests
mvn test -Dgroups=ui

# Run API tests
mvn test -Dgroups=api

# Run multiple groups
mvn test -Dgroups=smoke,ui
```

### Run with TestNG XML
```bash
# Run specific suite
mvn test -DsuiteXmlFile=testng.xml

# Run UI test suite only
mvn test -DsuiteXmlFile=testng.xml -Dtest="UI Tests"

# Run API test suite only
mvn test -DsuiteXmlFile=testng.xml -Dtest="API Tests"
```

## 🥒 Cucumber Commands

### Run Cucumber Runners
```bash
# Run UI Cucumber tests
mvn test -Dtest=UITestRunner

# Run API Cucumber tests
mvn test -Dtest=APITestRunner

# Run Business tests
mvn test -Dtest=BusinessTestRunner

# Run E2E tests
mvn test -Dtest=E2EBusinessRunner
```

### Run with Cucumber Tags
```bash
# Run tests with specific tags
mvn test -Dcucumber.filter.tags="@smoke"

# Run tests with multiple tags
mvn test -Dcucumber.filter.tags="@ui and @login"

# Run tests excluding specific tags
mvn test -Dcucumber.filter.tags="not @wip"
```

## ⚡ Parallel Execution

### Parallel Test Execution
```bash
# Run with parallel methods
mvn test -Dparallel=methods -DthreadCount=4

# Run with parallel classes
mvn test -Dparallel=classes -DthreadCount=2

# Run with parallel tests
mvn test -Dparallel=tests -DthreadCount=3
```

### CI/CD Optimized Commands
```bash
# Run in CI environment (headless, parallel)
mvn test -Dheadless=true -Dparallel=methods -DthreadCount=4 -Dgroups=smoke

# Run with specific environment and browser
mvn test -Denvironment=staging -Dbrowser=chrome -Dheadless=true

# Run with custom parameters
mvn test -Dimplicit.wait=5 -Dexplicit.wait=10 -Dpage.load.timeout=20
```

## 📊 Reporting Commands

### Allure Reports
```bash
# Generate Allure report
mvn allure:report

# Serve Allure report locally
mvn allure:serve

# Generate and serve in one command
mvn allure:report allure:serve
```

### Extent Reports
```bash
# Reports are automatically generated
# Check target/extent/ folder for reports
```

## 🔧 Debug and Development

### Debug Mode
```bash
# Run with debug logging
mvn test -Dlog.level=DEBUG

# Run with verbose output
mvn test -X

# Run single test for debugging
mvn test -Dtest=SampleUITest#testGoogleSearch -Dlog.level=DEBUG
```

### Dry Run
```bash
# Validate test configuration without execution
mvn test -DdryRun=true
```

## 🎯 Specific Test Scenarios

### Data-Driven Tests
```bash
# Run tests with Excel data
mvn test -Dtest=SampleUITest#testGoogleSearch

# Run tests with JSON data
mvn test -Dtest=SampleUITest#testAPIIntegration
```

### Database Tests
```bash
# Run database validation tests
mvn test -Dtest=SampleUITest#testDatabaseValidation
```

### Integration Tests
```bash
# Run all integration tests
mvn test -Dgroups=integration

# Run specific integration test
mvn test -Dtest=SampleUITest#testAPIIntegration
```

## 🏢 Enterprise Commands

### Production Environment
```bash
# Run production tests
mvn test -Denvironment=prod -Dheadless=true -Dparallel=methods -DthreadCount=8

# Run with production database
mvn test -Denvironment=prod -Ddb.host=prod-db.example.com
```

### Staging Environment
```bash
# Run staging tests
mvn test -Denvironment=staging -Dbrowser=chrome -Dheadless=true

# Run with staging API
mvn test -Denvironment=staging -Dapi.base.url=https://staging-api.example.com
```

### QA Environment
```bash
# Run QA tests
mvn test -Denvironment=qa -Dbrowser=firefox

# Run with QA database
mvn test -Denvironment=qa -Ddb.host=qa-db.example.com
```

## 🔄 Continuous Integration

### GitHub Actions
```yaml
# Example GitHub Actions command
- name: Run Tests
  run: |
    mvn clean test \
      -Dheadless=true \
      -Dparallel=methods \
      -DthreadCount=4 \
      -Dgroups=smoke,ui \
      -Denvironment=qa
```

### Jenkins Pipeline
```groovy
// Example Jenkins command
sh '''
  mvn clean test \
    -Dheadless=true \
    -Dparallel=methods \
    -DthreadCount=4 \
    -Dgroups=smoke,ui \
    -Denvironment=qa
'''
```

## 📝 Custom Parameters

### Browser Configuration
```bash
# Chrome with specific options
mvn test -Dbrowser=chrome -Dchrome.options="--no-sandbox,--disable-dev-shm-usage"

# Firefox with specific profile
mvn test -Dbrowser=firefox -Dfirefox.profile=default

# Edge with specific capabilities
mvn test -Dbrowser=edge -Dedge.capabilities="ms:edgeOptions"
```

### Timeout Configuration
```bash
# Custom timeouts
mvn test -Dimplicit.wait=5 -Dexplicit.wait=15 -Dpage.load.timeout=30

# Custom polling interval
mvn test -Dpolling.interval=1
```

### Database Configuration
```bash
# Custom database settings
mvn test -Ddb.host=localhost -Ddb.port=3306 -Ddb.name=testdb

# Custom database credentials
mvn test -Ddb.username=testuser -Ddb.password=testpass
```

## 🎯 Performance Testing

### Load Testing
```bash
# Run with high thread count
mvn test -Dparallel=methods -DthreadCount=10

# Run with specific test data for load testing
mvn test -Dtest.data.sheet=LoadTestData
```

### Stress Testing
```bash
# Run with maximum parallelization
mvn test -Dparallel=methods -DthreadCount=16 -Dheadless=true
```

## 📋 Complete Example Commands

### Full Test Suite Execution
```bash
# Complete test execution with all features
mvn clean test \
  -Dheadless=true \
  -Dparallel=methods \
  -DthreadCount=4 \
  -Dgroups=smoke,ui,api \
  -Denvironment=qa \
  -Dbrowser=chrome \
  -Dimplicit.wait=10 \
  -Dexplicit.wait=20 \
  -Dpage.load.timeout=30
```

### Quick Smoke Test
```bash
# Quick smoke test execution
mvn test -Dgroups=smoke -Dheadless=true -Dparallel=methods -DthreadCount=2
```

### Development Testing
```bash
# Development-friendly execution
mvn test -Dtest=SampleUITest -Dlog.level=DEBUG -Dheadless=false
```

---

**Note**: All commands should be run from the project root directory where `pom.xml` is located.

