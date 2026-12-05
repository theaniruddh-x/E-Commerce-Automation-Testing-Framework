package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.*;
import utilities.TestDataReader;

/**
 * Module 5: End-to-End Testing
 * TC30: Complete E-Commerce User Journey:
 * Login -> Select Product -> Add to Cart -> Checkout -> Enter Details -> Verify Overview -> Complete Purchase -> Logout.
 */
public class EndToEndTests extends BaseTest {

    @Test(priority = 1, groups = {"Smoke", "Regression", "E2E"},
          description = "TC30: Complete E2E purchase flow from login to order confirmation and logout")
    public void testCompleteE2EPurchaseFlow() {
        logger.info("Starting End-to-End Test (TC30)...");

        // 1. Login
        LoginPage loginPage = new LoginPage(getDriver());
        Assert.assertTrue(loginPage.isLoginPageLoaded(), "Login page should be visible initially.");

        ProductsPage productsPage = loginPage.login(TestDataReader.VALID_USERNAME, TestDataReader.VALID_PASSWORD);
        Assert.assertTrue(productsPage.isProductsPageLoaded(), "User should be logged in and on Products page.");

        // 2. Select product & Add to cart
        String selectedProduct1 = TestDataReader.BACKPACK;
        String selectedProduct2 = TestDataReader.BIKE_LIGHT;

        productsPage.addProductToCart(selectedProduct1)
                    .addProductToCart(selectedProduct2);
        Assert.assertEquals(productsPage.getCartBadgeCount(), 2, "Cart badge should display 2.");

        // 3. Open Cart & Verify items
        CartPage cartPage = productsPage.openCart();
        Assert.assertTrue(cartPage.isCartPageLoaded(), "Cart page should be loaded.");
        Assert.assertTrue(cartPage.isProductInCart(selectedProduct1), "Backpack must be present in cart.");
        Assert.assertTrue(cartPage.isProductInCart(selectedProduct2), "Bike Light must be present in cart.");

        // 4. Checkout: Step 1 Information
        CheckoutPage checkoutPage = cartPage.clickCheckout();
        Assert.assertTrue(checkoutPage.isCheckoutPageLoaded(), "Checkout: Your Information page should be loaded.");

        TestDataReader.CustomerData customer = TestDataReader.getValidCustomerData();
        checkoutPage.fillCustomerInformation(customer.getFirstName(), customer.getLastName(), customer.getPostalCode());

        // 5. Checkout: Step 2 Overview
        OverviewPage overviewPage = checkoutPage.clickContinue();
        Assert.assertTrue(overviewPage.isOverviewPageLoaded(), "Checkout: Overview page should be loaded.");
        Assert.assertEquals(overviewPage.getOverviewItemCount(), 2, "Overview should list both items.");

        double expectedSubtotal = overviewPage.calculateSumOfItemPrices();
        double actualSubtotal = overviewPage.getItemSubtotal();
        Assert.assertEquals(actualSubtotal, expectedSubtotal, "Subtotal must equal sum of items.");

        double tax = overviewPage.getTaxAmount();
        double total = overviewPage.getTotalAmount();
        double expectedTotal = Math.round((expectedSubtotal + tax) * 100.0) / 100.0;
        Assert.assertEquals(total, expectedTotal, "Total must equal subtotal plus tax.");

        // 6. Complete Order
        CheckoutCompletePage completePage = overviewPage.clickFinish();
        Assert.assertTrue(completePage.isOrderCompletePageLoaded(), "Order Complete page should be loaded.");
        Assert.assertEquals(completePage.getConfirmationHeader(), TestDataReader.ORDER_CONFIRMATION_HEADER,
                "Confirmation header should thank user for order.");
        Assert.assertEquals(completePage.getConfirmationMessage(), TestDataReader.ORDER_CONFIRMATION_TEXT,
                "Confirmation message should display delivery details.");

        // 7. Back Home & Logout
        ProductsPage returnedProductsPage = completePage.clickBackHome();
        Assert.assertTrue(returnedProductsPage.isProductsPageLoaded(), "Should return to Products page after order completion.");

        LoginPage loggedOutPage = returnedProductsPage.logout();
        Assert.assertTrue(loggedOutPage.isLoginPageLoaded(), "User should be redirected to Login page after logout.");
        logger.info("End-to-End Test (TC30) completed successfully.");
    }
}
