package pages;

import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object representing the Order Completion Page (https://www.saucedemo.com/checkout-complete.html).
 * Displays order confirmation message, pony express graphic, and back-to-home button.
 */
public class CheckoutCompletePage extends BasePage {

    // Locators
    private final By pageTitle = By.className("title");
    private final By completeHeader = By.className("complete-header");
    private final By completeText = By.className("complete-text");
    private final By backHomeButton = By.id("back-to-products");
    private final By ponyExpressImage = By.className("pony_express");

    public CheckoutCompletePage(WebDriver driver) {
        super(driver);
    }

    public boolean isOrderCompletePageLoaded() {
        waitUtils.waitForUrlContains("checkout-complete.html");
        return waitUtils.waitForText(pageTitle, "Checkout: Complete!");
    }

    public String getConfirmationHeader() {
        return getText(completeHeader);
    }

    public String getConfirmationMessage() {
        return getText(completeText);
    }

    public boolean isPonyImageDisplayed() {
        return isDisplayed(ponyExpressImage);
    }

    public ProductsPage clickBackHome() {
        logger.info("Clicking back to products button");
        click(backHomeButton);
        waitUtils.waitForUrlContains("inventory.html");
        return new ProductsPage(driver);
    }
}
