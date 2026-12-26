[![Selenium UI Tests](https://github.com/khaledmostafaelsayed/selenium-login-framework/actions/workflows/selenium-tests.yml/badge.svg)](https://github.com/khaledmostafaelsayed/selenium-login-framework/actions/workflows/selenium-tests.yml)
# Selenium Automation Framework

A Java-based test automation framework built with Selenium WebDriver, TestNG, Maven, and the Page Object Model (POM) design pattern.

## Tech Stack

- Java 21
- Selenium WebDriver
- TestNG
- Maven
- Page Object Model (POM)
- JSON Data-Driven Testing
- SLF4J & Logback
- Allure Reporting
- GitHub Actions CI

## Key Features

- Reusable Page Object classes
- Cross-browser support: Chrome, Firefox, Edge
- Configurable explicit waits
- Parallel test execution using ThreadLocal WebDriver
- JSON-based test data
- Automatic screenshot capture on test failure
- Logging and Allure reporting
- Headless Chrome tests in GitHub Actions

## What runs

Maven Surefire reads [testng.xml](testng.xml), which selects only [LoginTest](src/test/java/com/automation/tests/login/LoginTest.java). The API and integration classes are outside this suite.

[LoginDataProvider](src/test/java/com/automation/testdata/LoginDataProvider.java) supplies one test invocation per row in [login-data.json](src/test/resources/testdata/login-data.json). The current fixture contains one valid login and three invalid logins. Check the [workflow runs](https://github.com/khaledmostafaelsayed/selenium-login-framework/actions/workflows/selenium-tests.yml) for actual pass and failure counts.

## Running the UI suite

These commands open a browser and submit login forms to the configured site (SauceDemo by default). Headless mode hides the window but still contacts the site. For an offline review, inspect the suite and fixture files without running Maven tests.

Run from the repository root with JDK 21, Maven and Chrome in an authorized test environment.

```bash
mvn clean test
```

To reproduce the [GitHub Actions workflow](.github/workflows/selenium-tests.yml) settings locally, use its Maven command.

```bash
mvn -B -ntp clean test -Dbrowser=chrome -Dheadless=true -Dexplicit.wait=15 -Ddataprovider.threads=1
```

| Property | Local default | GitHub Actions |
| --- | --- | --- |
| `browser` | `chrome` | `chrome` |
| `headless` | `false` | `true` |
| `explicit.wait` (seconds) | 10 | 15 |
| `dataprovider.threads` | 2 | 1 |

The first three defaults come from [config.properties](src/test/resources/config/config.properties). The provider thread count comes from [pom.xml](pom.xml). Both data providers allow parallel execution. To isolate a failure that appears only in parallel, set `-Ddataprovider.threads=1` locally while keeping other settings unchanged.

## Test results

The workflow is configured for pushes, pull requests and manual dispatch. Open a run and download `selenium-test-results` within seven days. The upload step runs even after test failure and collects available files from `target/surefire-reports/`, `target/allure-results/`, `target/screenshots/` and `target/logs/`.

## Repository

[selenium-login-framework](https://github.com/khaledmostafaelsayed/selenium-login-framework)
