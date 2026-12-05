package pages;

import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object representing the Product Details Page (https://www.saucedemo.com/inventory-item.html?id=...).
 * Displays detailed information about a single selected product.
 */
public class ProductDetailsPage extends BasePage {

    // Locators
    private final By backToProductsButton = By.id("back-to-products");
    private final By productName = By.cssSelector(".inventory_details_name");
    private final By productDescription = By.cssSelector(".inventory_details_desc");
    private final By productPrice = By.cssSelector(".inventory_details_price");
    private final By addToCartButton = By.xpath("//button[contains(@data-test, 'add-to-cart') or text()='Add to cart']");
    private final By removeButton = By.xpath("//button[contains(@data-test, 'remove') or text()='Remove']");
    private final By shoppingCartLink = By.className("shopping_cart_link");
    private final By shoppingCartBadge = By.className("shopping_cart_badge");

    public ProductDetailsPage(WebDriver driver) {
        super(driver);
    }

    public boolean isProductDetailsPageLoaded() {
        waitUtils.waitForUrlContains("inventory-item.html");
        return isDisplayed(productName) && isDisplayed(backToProductsButton);
    }

    public String getProductName() {
        return getText(productName);
    }

    public String getProductDescription() {
        return getText(productDescription);
    }

    public String getProductPrice() {
        return getText(productPrice);
    }

    public double getProductPriceAsDouble() {
        String raw = getText(productPrice).replace("$", "").trim();
        return Double.parseDouble(raw);
    }

    public ProductDetailsPage addToCart() {
        logger.info("Adding item to cart from details page");
        click(addToCartButton);
        return this;
    }

    public ProductDetailsPage removeFromCart() {
        logger.info("Removing item from cart from details page");
        click(removeButton);
        return this;
    }

    public boolean isAddToCartButtonDisplayed() {
        return isDisplayed(addToCartButton);
    }

    public boolean isRemoveButtonDisplayed() {
        return isDisplayed(removeButton);
    }

    public ProductsPage clickBackToProducts() {
        logger.info("Returning to products list");
        click(backToProductsButton);
        waitUtils.waitForUrlContains("inventory.html");
        return new ProductsPage(driver);
    }

    public CartPage openCart() {
        logger.info("Opening cart from details page");
        clickUsingJS(shoppingCartLink);
        return new CartPage(driver);
    }

    public int getCartBadgeCount() {
        if (isElementPresent(shoppingCartBadge)) {
            try {
                return Integer.parseInt(getText(shoppingCartBadge).trim());
            } catch (Exception e) {
                return 0;
            }
        }
        return 0;
    }
}
