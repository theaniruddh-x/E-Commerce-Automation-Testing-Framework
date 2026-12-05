package pages;

import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.ArrayList;
import java.util.List;

/**
 * Page Object representing the Shopping Cart Page (https://www.saucedemo.com/cart.html).
 * Encapsulates cart items verification, quantity checks, removal, and checkout initiation.
 */
public class CartPage extends BasePage {

    // Locators
    private final By pageTitle = By.className("title");
    private final By cartItems = By.className("cart_item");
    private final By itemNames = By.className("inventory_item_name");
    private final By itemPrices = By.className("inventory_item_price");
    private final By continueShoppingButton = By.id("continue-shopping");
    private final By checkoutButton = By.id("checkout");

    public CartPage(WebDriver driver) {
        super(driver);
    }

    public boolean isCartPageLoaded() {
        waitUtils.waitForUrlContains("cart.html");
        return waitUtils.waitForText(pageTitle, "Your Cart");
    }

    public int getCartItemCount() {
        return driver.findElements(cartItems).size();
    }

    public List<String> getCartItemNames() {
        List<String> names = new ArrayList<>();
        List<WebElement> elements = driver.findElements(itemNames);
        for (WebElement element : elements) {
            names.add(element.getText().trim());
        }
        return names;
    }

    public List<Double> getCartItemPrices() {
        List<Double> prices = new ArrayList<>();
        List<WebElement> elements = driver.findElements(itemPrices);
        for (WebElement element : elements) {
            String raw = element.getText().replace("$", "").trim();
            prices.add(Double.parseDouble(raw));
        }
        return prices;
    }

    public int getItemQuantity(String productName) {
        By quantityLocator = By.xpath("//*[contains(@class, 'inventory_item_name') and normalize-space(text())='" + productName + "']/ancestor::div[contains(@class, 'cart_item')]//*[contains(@class, 'cart_quantity')]");
        String qty = getText(quantityLocator);
        return Integer.parseInt(qty.trim());
    }

    public boolean isProductInCart(String productName) {
        By productLocator = By.xpath("//*[contains(@class, 'inventory_item_name') and normalize-space(text())='" + productName + "']");
        return isElementPresent(productLocator);
    }

    public CartPage removeProductFromCart(String productName) {
        logger.info("Removing '{}' from cart", productName);
        By removeBtn = By.xpath("//*[contains(@class, 'inventory_item_name') and normalize-space(text())='" + productName + "']/ancestor::div[contains(@class, 'cart_item')]//button[contains(@data-test, 'remove') or text()='Remove']");
        click(removeBtn);
        return this;
    }

    public CartPage removeAllProducts() {
        logger.info("Removing all products from cart");
        List<WebElement> removeButtons = driver.findElements(By.xpath("//div[contains(@class, 'cart_item')]//button[contains(@data-test, 'remove') or text()='Remove']"));
        for (WebElement btn : removeButtons) {
            btn.click();
        }
        return this;
    }

    public boolean isCartEmpty() {
        return driver.findElements(cartItems).isEmpty();
    }

    public ProductsPage clickContinueShopping() {
        logger.info("Returning to shopping");
        click(continueShoppingButton);
        return new ProductsPage(driver);
    }

    public CheckoutPage clickCheckout() {
        logger.info("Proceeding to checkout");
        scrollToElement(checkoutButton);
        click(checkoutButton);
        return new CheckoutPage(driver);
    }
}
