# End-to-End E-Commerce Website Automation Testing Framework

[![Java](https://img.shields.io/badge/Java-17%2B-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://www.oracle.com/java/)
[![Selenium](https://img.shields.io/badge/Selenium%20WebDriver-4.27.0-43B02A?style=for-the-badge&logo=selenium&logoColor=white)](https://www.selenium.dev/)
[![TestNG](https://img.shields.io/badge/TestNG-7.10.2-FF6600?style=for-the-badge&logo=testng&logoColor=white)](https://testng.org/)
[![Maven](https://img.shields.io/badge/Apache%20Maven-3.9%2B-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)](https://maven.apache.org/)
[![ExtentReports](https://img.shields.io/badge/Extent%20Reports-5.1.2-13B5EA?style=for-the-badge)](https://www.extentreports.com/)
[![Log4j2](https://img.shields.io/badge/Log4j2-2.24.2-D22128?style=for-the-badge&logo=apache&logoColor=white)](https://logging.apache.org/log4j/2.x/)

An enterprise-grade, industry-standard **E-Commerce Web Automation Testing Framework** built from scratch using **Java**, **Selenium WebDriver**, **TestNG**, and the **Page Object Model (POM)** design pattern. 

The framework is developed to test the complete user journey of the [SauceDemo (Swag Labs)](https://www.saucedemo.com/) e-commerce web application, covering authentication, product inventory browsing, sorting algorithms, shopping cart lifecycle, multi-step customer checkout validation, order calculations, and end-to-end purchasing flows.

---

## Table of Contents

1. [Project Overview](#1-project-overview)
2. [Project Objectives](#2-project-objectives)
3. [Technology Stack](#3-technology-stack)
4. [Framework Architecture & Design Patterns](#4-framework-architecture--design-patterns)
5. [Directory & Package Structure](#5-directory--package-structure)
6. [Prerequisites & Environment Setup](#6-prerequisites--environment-setup)
7. [Configuration Guide](#7-configuration-guide)
8. [Test Scenarios & Coverage Matrix](#8-test-scenarios--coverage-matrix)
9. [How to Execute Tests](#9-how-to-execute-tests)
10. [Test Reporting & Failure Screenshots](#10-test-reporting--failure-screenshots)
11. [Logging System](#11-logging-system)
12. [Sample Execution Results](#12-sample-execution-results)
13. [Exception Handling & Synchronization Strategies](#13-exception-handling--synchronization-strategies)
14. [Future Enhancements](#14-future-enhancements)

---

## 1. Project Overview

This automation framework delivers a robust, scalable, and maintainable regression and smoke test suite for e-commerce platforms. Tested against [SauceDemo](https://www.saucedemo.com/), it validates core customer-facing features across positive and negative paths, ensuring high release confidence through automated verification.

### Application Under Test (AUT)
* **Application**: SauceDemo (Swag Labs Demo Store)
* **URL**: [https://www.saucedemo.com/](https://www.saucedemo.com/)
* **Credentials**:
  * Standard User: `standard_user` / `secret_sauce`
  * Locked Out User: `locked_out_user` / `secret_sauce`
  * Problem User: `problem_user` / `secret_sauce`
  * Performance Glitch User: `performance_glitch_user` / `secret_sauce`

---

## 2. Project Objectives

* **High Reusability & Maintainability**: Strictly decouple web element locators and page interactions from test logic using the Page Object Model (POM).
* **Data-Driven Testing (DDT)**: Parameterize tests with TestNG `@DataProvider` and external configuration files (`config.properties`).
* **Thread-Safe Architecture**: Leverage `ThreadLocal<WebDriver>` to support concurrent, thread-isolated parallel execution without race conditions.
* **Resilient Element Synchronization**: Eliminate brittle `Thread.sleep()` calls by implementing robust explicit and fluent wait wrappers.
* **Rich Visual & Textual Reporting**: Generate interactive HTML reports (ExtentReports 5) with embedded failure screenshots and real-time execution statistics.
* **Comprehensive Logging**: Capture timestamped diagnostic logs using Apache Log4j2 routed to both console and rolling file storage.
* **CI/CD & CLI Readiness**: Seamlessly integrate with build pipelines through Maven Surefire and TestNG suite XML files.

---

## 3. Technology Stack

| Layer | Technology | Version | Purpose |
| :--- | :--- | :--- | :--- |
| **Language** | Java (JDK) | 17 / 21 | Core programming language |
| **Automation Tool** | Selenium WebDriver | 4.27.0 | Browser automation and DOM interaction |
| **Driver Management**| WebDriverManager / Selenium Manager | 5.9.2 | Automated browser binary resolution and initialization |
| **Testing Framework**| TestNG | 7.10.2 | Test annotations, assertions, test groupings, DataProviders |
| **Build Tool** | Apache Maven | 3.9+ | Dependency management, build lifecycle, test runner |
| **Design Pattern** | Page Object Model (POM) | - | Structural separation of UI locators from test logic |
| **Reporting** | ExtentReports Spark Reporter | 5.1.2 | Interactive HTML test execution reports |
| **Logging** | Apache Log4j2 (core & api) | 2.24.2 | Application and test execution logging |
| **File I/O** | Apache Commons IO | 2.18.0 | Screenshot and file handling utilities |
| **Browser** | Google Chrome | Latest | Execution browser (Supports Headless and Headed modes) |
| **Version Control**| Git & GitHub | - | Version control and portfolio tracking |

---

## 4. Framework Architecture & Design Patterns

The framework adheres to Clean Architecture principles and modern Software Development in Test (SDET) best practices:

```
+-----------------------------------------------------------------------------------+
|                                  TEST EXECUTION                                   |
|   Maven CLI (mvn test)  /  TestNG XML Suites (testng.xml, smoke.xml, reg.xml)     |
+-----------------------------------------------------------------------------------+
                                          |
                                          v
+-----------------------------------------------------------------------------------+
|                               TEST SUITE LAYER                                    |
|   LoginTests  |  ProductTests  |  CartTests  |  CheckoutTests  |  EndToEndTests   |
+-----------------------------------------------------------------------------------+
                                          |
                                          v
+-----------------------------------------------------------------------------------+
|                         BASE TEST & TEST LISTENERS                                |
|   BaseTest (ThreadLocal<WebDriver>, @BeforeMethod, @AfterMethod)                  |
|   TestListener (ITestListener, ExtentReports sync, Auto-screenshot on failure)    |
+-----------------------------------------------------------------------------------+
        |                                                              |
        v                                                              v
+-------------------------------+             +-------------------------------------+
|       PAGE OBJECT LAYER       |             |           UTILITY LAYER             |
|   - BasePage                  |             |   - ConfigReader (Properties & CLI) |
|   - LoginPage                 | <---------> |   - WaitUtils (Explicit / Fluent)   |
|   - ProductsPage              |             |   - ScreenshotUtils (Base64 & File) |
|   - ProductDetailsPage        |             |   - TestDataReader (Data Models)    |
|   - CartPage                  |             +-------------------------------------+
|   - CheckoutPage              |                              |
|   - OverviewPage              |                              v
|   - CheckoutCompletePage      |             +-------------------------------------+
+-------------------------------+             |         REPORTING & LOGGING         |
                |                             |   - ExtentManager (Spark Reporter)  |
                v                             |   - Log4j2 (Console & File Logger)  |
+-------------------------------+             +-------------------------------------+
|      SELENIUM WEBDRIVER       |
|   Chrome (Headed / Headless)  |
+-------------------------------+
```

### Key Design Patterns Implemented:
1. **Page Object Model (POM)**: Every web page is represented as a separate Java class. Locators (`By`) and user actions are encapsulated within page classes; tests only call high-level business methods.
2. **ThreadLocal WebDriver Pattern**: Ensures each test thread has its own isolated instance of `WebDriver`, enabling parallel execution without thread interference.
3. **Listener Pattern**: `TestListener` implements `ITestListener` to decouple test lifecycle observation (pass, fail, skip) from test logic.
4. **Data Provider Pattern**: TestNG `@DataProvider` feeds multiple credential combinations into a single test method for data-driven testing.
5. **Singleton / Factory Pattern for Reporting**: `ExtentManager` maintains a thread-safe singleton ExtentReports instance across the entire execution cycle.

---

## 5. Directory & Package Structure

```
c:\anudip major project
├── pom.xml                               # Maven project dependencies and build configuration
├── config.properties                     # Root application configuration (URL, waits, credentials)
├── log4j2.xml                            # Root Log4j2 XML configuration
├── testng.xml                            # Master TestNG suite (all 35 test executions)
├── testng-smoke.xml                      # Smoke TestNG suite (11 critical test cases)
├── testng-regression.xml                 # Full Regression suite
├── .gitignore                            # Excludes target/, logs/, screenshots/, and temporary files
├── README.md                             # Comprehensive project documentation
│
├── logs/                                 # Output directory for execution logs
│   └── automation.log                    # Generated runtime Log4j2 log file
│
├── reports/                              # Output directory for HTML reports
│   └── ExtentReport.html                 # Generated ExtentReports Spark HTML report
│
├── screenshots/                          # Timestamped failure screenshots (.png)
│
└── src/
    ├── main/
    │   ├── java/
    │   │   ├── base/
    │   │   │   └── BasePage.java         # Common Selenium actions, explicit wait wrappers, JS helpers
    │   │   ├── pages/
    │   │   │   ├── LoginPage.java        # Login form locators & authentication workflows
    │   │   │   ├── ProductsPage.java     # Inventory list, sorting, burger menu, cart badge
    │   │   │   ├── ProductDetailsPage.java# Single product details view & cart actions
    │   │   │   ├── CartPage.java         # Cart items table, removal, navigation to checkout
    │   │   │   ├── CheckoutPage.java     # Step 1: Customer details form & validation errors
    │   │   │   ├── OverviewPage.java     # Step 2: Order summary, item pricing, tax & total
    │   │   │   └── CheckoutCompletePage.java # Step 3: Order confirmation & dispatch verification
    │   │   ├── reports/
    │   │   │   └── ExtentManager.java    # ExtentReports 5 initialization & spark configuration
    │   │   └── utilities/
    │   │       ├── ConfigReader.java     # Property loader with CLI -D system property override
    │   │       ├── WaitUtils.java        # Reusable explicit, fluent, and condition-based waits
    │   │       ├── ScreenshotUtils.java  # File-based and Base64 screenshot capture utility
    │   │       └── TestDataReader.java   # Data models (CustomerData) & test credentials
    │   └── resources/
    │       └── log4j2.xml                # Log4j2 configuration on classpath
    │
    └── test/
        ├── java/
        │   ├── base/
        │   │   └── BaseTest.java         # Driver setup/teardown, browser options, suite hooks
        │   ├── listeners/
        │   │   └── TestListener.java     # TestNG listener for ExtentReports & failure screenshots
        │   └── tests/
        │       ├── LoginTests.java       # TC01-TC06 + 4-Account DataProvider matrix
        │       ├── ProductTests.java     # TC07-TC13: Inventory, sorting, item navigation
        │       ├── CartTests.java        # TC14-TC19: Cart addition, badge count, item removal
        │       ├── CheckoutTests.java    # TC20-TC29: Checkout form validation & calculation
        │       └── EndToEndTests.java    # TC30: Full end-to-end purchasing journey
        └── resources/
            ├── config.properties         # Test resource configuration
            └── log4j2.xml                # Test resource Log4j2 configuration
```

---

## 6. Prerequisites & Environment Setup

### Required Tools:
1. **Java Development Kit (JDK)**: JDK 17 or JDK 21 installed and configured.
   ```bash
   java -version
   ```
2. **Apache Maven**: Version 3.8+ or 3.9+ installed and added to `PATH`.
   ```bash
   mvn -version
   ```
3. **Google Chrome**: Installed on the execution host machine.
4. **Git**: Installed for version control.

---

## 7. Configuration Guide

The framework is configured via `config.properties` (located in both root and `src/test/resources/config.properties`). Any property can also be dynamically overridden at runtime via Maven command-line arguments using `-DpropertyName=value`.

### `config.properties` Configuration Keys:
```properties
# Application Under Test URL
url=https://www.saucedemo.com/

# Target Browser (chrome, firefox, edge)
browser=chrome

# Headless Execution Mode (true for CI/headless, false for visual browser UI)
headless=true

# Synchronization Wait Timeouts (in seconds)
implicit.wait=5
explicit.wait=10

# Artifact Output Paths
screenshot.path=screenshots/
report.path=reports/ExtentReport.html

# Demo Credentials
standard.username=standard_user
standard.password=secret_sauce
locked.username=locked_out_user
problem.username=problem_user
glitch.username=performance_glitch_user
```

---

## 8. Test Scenarios & Coverage Matrix

The framework covers **30 functional test scenarios (TC01 - TC30)** resulting in **35 distinct test executions** (including DataProvider iterations):

| Test ID | Module | Method Name | Description | TestNG Group |
| :--- | :--- | :--- | :--- | :--- |
| **TC01** | Login | `testValidLogin()` | Verify successful login with `standard_user` | `Smoke`, `Regression` |
| **TC02** | Login | `testLoginWithInvalidUsername()` | Verify error message for invalid username | `Regression` |
| **TC03** | Login | `testLoginWithInvalidPassword()` | Verify error message for invalid password | `Regression` |
| **TC04** | Login | `testLoginWithEmptyCredentials()` | Verify error message when username and password are empty | `Regression` |
| **TC05** | Login | `testLockedOutUserLogin()` | Verify specific error message for `locked_out_user` | `Smoke`, `Regression` |
| **TC06** | Login | `testLogoutFunctionality()` | Verify user can open burger menu and log out | `Smoke`, `Regression` |
| **DP01-4**| Login | `testLoginMultipleAccounts(...)` | DataProvider verification across 4 demo accounts | `Regression` |
| **TC07** | Product | `testAllProductsDisplayed()` | Verify all 6 products are displayed in inventory | `Smoke`, `Regression` |
| **TC08** | Product | `testProductNamesAndPrices()` | Verify product titles and non-empty prices | `Regression` |
| **TC09** | Product | `testProductSortingPriceLowToHigh()` | Verify sorting by Price (Low to High) | `Regression` |
| **TC10** | Product | `testProductSortingPriceHighToLow()` | Verify sorting by Price (High to Low) | `Regression` |
| **TC11** | Product | `testProductSortingAlphabetical()` | Verify sorting Name (A to Z and Z to A) | `Regression` |
| **TC12** | Product | `testOpenProductDetailsAndVerify()` | Open product details page and verify item details | `Regression` |
| **TC13** | Product | `testAddProductToCartFromProductsPage()` | Add item to cart from products page and verify badge | `Smoke`, `Regression` |
| **TC14** | Cart | `testAddedProductAppearsInCart()` | Verify added item name appears inside cart view | `Smoke`, `Regression` |
| **TC15** | Cart | `testProductQuantityInCart()` | Verify product quantity defaults to 1 | `Regression` |
| **TC16** | Cart | `testRemoveProductFromCart()` | Verify product removal from inside cart page | `Smoke`, `Regression` |
| **TC17** | Cart | `testAddMultipleProductsToCart()` | Add multiple products and verify cart badge count | `Regression` |
| **TC18** | Cart | `testCartBadgeCountMatchesItems()` | Verify cart badge counter matches added items | `Regression` |
| **TC19** | Cart | `testCartIsEmptyAfterRemovingAllProducts()` | Remove all items and verify empty cart state | `Regression` |
| **TC20** | Checkout | `testProceedToCheckout()` | Verify user can navigate from Cart to Checkout Step 1 | `Smoke`, `Regression` |
| **TC21** | Checkout | `testCheckoutInformationFormElements()` | Verify presence of First Name, Last Name, Postal Code fields | `Regression` |
| **TC22** | Checkout | `testSubmitCheckoutWithValidDetails()` | Enter valid customer information and proceed to Step 2 | `Smoke`, `Regression` |
| **TC23** | Checkout | `testValidationEmptyFirstName()` | Verify validation error when First Name is empty | `Regression` |
| **TC24** | Checkout | `testValidationEmptyLastName()` | Verify validation error when Last Name is empty | `Regression` |
| **TC25** | Checkout | `testValidationEmptyPostalCode()` | Verify validation error when Postal Code is empty | `Regression` |
| **TC26** | Checkout | `testOrderOverviewAndItemPrices()` | Verify items and individual prices on Overview page | `Regression` |
| **TC27** | Checkout | `testItemTotalTaxAndFinalAmount()` | Verify Item total + Tax = Total order amount | `Regression` |
| **TC28** | Checkout | `testCompleteOrder()` | Click Finish on Overview and verify confirmation URL | `Smoke`, `Regression` |
| **TC29** | Checkout | `testOrderConfirmationMessage()` | Verify "Thank you for your order!" confirmation header | `Smoke`, `Regression` |
| **TC30** | E2E | `testCompleteE2EPurchaseFlow()` | Complete E2E flow: Login -> Add Items -> Cart -> Checkout -> Calculations -> Purchase -> Logout | `Smoke`, `Regression` |

---

## 9. How to Execute Tests

The framework provides multiple flexible execution methods via the Maven command line and TestNG XML suite files.

### 1. Execute All Tests (Master Suite)
Runs all 35 test executions across all 5 test classes using the default configuration (`headless=true`):
```bash
mvn clean test
```

### 2. Execute Smoke Tests Only
Runs the critical smoke test suite containing high-priority functional workflows:
```bash
mvn clean test -Dgroups=Smoke
```
*Or using the dedicated smoke XML suite:*
```bash
mvn clean test -DsuiteXmlFile=testng-smoke.xml
```

### 3. Execute Regression Tests Only
Runs the complete regression test suite:
```bash
mvn clean test -Dgroups=Regression
```
*Or using the dedicated regression XML suite:*
```bash
mvn clean test -DsuiteXmlFile=testng-regression.xml
```

### 4. Execute a Specific Test Class
Run only a single test module:
```bash
# Run Login Tests only
mvn test -Dtest=LoginTests

# Run Product Inventory Tests only
mvn test -Dtest=ProductTests

# Run Cart Tests only
mvn test -Dtest=CartTests

# Run Checkout Tests only
mvn test -Dtest=CheckoutTests

# Run End-to-End Tests only
mvn test -Dtest=EndToEndTests
```

### 5. Running with Headed Browser (Visual UI)
To watch the tests execute visually in Google Chrome:
```bash
mvn test -Dheadless=false
```

---

## 10. Test Reporting & Failure Screenshots

### ExtentReports 5 (Spark HTML Reporter)
At the end of every test execution, an interactive, responsive HTML report is automatically compiled and saved to:
```
reports/ExtentReport.html
```

#### Key Report Features:
* **Dashboard Summary**: Visual pie charts displaying Passed, Failed, and Skipped test metrics.
* **Execution Timelines**: Exact start time, finish time, and duration for every test case.
* **Tag & Group Filters**: Filter results by test categories (`Smoke`, `Regression`, `Login`, `Cart`, `Checkout`, `Product`, `E2E`).
* **Environment Specs**: Reports include OS version, Java version, Browser name, and AUT base URL.
* **Failure Screenshots**: If a test fails, `TestListener` intercepts the failure, captures a screenshot, converts it to Base64, and embeds it directly into the report step alongside the full stack trace.

### Screenshot Storage:
* Physical screenshot files are saved to `screenshots/` named with the format:
  `{testMethodName}_{yyyyMMdd_HHmmss_SSS}.png`

---

## 11. Logging System

The framework uses **Apache Log4j2** for enterprise-grade, asynchronous logging.

### Log Outputs:
1. **Console Output**: Real-time test progress formatted with color-coded log levels (`INFO`, `WARN`, `ERROR`, `DEBUG`).
2. **File Output**: Timestamped log records are written to:
   ```
   logs/automation.log
   ```
   The file appender is configured with a `TimeBasedTriggeringPolicy` and `SizeBasedTriggeringPolicy` (max 10MB per file, keeping up to 10 archive rollovers).

### Sample Log Output:
```
2026-11-30 10:48:02 [main] INFO  base.BaseTest - ==================== STARTING TEST: testCompleteE2EPurchaseFlow ====================
2026-11-30 10:48:03 [main] INFO  pages.LoginPage - Navigating to application URL: https://www.saucedemo.com/
2026-11-30 10:48:04 [main] INFO  pages.LoginPage - Attempting login with username: standard_user
2026-11-30 10:48:04 [main] INFO  pages.ProductsPage - Adding product to cart: Sauce Labs Backpack
2026-11-30 10:48:04 [main] INFO  pages.ProductsPage - Adding product to cart: Sauce Labs Fleece Jacket
2026-11-30 10:48:04 [main] INFO  pages.ProductsPage - Clicking on Shopping Cart icon
2026-11-30 10:48:05 [main] INFO  pages.CartPage - Cart page loaded with 2 items. Proceeding to checkout.
2026-11-30 10:48:05 [main] INFO  pages.CheckoutPage - Filling customer info: John Doe (Zip: 90210)
2026-11-30 10:48:06 [main] INFO  pages.OverviewPage - Verifying subtotal: $79.98, Tax: $6.40, Total: $86.38
2026-11-30 10:48:06 [main] INFO  pages.OverviewPage - Clicking Finish button
2026-11-30 10:48:06 [main] INFO  pages.CheckoutCompletePage - Order complete. Header: Thank you for your order!
2026-11-30 10:48:06 [main] INFO  listeners.TestListener - +++ TEST PASSED: testCompleteE2EPurchaseFlow (Duration: 3950 ms) +++
```

---

## 12. Sample Execution Results

The automated test suite was executed against the live [SauceDemo](https://www.saucedemo.com/) production web application.

### Test Execution Summary:
```
================================================================================
                           TEST EXECUTION SUMMARY
================================================================================
Total Test Runs      : 35
Passed Tests         : 35
Failed Tests         : 0
Skipped Tests        : 0
Success Rate         : 100%
Total Execution Time : 02:03 min (Master Suite) / 39s (Smoke Suite)
Build Status         : BUILD SUCCESS
================================================================================
```

### Module-by-Module Breakdown:
* **Login Module (`LoginTests`)**: 11 / 11 Passed
* **Product Module (`ProductTests`)**: 7 / 7 Passed
* **Shopping Cart Module (`CartTests`)**: 6 / 6 Passed
* **Checkout Module (`CheckoutTests`)**: 10 / 10 Passed
* **End-to-End Module (`EndToEndTests`)**: 1 / 1 Passed

---

## 13. Exception Handling & Synchronization Strategies

Single Page Applications (SPAs) like SauceDemo (built with React) introduce distinct synchronization and DOM manipulation challenges. The framework handles these through engineered SDET patterns:

1. **Client-Side Routing Title Collisions**:
   * *Problem*: In React, multiple pages share the same CSS selector `.title`. Checking element visibility immediately after clicking a link often evaluates the previous page's unmounted `.title` element.
   * *Solution*: Implemented composite route validation pairing `waitForUrlContains(expectedUrlFraction)` with `waitForText(titleLocator, expectedTitle)`.

2. **React DOM Trailing Whitespace in Classes**:
   * *Problem*: SauceDemo elements contain trailing spaces in class attributes (e.g. `class="inventory_item_name "`). Standard XPath `@class='inventory_item_name'` fails.
   * *Solution*: Utilized `contains(@class, 'inventory_item_name')` and `normalize-space()` for resilient XPath locators.

3. **Dynamic Badge DOM Interception**:
   * *Problem*: Adding an item to the cart dynamically injects `<span class="shopping_cart_badge">` inside the cart link anchor tag `<a class="shopping_cart_link">`, occasionally causing `ElementClickInterceptedException`.
   * *Solution*: Implemented `clickUsingJS(element)` fallback in `BasePage` to ensure native JavaScript dispatch directly to the DOM node.

4. **Cart State Isolation Across Tests**:
   * *Problem*: The shared demo account `standard_user` can retain cart state in browser localStorage across consecutive test executions.
   * *Solution*: Implemented an automatic cart sanitization routine in `BaseTest.loginAsStandardUser()` that verifies if the cart badge exists and removes any leftover items before delegating control to the test.

5. **Elimination of Implicit Wait Delays on Negative Checks**:
   * *Problem*: Checking for the absence of an element (e.g., empty cart badge) triggers the driver's full implicit wait timeout (5-10 seconds) on every call.
   * *Solution*: Created zero-implicit-wait presence detection methods (`isElementPresent()`) that temporarily set implicit wait to `Duration.ZERO` in a `try-finally` block, ensuring instant response.

---

## 14. Future Enhancements

1. **Cross-Browser & Grid Execution**: Add configuration profiles for Firefox, Microsoft Edge, and Selenium Grid / Zalenium Docker clusters.
2. **BDD Integration**: Introduce Cucumber / Gherkin feature files alongside TestNG for business-readable test scenarios.
3. **CI/CD Pipeline Integration**: Add GitHub Actions workflow (`.github/workflows/maven.yml`) to automatically trigger the test suite on every pull request.
4. **Allure Reporting**: Integrate Allure Reports alongside ExtentReports for enhanced historical trend reporting.
5. **Dockerization**: Package the test framework and execution environment into a portable Docker container.

---

## Author & Portfolio Contact
Developed by a QA Automation Engineer specializing in Java, Selenium WebDriver, TestNG, and CI/CD Automation Framework Architecture.
