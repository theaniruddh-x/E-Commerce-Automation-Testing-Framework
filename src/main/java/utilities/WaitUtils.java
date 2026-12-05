package utilities;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Utility class providing robust, configurable explicit and fluent waits.
 * Avoids thread sleeps and handles transient NoSuchElementException and StaleElementReferenceException.
 */
public class WaitUtils {

    private static final Logger logger = LogManager.getLogger(WaitUtils.class);
    private final WebDriver driver;
    private final Duration defaultTimeout;

    public WaitUtils(WebDriver driver) {
        this.driver = driver;
        this.defaultTimeout = Duration.ofSeconds(ConfigReader.getExplicitWait());
    }

    public WaitUtils(WebDriver driver, int timeoutInSeconds) {
        this.driver = driver;
        this.defaultTimeout = Duration.ofSeconds(timeoutInSeconds);
    }

    public WebDriverWait getWait() {
        return new WebDriverWait(driver, defaultTimeout);
    }

    public WebDriverWait getWait(Duration timeout) {
        return new WebDriverWait(driver, timeout);
    }

    public WebElement waitForVisibility(By locator) {
        try {
            return getWait().until(ExpectedConditions.visibilityOfElementLocated(locator));
        } catch (TimeoutException e) {
            logger.error("Timed out waiting for visibility of locator: {}", locator);
            throw e;
        }
    }

    public WebElement waitForVisibility(WebElement element) {
        try {
            return getWait().until(ExpectedConditions.visibilityOf(element));
        } catch (TimeoutException e) {
            logger.error("Timed out waiting for visibility of element: {}", element);
            throw e;
        }
    }

    public WebElement waitForClickability(By locator) {
        try {
            return getWait().until(ExpectedConditions.elementToBeClickable(locator));
        } catch (TimeoutException e) {
            logger.error("Timed out waiting for clickability of locator: {}", locator);
            throw e;
        }
    }

    public WebElement waitForClickability(WebElement element) {
        try {
            return getWait().until(ExpectedConditions.elementToBeClickable(element));
        } catch (TimeoutException e) {
            logger.error("Timed out waiting for clickability of element: {}", element);
            throw e;
        }
    }

    public WebElement waitForPresence(By locator) {
        try {
            return getWait().until(ExpectedConditions.presenceOfElementLocated(locator));
        } catch (TimeoutException e) {
            logger.error("Timed out waiting for presence of locator: {}", locator);
            throw e;
        }
    }

    public List<WebElement> waitForPresenceOfAll(By locator) {
        try {
            return getWait().until(ExpectedConditions.presenceOfAllElementsLocatedBy(locator));
        } catch (TimeoutException e) {
            logger.error("Timed out waiting for presence of all elements: {}", locator);
            throw e;
        }
    }

    public List<WebElement> waitForVisibilityOfAll(By locator) {
        try {
            return getWait().until(ExpectedConditions.visibilityOfAllElementsLocatedBy(locator));
        } catch (TimeoutException e) {
            logger.error("Timed out waiting for visibility of all elements: {}", locator);
            throw e;
        }
    }

    public boolean waitForInvisibility(By locator) {
        try {
            return getWait().until(ExpectedConditions.invisibilityOfElementLocated(locator));
        } catch (TimeoutException e) {
            logger.error("Timed out waiting for invisibility of locator: {}", locator);
            return false;
        }
    }

    public boolean waitForText(By locator, String expectedText) {
        try {
            return getWait().until(ExpectedConditions.textToBePresentInElementLocated(locator, expectedText));
        } catch (TimeoutException e) {
            logger.error("Timed out waiting for text '{}' in locator: {}", expectedText, locator);
            return false;
        }
    }

    public boolean waitForUrlContains(String fraction) {
        try {
            return getWait().until(ExpectedConditions.urlContains(fraction));
        } catch (TimeoutException e) {
            logger.error("Timed out waiting for URL to contain '{}'. Current URL: {}", fraction, driver.getCurrentUrl());
            return false;
        }
    }

    public WebElement fluentWait(By locator, int timeoutSeconds, int pollingMillis) {
        FluentWait<WebDriver> wait = new FluentWait<>(driver)
                .withTimeout(Duration.ofSeconds(timeoutSeconds))
                .pollingEvery(Duration.ofMillis(pollingMillis))
                .ignoring(NoSuchElementException.class)
                .ignoring(StaleElementReferenceException.class);
        return wait.until(d -> d.findElement(locator));
    }
}
