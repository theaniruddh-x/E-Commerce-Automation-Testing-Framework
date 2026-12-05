package pages;

import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object representing Step 1 of Checkout (https://www.saucedemo.com/checkout-step-one.html).
 * Handles input of customer information (First Name, Last Name, Postal Code) and validation errors.
 */
public class CheckoutPage extends BasePage {

    // Locators
    private final By pageTitle = By.className("title");
    private final By firstNameInput = By.id("first-name");
    private final By lastNameInput = By.id("last-name");
    private final By postalCodeInput = By.id("postal-code");
    private final By continueButton = By.id("continue");
    private final By cancelButton = By.id("cancel");
    private final By errorMessage = By.cssSelector("[data-test='error']");

    public CheckoutPage(WebDriver driver) {
        super(driver);
    }

    public boolean isCheckoutPageLoaded() {
        waitUtils.waitForUrlContains("checkout-step-one.html");
        return waitUtils.waitForText(pageTitle, "Checkout: Your Information");
    }

    public CheckoutPage enterFirstName(String firstName) {
        type(firstNameInput, firstName);
        return this;
    }

    public CheckoutPage enterLastName(String lastName) {
        type(lastNameInput, lastName);
        return this;
    }

    public CheckoutPage enterPostalCode(String postalCode) {
        type(postalCodeInput, postalCode);
        return this;
    }

    public CheckoutPage fillCustomerInformation(String firstName, String lastName, String postalCode) {
        logger.info("Filling checkout info - First: '{}', Last: '{}', Zip: '{}'", firstName, lastName, postalCode);
        enterFirstName(firstName);
        enterLastName(lastName);
        enterPostalCode(postalCode);
        return this;
    }

    public OverviewPage clickContinue() {
        logger.info("Submitting customer information to proceed to overview");
        click(continueButton);
        return new OverviewPage(driver);
    }

    public CheckoutPage clickContinueExpectingFailure() {
        logger.info("Clicking continue expecting validation error");
        click(continueButton);
        return this;
    }

    public CartPage clickCancel() {
        logger.info("Canceling checkout");
        click(cancelButton);
        return new CartPage(driver);
    }

    public String getErrorMessage() {
        return getText(errorMessage);
    }

    public boolean isErrorMessageDisplayed() {
        return isDisplayed(errorMessage);
    }

    public void clearForm() {
        driver.findElement(firstNameInput).clear();
        driver.findElement(lastNameInput).clear();
        driver.findElement(postalCodeInput).clear();
    }
}
