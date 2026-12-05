package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pages.CartPage;
import pages.ProductsPage;
import utilities.TestDataReader;

import java.util.List;

/**
 * Module 3: Shopping Cart Testing
 * Covers TC14 to TC19: Cart item presence, quantity, removal, multiple items, badge count, and empty state.
 */
public class CartTests extends BaseTest {

    private ProductsPage productsPage;

    @BeforeMethod(alwaysRun = true)
    public void setupCartTests() {
        productsPage = loginAsStandardUser();
        Assert.assertTrue(productsPage.isProductsPageLoaded(), "Products page must be loaded before running cart tests.");
    }

    @Test(priority = 1, groups = {"Smoke", "Regression"},
          description = "TC14: Verify added product appears in cart")
    public void testAddedProductAppearsInCart() {
        String product = TestDataReader.BACKPACK;
        productsPage.addProductToCart(product);

        CartPage cartPage = productsPage.openCart();
        Assert.assertTrue(cartPage.isCartPageLoaded(), "Cart page should be loaded.");
        Assert.assertTrue(cartPage.isProductInCart(product), "Added product '" + product + "' should appear in cart.");
    }

    @Test(priority = 2, groups = {"Regression"},
          description = "TC15: Verify product quantity")
    public void testProductQuantity() {
        String product = TestDataReader.BOLT_TSHIRT;
        productsPage.addProductToCart(product);

        CartPage cartPage = productsPage.openCart();
        Assert.assertTrue(cartPage.isProductInCart(product), "Product should be present in cart.");
        int quantity = cartPage.getItemQuantity(product);
        Assert.assertEquals(quantity, 1, "Default quantity for newly added product should be 1.");
    }

    @Test(priority = 3, groups = {"Regression"},
          description = "TC16: Remove a product from cart")
    public void testRemoveProductFromCart() {
        String product = TestDataReader.BIKE_LIGHT;
        productsPage.addProductToCart(product);

        CartPage cartPage = productsPage.openCart();
        Assert.assertTrue(cartPage.isProductInCart(product), "Product should be in cart before removal.");

        cartPage.removeProductFromCart(product);
        Assert.assertFalse(cartPage.isProductInCart(product), "Product should be removed from cart.");
        Assert.assertEquals(cartPage.getCartItemCount(), 0, "Cart item count should be 0 after removal.");
    }

    @Test(priority = 4, groups = {"Regression"},
          description = "TC17: Add multiple products to cart")
    public void testAddMultipleProductsToCart() {
        String product1 = TestDataReader.BACKPACK;
        String product2 = TestDataReader.BIKE_LIGHT;
        String product3 = TestDataReader.ONESIE;

        productsPage.addProductToCart(product1)
                    .addProductToCart(product2)
                    .addProductToCart(product3);

        CartPage cartPage = productsPage.openCart();
        List<String> items = cartPage.getCartItemNames();

        Assert.assertEquals(items.size(), 3, "Cart should contain exactly 3 items.");
        Assert.assertTrue(items.contains(product1), "Cart should contain " + product1);
        Assert.assertTrue(items.contains(product2), "Cart should contain " + product2);
        Assert.assertTrue(items.contains(product3), "Cart should contain " + product3);
    }

    @Test(priority = 5, groups = {"Regression", "Smoke"},
          description = "TC18: Verify cart badge count")
    public void testCartBadgeCount() {
        Assert.assertEquals(productsPage.getCartBadgeCount(), 0, "Initial cart badge should be 0 or not displayed.");

        productsPage.addProductToCart(TestDataReader.BACKPACK);
        Assert.assertEquals(productsPage.getCartBadgeCount(), 1, "Cart badge count should be 1 after adding 1 item.");

        productsPage.addProductToCart(TestDataReader.FLEECE_JACKET);
        Assert.assertEquals(productsPage.getCartBadgeCount(), 2, "Cart badge count should be 2 after adding 2 items.");

        productsPage.removeProductFromCart(TestDataReader.BACKPACK);
        Assert.assertEquals(productsPage.getCartBadgeCount(), 1, "Cart badge count should decrease to 1 after removing an item.");
    }

    @Test(priority = 6, groups = {"Regression"},
          description = "TC19: Verify cart is empty after removing all products")
    public void testEmptyCartAfterRemovingAllProducts() {
        productsPage.addProductToCart(TestDataReader.BACKPACK)
                    .addProductToCart(TestDataReader.BIKE_LIGHT);

        CartPage cartPage = productsPage.openCart();
        Assert.assertEquals(cartPage.getCartItemCount(), 2, "Should have 2 items before removing.");

        cartPage.removeAllProducts();
        Assert.assertTrue(cartPage.isCartEmpty(), "Cart should be completely empty after removing all items.");
    }
}
