package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pages.ProductDetailsPage;
import pages.ProductsPage;
import utilities.TestDataReader;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Module 2: Product Testing
 * Covers TC07 to TC13: Display, Content, Sorting, Details View, and Direct Add-to-Cart.
 */
public class ProductTests extends BaseTest {

    private ProductsPage productsPage;

    @BeforeMethod(alwaysRun = true)
    public void navigateToProducts() {
        productsPage = loginAsStandardUser();
        Assert.assertTrue(productsPage.isProductsPageLoaded(), "Precondition failed: Products page not loaded.");
    }

    @Test(priority = 1, groups = {"Smoke", "Regression"},
          description = "TC07: Verify all products are displayed")
    public void testAllProductsDisplayed() {
        int count = productsPage.getProductCount();
        Assert.assertEquals(count, 6, "Expected 6 products to be displayed on SauceDemo inventory page.");
    }

    @Test(priority = 2, groups = {"Regression"},
          description = "TC08: Verify product names and prices")
    public void testProductNamesAndPrices() {
        List<String> productNames = productsPage.getAllProductNames();
        List<Double> productPrices = productsPage.getAllProductPrices();
        Map<String, Double> expectedPrices = TestDataReader.getKnownProductPrices();

        Assert.assertFalse(productNames.isEmpty(), "Product names list should not be empty.");
        Assert.assertEquals(productNames.size(), productPrices.size(), "Product names and prices count should match.");

        for (int i = 0; i < productNames.size(); i++) {
            String name = productNames.get(i);
            Double price = productPrices.get(i);
            Assert.assertTrue(expectedPrices.containsKey(name), "Unexpected product name found: " + name);
            Assert.assertEquals(price, expectedPrices.get(name), "Price mismatch for product: " + name);
        }
    }

    @Test(priority = 3, groups = {"Regression"},
          description = "TC09: Verify product sorting by price low to high")
    public void testSortByPriceLowToHigh() {
        productsPage.selectSortOption("lohi");
        List<Double> actualPrices = productsPage.getAllProductPrices();

        List<Double> sortedPrices = new ArrayList<>(actualPrices);
        Collections.sort(sortedPrices);

        Assert.assertEquals(actualPrices, sortedPrices, "Products are not sorted by price in ascending order (low to high).");
    }

    @Test(priority = 4, groups = {"Regression"},
          description = "TC10: Verify product sorting by price high to low")
    public void testSortByPriceHighToLow() {
        productsPage.selectSortOption("hilo");
        List<Double> actualPrices = productsPage.getAllProductPrices();

        List<Double> sortedPrices = new ArrayList<>(actualPrices);
        sortedPrices.sort(Collections.reverseOrder());

        Assert.assertEquals(actualPrices, sortedPrices, "Products are not sorted by price in descending order (high to low).");
    }

    @Test(priority = 5, groups = {"Regression"},
          description = "TC11: Verify product sorting alphabetically")
    public void testSortAlphabetically() {
        // Sort Z to A
        productsPage.selectSortOption("za");
        List<String> actualNamesZA = productsPage.getAllProductNames();
        List<String> sortedNamesZA = new ArrayList<>(actualNamesZA);
        sortedNamesZA.sort(Collections.reverseOrder(String.CASE_INSENSITIVE_ORDER));
        Assert.assertEquals(actualNamesZA, sortedNamesZA, "Products are not sorted from Z to A.");

        // Sort A to Z
        productsPage.selectSortOption("az");
        List<String> actualNamesAZ = productsPage.getAllProductNames();
        List<String> sortedNamesAZ = new ArrayList<>(actualNamesAZ);
        sortedNamesAZ.sort(String.CASE_INSENSITIVE_ORDER);
        Assert.assertEquals(actualNamesAZ, sortedNamesAZ, "Products are not sorted from A to Z.");
    }

    @Test(priority = 6, groups = {"Regression"},
          description = "TC12: Open product details and verify information")
    public void testOpenProductDetailsAndVerify() {
        String targetProduct = TestDataReader.BACKPACK;
        ProductDetailsPage detailsPage = productsPage.openProductDetails(targetProduct);

        Assert.assertTrue(detailsPage.isProductDetailsPageLoaded(), "Product details page should be loaded.");
        Assert.assertEquals(detailsPage.getProductName(), targetProduct, "Product name on details page should match.");
        Assert.assertEquals(detailsPage.getProductPriceAsDouble(), 29.99, "Product price on details page should match $29.99.");
        Assert.assertFalse(detailsPage.getProductDescription().isEmpty(), "Product description should not be empty.");

        ProductsPage returnedPage = detailsPage.clickBackToProducts();
        Assert.assertTrue(returnedPage.isProductsPageLoaded(), "Should return back to Products page after clicking back.");
    }

    @Test(priority = 7, groups = {"Smoke", "Regression"},
          description = "TC13: Add a product to cart from the products page")
    public void testAddProductToCartFromProductsPage() {
        String targetProduct = TestDataReader.BACKPACK;
        productsPage.addProductToCart(targetProduct);

        Assert.assertEquals(productsPage.getCartBadgeCount(), 1, "Cart badge should show 1 after adding one product.");
        Assert.assertTrue(productsPage.isRemoveButtonDisplayed(targetProduct),
                "Add to Cart button should toggle to 'Remove' after product is added.");
    }
}
