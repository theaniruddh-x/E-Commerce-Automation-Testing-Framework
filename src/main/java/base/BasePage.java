package base;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.Select;
import utilities.WaitUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * BasePage serves as the parent class for all Page Object classes.
 * Contains common WebDriver actions, synchronized waits, and resilient interaction logic.
 */
public abstract class BasePage {

    protected WebDriver driver;
    protected WaitUtils waitUtils;
    protected Logger logger;

    public BasePage(WebDriver driver) {
        this.driver = driver;
        this.waitUtils = new WaitUtils(driver);
        this.logger = LogManager.getLogger(this.getClass());
    }

    /**
     * Clicks an element after waiting for it to be clickable.
     * Retries once on StaleElementReferenceException or ElementClickInterceptedException using JavaScript click as a fallback.
     */
    protected void click(By locator) {
        try {
            logger.debug("Attempting to click locator: {}", locator);
            WebElement element = waitUtils.waitForClickability(locator);
            element.click();
            logger.info("Clicked element: {}", locator);
        } catch (StaleElementReferenceException e) {
            logger.warn("StaleElementReferenceException encountered for {}. Retrying once...", locator);
            WebElement element = waitUtils.waitForClickability(locator);
            element.click();
        } catch (ElementClickInterceptedException e) {
            logger.warn("ElementClickInterceptedException for {}. Falling back to JavaScript click.", locator);
            clickUsingJS(locator);
        } catch (Exception e) {
            logger.error("Failed to click element: {}. Error: {}", locator, e.getMessage());
            throw e;
        }
    }

    /**
     * Types text into an element after waiting for visibility and clearing existing text.
     */
    protected void type(By locator, String text) {
        try {
            logger.debug("Typing '{}' into locator: {}", text, locator);
            WebElement element = waitUtils.waitForVisibility(locator);
            element.clear();
            if (text != null && !text.isEmpty()) {
                element.sendKeys(text);
            }
            logger.info("Entered text into: {}", locator);
        } catch (Exception e) {
            logger.error("Failed to type text into locator {}: {}", locator, e.getMessage());
            throw e;
        }
    }

    /**
     * Gets the visible text of an element after waiting for visibility.
     */
    protected String getText(By locator) {
        try {
            WebElement element = waitUtils.waitForVisibility(locator);
            String text = element.getText().trim();
            logger.debug("Retrieved text '{}' from locator: {}", text, locator);
            return text;
        } catch (Exception e) {
            logger.error("Failed to retrieve text from locator {}: {}", locator, e.getMessage());
            throw e;
        }
    }

    /**
     * Checks if an element is currently displayed.
     */
    protected boolean isDisplayed(By locator) {
        try {
            WebElement element = waitUtils.waitForVisibility(locator);
            return element.isDisplayed();
        } catch (TimeoutException | NoSuchElementException e) {
            logger.debug("Element not displayed: {}", locator);
            return false;
        }
    }

    /**
     * Checks if an element is present in the DOM without triggering implicit wait delays.
     */
    protected boolean isElementPresent(By locator) {
        driver.manage().timeouts().implicitlyWait(java.time.Duration.ZERO);
        try {
            return !driver.findElements(locator).isEmpty();
        } catch (Exception e) {
            return false;
        } finally {
            driver.manage().timeouts().implicitlyWait(java.time.Duration.ofSeconds(utilities.ConfigReader.getImplicitWait()));
        }
    }

    /**
     * Gets the value attribute of an element.
     */
    protected String getAttribute(By locator, String attributeName) {
        try {
            WebElement element = waitUtils.waitForPresence(locator);
            return element.getAttribute(attributeName);
        } catch (Exception e) {
            logger.error("Failed to get attribute '{}' from locator {}: {}", attributeName, locator, e.getMessage());
            throw e;
        }
    }

    /**
     * Selects an option from a dropdown by visible text.
     */
    protected void selectByVisibleText(By locator, String visibleText) {
        try {
            WebElement selectElement = waitUtils.waitForVisibility(locator);
            Select select = new Select(selectElement);
            select.selectByVisibleText(visibleText);
            logger.info("Selected option '{}' from dropdown: {}", visibleText, locator);
        } catch (Exception e) {
            logger.error("Failed to select option '{}' from dropdown {}: {}", visibleText, locator, e.getMessage());
            throw e;
        }
    }

    /**
     * Selects an option from a dropdown by value attribute.
     */
    protected void selectByValue(By locator, String value) {
        try {
            WebElement selectElement = waitUtils.waitForVisibility(locator);
            Select select = new Select(selectElement);
            select.selectByValue(value);
            logger.info("Selected value '{}' from dropdown: {}", value, locator);
        } catch (Exception e) {
            logger.error("Failed to select value '{}' from dropdown {}: {}", value, locator, e.getMessage());
            throw e;
        }
    }

    /**
     * Clicks an element using JavaScript.
     */
    protected void clickUsingJS(By locator) {
        try {
            WebElement element = driver.findElement(locator);
            JavascriptExecutor js = (JavascriptExecutor) driver;
            js.executeScript("arguments[0].click();", element);
            logger.info("Clicked element using JavaScript: {}", locator);
        } catch (Exception e) {
            logger.error("JavaScript click failed for {}: {}", locator, e.getMessage());
            throw e;
        }
    }

    /**
     * Scrolls an element into view using JavaScript.
     */
    protected void scrollToElement(By locator) {
        try {
            WebElement element = waitUtils.waitForPresence(locator);
            JavascriptExecutor js = (JavascriptExecutor) driver;
            js.executeScript("arguments[0].scrollIntoView({behavior: 'smooth', block: 'center'});", element);
        } catch (Exception e) {
            logger.error("Failed to scroll to locator {}: {}", locator, e.getMessage());
        }
    }

    /**
     * Returns a list of text values for all matching elements.
     */
    protected List<String> getListOfTexts(By locator) {
        List<String> textList = new ArrayList<>();
        List<WebElement> elements = driver.findElements(locator);
        for (WebElement element : elements) {
            textList.add(element.getText().trim());
        }
        return textList;
    }

    /**
     * Gets the page title.
     */
    public String getPageTitle() {
        return driver.getTitle();
    }

    /**
     * Gets the current URL.
     */
    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }
}
