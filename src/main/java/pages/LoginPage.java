package pages;

import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object representing the SauceDemo Login Page (https://www.saucedemo.com/).
 * Encapsulates login form elements, error messages, and authentication flows.
 */
public class LoginPage extends BasePage {

    // Locators
    private final By usernameInput = By.id("user-name");
    private final By passwordInput = By.id("password");
    private final By loginButton = By.id("login-button");
    private final By errorMessage = By.cssSelector("[data-test='error']");
    private final By loginLogo = By.className("login_logo");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage enterUsername(String username) {
        type(usernameInput, username);
        return this;
    }

    public LoginPage enterPassword(String password) {
        type(passwordInput, password);
        return this;
    }

    public void clickLoginButton() {
        click(loginButton);
    }

    /**
     * Performs standard login and returns ProductsPage upon success.
     */
    public ProductsPage login(String username, String password) {
        logger.info("Performing login with username: {}", username);
        enterUsername(username);
        enterPassword(password);
        clickLoginButton();
        return new ProductsPage(driver);
    }

    /**
     * Performs login expecting an error (negative test cases).
     */
    public LoginPage loginExpectingFailure(String username, String password) {
        logger.info("Attempting invalid login with username: {}", username);
        enterUsername(username);
        enterPassword(password);
        clickLoginButton();
        return this;
    }

    public String getErrorMessage() {
        return getText(errorMessage);
    }

    public boolean isErrorMessageDisplayed() {
        return isDisplayed(errorMessage);
    }

    public boolean isLoginPageLoaded() {
        return isDisplayed(loginButton) && isDisplayed(usernameInput);
    }

    public void clearFields() {
        driver.findElement(usernameInput).clear();
        driver.findElement(passwordInput).clear();
    }
}
