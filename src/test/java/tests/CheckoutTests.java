package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pages.*;
import utilities.TestDataReader;

import java.util.List;

/**
 * Module 4: Checkout Testing
 * Covers TC20 to TC29: Checkout navigation, form validations, price/tax calculations, order completion, and confirmation.
 */
public class CheckoutTests extends BaseTest {

    private ProductsPage productsPage;

    @BeforeMethod(alwaysRun = true)
    public void setupCheckout() {
        productsPage = loginAsStandardUser();
        Assert.assertTrue(productsPage.isProductsPageLoaded(), "Precondition failed: Products page not loaded.");
    }

    @Test(priority = 1, groups = {"Smoke", "Regression"},
          description = "TC20: Proceed to checkout")
    public void testProceedToCheckout() {
        productsPage.addProductToCart(TestDataReader.BACKPACK);
        CartPage cartPage = productsPage.openCart();

        CheckoutPage checkoutPage = cartPage.clickCheckout();
        Assert.assertTrue(checkoutPage.isCheckoutPageLoaded(), "Checkout step one page should load.");
    }

    @Test(priority = 2, groups = {"Regression"},
          description = "TC21: Verify checkout information form")
    public void testVerifyCheckoutInformationFormElements() {
        productsPage.addProductToCart(TestDataReader.BACKPACK);
        CartPage cartPage = productsPage.openCart();
        CheckoutPage checkoutPage = cartPage.clickCheckout();

        Assert.assertTrue(checkoutPage.isCheckoutPageLoaded(), "Checkout step one should be loaded.");
        checkoutPage.enterFirstName("Test");
        checkoutPage.enterLastName("User");
        checkoutPage.enterPostalCode("12345");
        // Clear fields to ensure form allows editing
        checkoutPage.clearForm();
    }

    @Test(priority = 3, groups = {"Smoke", "Regression"},
          description = "TC22: Submit checkout with valid customer details")
    public void testSubmitCheckoutWithValidDetails() {
        productsPage.addProductToCart(TestDataReader.BACKPACK);
        CartPage cartPage = productsPage.openCart();
        CheckoutPage checkoutPage = cartPage.clickCheckout();

        TestDataReader.CustomerData customer = TestDataReader.getValidCustomerData();
        checkoutPage.fillCustomerInformation(customer.getFirstName(), customer.getLastName(), customer.getPostalCode());

        OverviewPage overviewPage = checkoutPage.clickContinue();
        Assert.assertTrue(overviewPage.isOverviewPageLoaded(), "Overview page (Step 2) should be displayed upon valid input.");
    }

    @Test(priority = 4, groups = {"Regression"},
          description = "TC23: Verify validation for empty first name")
    public void testEmptyFirstNameValidation() {
        productsPage.addProductToCart(TestDataReader.BACKPACK);
        CartPage cartPage = productsPage.openCart();
        CheckoutPage checkoutPage = cartPage.clickCheckout();

        checkoutPage.fillCustomerInformation("", "Doe", "12345");
        checkoutPage.clickContinueExpectingFailure();

        Assert.assertTrue(checkoutPage.isErrorMessageDisplayed(), "Error message should be displayed for missing first name.");
        Assert.assertEquals(checkoutPage.getErrorMessage(), TestDataReader.ERROR_FIRST_NAME_REQUIRED,
                "Error message should state First Name is required.");
    }

    @Test(priority = 5, groups = {"Regression"},
          description = "TC24: Verify validation for empty last name")
    public void testEmptyLastNameValidation() {
        productsPage.addProductToCart(TestDataReader.BACKPACK);
        CartPage cartPage = productsPage.openCart();
        CheckoutPage checkoutPage = cartPage.clickCheckout();

        checkoutPage.fillCustomerInformation("John", "", "12345");
        checkoutPage.clickContinueExpectingFailure();

        Assert.assertTrue(checkoutPage.isErrorMessageDisplayed(), "Error message should be displayed for missing last name.");
        Assert.assertEquals(checkoutPage.getErrorMessage(), TestDataReader.ERROR_LAST_NAME_REQUIRED,
                "Error message should state Last Name is required.");
    }

    @Test(priority = 6, groups = {"Regression"},
          description = "TC25: Verify validation for empty postal code")
    public void testEmptyPostalCodeValidation() {
        productsPage.addProductToCart(TestDataReader.BACKPACK);
        CartPage cartPage = productsPage.openCart();
        CheckoutPage checkoutPage = cartPage.clickCheckout();

        checkoutPage.fillCustomerInformation("John", "Doe", "");
        checkoutPage.clickContinueExpectingFailure();

        Assert.assertTrue(checkoutPage.isErrorMessageDisplayed(), "Error message should be displayed for missing postal code.");
        Assert.assertEquals(checkoutPage.getErrorMessage(), TestDataReader.ERROR_POSTAL_CODE_REQUIRED,
                "Error message should state Postal Code is required.");
    }

