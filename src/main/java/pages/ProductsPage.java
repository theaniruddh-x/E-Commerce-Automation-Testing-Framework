package pages;

import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.ArrayList;
import java.util.List;

/**
 * Page Object representing the Products Inventory Page (https://www.saucedemo.com/inventory.html).
 * Provides methods for browsing products, sorting, adding/removing items, and navigation.
 */
public class ProductsPage extends BasePage {

    // Locators
    private final By pageTitle = By.className("title");
    private final By inventoryContainer = By.className("inventory_list");
    private final By inventoryItems = By.className("inventory_item");
    private final By itemNames = By.className("inventory_item_name");
    private final By itemPrices = By.className("inventory_item_price");
    private final By sortDropdown = By.className("product_sort_container");
    private final By shoppingCartLink = By.className("shopping_cart_link");
    private final By shoppingCartBadge = By.className("shopping_cart_badge");

    // Hamburger Menu Locators
    private final By menuButton = By.id("react-burger-menu-btn");
    private final By menuWrap = By.cssSelector(".bm-menu-wrap");
    private final By logoutLink = By.id("logout_sidebar_link");
    private final By resetAppStateLink = By.id("reset_sidebar_link");

    public ProductsPage(WebDriver driver) {
        super(driver);
    }

    public boolean isProductsPageLoaded() {
        waitUtils.waitForUrlContains("inventory.html");
        return waitUtils.waitForText(pageTitle, "Products");
    }

    public String getPageTitleText() {
        return getText(pageTitle);
    }

    public int getProductCount() {
        waitUtils.waitForVisibility(inventoryContainer);
        return driver.findElements(inventoryItems).size();
    }

    public List<String> getAllProductNames() {
        waitUtils.waitForVisibility(inventoryContainer);
        List<String> names = new ArrayList<>();
        List<WebElement> elements = driver.findElements(itemNames);
        for (WebElement element : elements) {
            names.add(element.getText().trim());
        }
        return names;
    }

    public List<Double> getAllProductPrices() {
        waitUtils.waitForVisibility(inventoryContainer);
        List<Double> prices = new ArrayList<>();
        List<WebElement> elements = driver.findElements(itemPrices);
        for (WebElement element : elements) {
            String rawPrice = element.getText().replace("$", "").trim();
            prices.add(Double.parseDouble(rawPrice));
        }
        return prices;
    }

    /**
     * Sorts products by dropdown option value:
     * "az" = Name (A to Z)
     * "za" = Name (Z to A)
     * "lohi" = Price (low to high)
     * "hilo" = Price (high to low)
     */
    public ProductsPage selectSortOption(String sortValue) {
        logger.info("Sorting products by: {}", sortValue);
        selectByValue(sortDropdown, sortValue);
        return this;
    }

    public ProductsPage selectSortOptionByText(String text) {
        logger.info("Sorting products by visible text: {}", text);
        selectByVisibleText(sortDropdown, text);
        return this;
    }

    /**
     * Adds a product to the cart by product name.
     */
    public ProductsPage addProductToCart(String productName) {
        logger.info("Adding product to cart: {}", productName);
        By addToCartButton = By.xpath("//*[contains(@class, 'inventory_item_name') and normalize-space(text())='" + productName + "']/ancestor::div[contains(@class, 'inventory_item')]//button[contains(@data-test, 'add-to-cart') or text()='Add to cart']");
        click(addToCartButton);
        return this;
    }

    /**
     * Removes a product from the cart by product name directly on the inventory page.
     */
    public ProductsPage removeProductFromCart(String productName) {
        logger.info("Removing product from cart: {}", productName);
        By removeButton = By.xpath("//*[contains(@class, 'inventory_item_name') and normalize-space(text())='" + productName + "']/ancestor::div[contains(@class, 'inventory_item')]//button[contains(@data-test, 'remove') or text()='Remove']");
        click(removeButton);
        return this;
    }

    public boolean isRemoveButtonDisplayed(String productName) {
        By removeButton = By.xpath("//*[contains(@class, 'inventory_item_name') and normalize-space(text())='" + productName + "']/ancestor::div[contains(@class, 'inventory_item')]//button[contains(@data-test, 'remove') or text()='Remove']");
        return isDisplayed(removeButton);
    }

    public boolean isAddToCartButtonDisplayed(String productName) {
        By addToCartButton = By.xpath("//*[contains(@class, 'inventory_item_name') and normalize-space(text())='" + productName + "']/ancestor::div[contains(@class, 'inventory_item')]//button[contains(@data-test, 'add-to-cart') or text()='Add to cart']");
        return isDisplayed(addToCartButton);
    }

    /**
     * Clicks on the product name to navigate to its details page.
     */
    public ProductDetailsPage openProductDetails(String productName) {
        logger.info("Navigating to details for product: {}", productName);
        By productLink = By.xpath("//*[contains(@class, 'inventory_item_name') and normalize-space(text())='" + productName + "']");
        scrollToElement(productLink);
        clickUsingJS(productLink);
        return new ProductDetailsPage(driver);
    }

    /**
     * Returns the cart badge number, or 0 if empty/no badge displayed.
     */
    public int getCartBadgeCount() {
        if (isElementPresent(shoppingCartBadge)) {
            try {
                String text = getText(shoppingCartBadge);
                return Integer.parseInt(text.trim());
            } catch (Exception e) {
                return 0;
            }
        }
        return 0;
    }

    public boolean isCartBadgeDisplayed() {
        return isElementPresent(shoppingCartBadge);
    }

    /**
     * Navigates to the shopping cart page.
     */
    public CartPage openCart() {
        logger.info("Opening Shopping Cart");
        clickUsingJS(shoppingCartLink);
        return new CartPage(driver);
    }

    /**
     * Logs out of SauceDemo via the burger menu.
     */
    public LoginPage logout() {
        logger.info("Performing logout");
        click(menuButton);
        waitUtils.waitForPresence(logoutLink);
        // Wait for burger menu animation drawer to become active
        try {
            waitUtils.getWait().until(d -> {
                WebElement wrap = d.findElement(menuWrap);
                String ariaHidden = wrap.getAttribute("aria-hidden");
                return ariaHidden != null && ariaHidden.equalsIgnoreCase("false");
            });
        } catch (Exception e) {
            logger.debug("Menu drawer animation wait completed or timed out: {}", e.getMessage());
        }
        clickUsingJS(logoutLink);
        waitUtils.waitForVisibility(By.id("login-button"));
        return new LoginPage(driver);
    }

    /**
     * Resets app state via burger menu.
     */
    public ProductsPage resetAppState() {
        click(menuButton);
        waitUtils.waitForPresence(resetAppStateLink);
        try {
            waitUtils.getWait().until(d -> {
                WebElement wrap = d.findElement(menuWrap);
                String ariaHidden = wrap.getAttribute("aria-hidden");
                return ariaHidden != null && ariaHidden.equalsIgnoreCase("false");
            });
        } catch (Exception e) {
            logger.debug("Menu drawer animation wait completed or timed out: {}", e.getMessage());
        }
        clickUsingJS(resetAppStateLink);
        return this;
    }
}
