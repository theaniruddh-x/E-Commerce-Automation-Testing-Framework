package pages;

import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.ArrayList;
import java.util.List;

/**
 * Page Object representing Step 2 of Checkout (https://www.saucedemo.com/checkout-step-two.html).
 * Displays order items, payment info, shipping info, subtotal, tax, and final amount.
 */
public class OverviewPage extends BasePage {

    // Locators
    private final By pageTitle = By.className("title");
    private final By cartItems = By.className("cart_item");
    private final By itemNames = By.className("inventory_item_name");
    private final By itemPrices = By.className("inventory_item_price");
    private final By subtotalLabel = By.className("summary_subtotal_label");
    private final By taxLabel = By.className("summary_tax_label");
    private final By totalLabel = By.className("summary_total_label");
    private final By finishButton = By.id("finish");
    private final By cancelButton = By.id("cancel");

    public OverviewPage(WebDriver driver) {
        super(driver);
    }

    public boolean isOverviewPageLoaded() {
        waitUtils.waitForUrlContains("checkout-step-two.html");
        return waitUtils.waitForText(pageTitle, "Checkout: Overview");
    }

    public int getOverviewItemCount() {
        return driver.findElements(cartItems).size();
    }

    public List<String> getOverviewItemNames() {
        List<String> names = new ArrayList<>();
        List<WebElement> elements = driver.findElements(itemNames);
        for (WebElement el : elements) {
            names.add(el.getText().trim());
        }
        return names;
    }

    public List<Double> getOverviewItemPrices() {
        List<Double> prices = new ArrayList<>();
        List<WebElement> elements = driver.findElements(itemPrices);
        for (WebElement el : elements) {
            String raw = el.getText().replace("$", "").trim();
            prices.add(Double.parseDouble(raw));
        }
        return prices;
    }

    /**
     * Extracts item subtotal from text like "Item total: $29.99".
     */
    public double getItemSubtotal() {
        String text = getText(subtotalLabel);
        String rawNumber = text.replaceAll("[^0-9.]", "").trim();
        return Double.parseDouble(rawNumber);
    }

    /**
     * Extracts tax amount from text like "Tax: $2.40".
     */
    public double getTaxAmount() {
        String text = getText(taxLabel);
        String rawNumber = text.replaceAll("[^0-9.]", "").trim();
        return Double.parseDouble(rawNumber);
    }

    /**
     * Extracts total amount from text like "Total: $32.39".
     */
    public double getTotalAmount() {
        String text = getText(totalLabel);
        String rawNumber = text.replaceAll("[^0-9.]", "").trim();
        return Double.parseDouble(rawNumber);
    }

    /**
     * Computes sum of all individual item prices in the overview.
     */
    public double calculateSumOfItemPrices() {
        List<Double> prices = getOverviewItemPrices();
        double sum = 0.0;
        for (Double price : prices) {
            sum += price;
        }
        return Math.round(sum * 100.0) / 100.0;
    }

    public CheckoutCompletePage clickFinish() {
        logger.info("Finishing checkout and placing order");
        scrollToElement(finishButton);
        clickUsingJS(finishButton);
        return new CheckoutCompletePage(driver);
    }

    public ProductsPage clickCancel() {
        logger.info("Canceling overview and returning to products");
        click(cancelButton);
        return new ProductsPage(driver);
    }
}