    @Test(priority = 7, groups = {"Regression"},
          description = "TC26: Verify order overview and item prices")
    public void testVerifyOrderOverviewAndItemPrices() {
        String item1 = TestDataReader.BACKPACK;
        String item2 = TestDataReader.BOLT_TSHIRT;

        productsPage.addProductToCart(item1)
                    .addProductToCart(item2);

        CartPage cartPage = productsPage.openCart();
        CheckoutPage checkoutPage = cartPage.clickCheckout();

        TestDataReader.CustomerData customer = TestDataReader.getValidCustomerData();
        checkoutPage.fillCustomerInformation(customer.getFirstName(), customer.getLastName(), customer.getPostalCode());
        OverviewPage overviewPage = checkoutPage.clickContinue();

        List<String> overviewItems = overviewPage.getOverviewItemNames();
        Assert.assertEquals(overviewItems.size(), 2, "Overview should list 2 items.");
        Assert.assertTrue(overviewItems.contains(item1), "Overview should contain " + item1);
        Assert.assertTrue(overviewItems.contains(item2), "Overview should contain " + item2);
    }

    @Test(priority = 8, groups = {"Regression"},
          description = "TC27: Verify item total, tax, and final amount")
    public void testVerifyItemTotalTaxAndFinalAmount() {
        productsPage.addProductToCart(TestDataReader.BACKPACK)     // $29.99
                    .addProductToCart(TestDataReader.BIKE_LIGHT);   // $9.99

        CartPage cartPage = productsPage.openCart();
        CheckoutPage checkoutPage = cartPage.clickCheckout();

        TestDataReader.CustomerData customer = TestDataReader.getValidCustomerData();
        checkoutPage.fillCustomerInformation(customer.getFirstName(), customer.getLastName(), customer.getPostalCode());
        OverviewPage overviewPage = checkoutPage.clickContinue();

        double expectedSubtotal = overviewPage.calculateSumOfItemPrices();
        double actualSubtotal = overviewPage.getItemSubtotal();
        Assert.assertEquals(actualSubtotal, expectedSubtotal, "Item subtotal should match the sum of individual item prices.");

        double tax = overviewPage.getTaxAmount();
        Assert.assertTrue(tax > 0, "Tax should be greater than zero.");

        double actualTotal = overviewPage.getTotalAmount();
        double expectedTotal = Math.round((expectedSubtotal + tax) * 100.0) / 100.0;
        Assert.assertEquals(actualTotal, expectedTotal, "Total amount should equal subtotal + tax.");
    }

    @Test(priority = 9, groups = {"Smoke", "Regression"},
          description = "TC28: Complete order")
    public void testCompleteOrder() {
        productsPage.addProductToCart(TestDataReader.BACKPACK);
        CartPage cartPage = productsPage.openCart();
        CheckoutPage checkoutPage = cartPage.clickCheckout();

        TestDataReader.CustomerData customer = TestDataReader.getValidCustomerData();
        checkoutPage.fillCustomerInformation(customer.getFirstName(), customer.getLastName(), customer.getPostalCode());
        OverviewPage overviewPage = checkoutPage.clickContinue();
        Assert.assertTrue(overviewPage.isOverviewPageLoaded(), "Overview page (Step 2) should be displayed before finishing order.");

        CheckoutCompletePage completePage = overviewPage.clickFinish();
        Assert.assertTrue(completePage.isOrderCompletePageLoaded(), "Order Complete page should be displayed after clicking Finish.");
    }

    @Test(priority = 10, groups = {"Smoke", "Regression"},
          description = "TC29: Verify order confirmation message")
    public void testVerifyOrderConfirmationMessage() {
        productsPage.addProductToCart(TestDataReader.ONESIE);
        CartPage cartPage = productsPage.openCart();
        CheckoutPage checkoutPage = cartPage.clickCheckout();

        TestDataReader.CustomerData customer = TestDataReader.getValidCustomerData();
        checkoutPage.fillCustomerInformation(customer.getFirstName(), customer.getLastName(), customer.getPostalCode());
        OverviewPage overviewPage = checkoutPage.clickContinue();
        Assert.assertTrue(overviewPage.isOverviewPageLoaded(), "Overview page (Step 2) should be displayed before finishing order.");

        CheckoutCompletePage completePage = overviewPage.clickFinish();
        Assert.assertEquals(completePage.getConfirmationHeader(), TestDataReader.ORDER_CONFIRMATION_HEADER,
                "Confirmation header should say 'Thank you for your order!'.");
        Assert.assertEquals(completePage.getConfirmationMessage(), TestDataReader.ORDER_CONFIRMATION_TEXT,
                "Confirmation message text should match expected dispatch message.");
        Assert.assertTrue(completePage.isPonyImageDisplayed(), "Pony Express confirmation graphic should be visible.");
    }
}
