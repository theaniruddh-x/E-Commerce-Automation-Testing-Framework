package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pages.LoginPage;
import pages.ProductsPage;
import utilities.TestDataReader;

/**
 * Module 1: Login Testing
 * Covers TC01 to TC06: Positive, Negative, Locked User, Data-Driven, and Logout scenarios.
 */
public class LoginTests extends BaseTest {

    @Test(priority = 1, groups = {"Smoke", "Regression", "Sanity"},
          description = "TC01: Verify login using valid credentials")
    public void testValidLogin() {
        LoginPage loginPage = new LoginPage(getDriver());
        ProductsPage productsPage = loginPage.login(TestDataReader.VALID_USERNAME, TestDataReader.VALID_PASSWORD);

        Assert.assertTrue(productsPage.isProductsPageLoaded(), "Products page should be displayed upon valid login.");
        Assert.assertEquals(productsPage.getPageTitleText(), "Products", "Page header title should match 'Products'.");
    }

    @Test(priority = 2, groups = {"Regression"},
          description = "TC02: Verify login using invalid username")
    public void testInvalidUsernameLogin() {
        LoginPage loginPage = new LoginPage(getDriver());
        loginPage.loginExpectingFailure("invalid_user_123", TestDataReader.VALID_PASSWORD);

        Assert.assertTrue(loginPage.isErrorMessageDisplayed(), "Error message should be displayed for invalid username.");
        Assert.assertTrue(loginPage.getErrorMessage().contains(TestDataReader.ERROR_INVALID_CREDENTIALS),
                "Error message should indicate invalid credentials.");
    }

    @Test(priority = 3, groups = {"Regression"},
          description = "TC03: Verify login using invalid password")
    public void testInvalidPasswordLogin() {
        LoginPage loginPage = new LoginPage(getDriver());
        loginPage.loginExpectingFailure(TestDataReader.VALID_USERNAME, "invalid_password_xyz");

        Assert.assertTrue(loginPage.isErrorMessageDisplayed(), "Error message should be displayed for invalid password.");
        Assert.assertTrue(loginPage.getErrorMessage().contains(TestDataReader.ERROR_INVALID_CREDENTIALS),
                "Error message should indicate invalid credentials.");
    }

    @Test(priority = 4, groups = {"Regression"},
          description = "TC04: Verify login with empty username and password")
    public void testEmptyCredentialsLogin() {
        LoginPage loginPage = new LoginPage(getDriver());
        loginPage.loginExpectingFailure("", "");

        Assert.assertTrue(loginPage.isErrorMessageDisplayed(), "Error message should be displayed for empty credentials.");
        Assert.assertEquals(loginPage.getErrorMessage(), TestDataReader.ERROR_USERNAME_REQUIRED,
                "Error message should state username is required.");
    }

    @Test(priority = 5, groups = {"Regression"},
          description = "TC04b: Verify login with empty password")
    public void testEmptyPasswordLogin() {
        LoginPage loginPage = new LoginPage(getDriver());
        loginPage.loginExpectingFailure(TestDataReader.VALID_USERNAME, "");

        Assert.assertTrue(loginPage.isErrorMessageDisplayed(), "Error message should be displayed for empty password.");
        Assert.assertEquals(loginPage.getErrorMessage(), TestDataReader.ERROR_PASSWORD_REQUIRED,
                "Error message should state password is required.");
    }

    @Test(priority = 6, groups = {"Regression"},
          description = "TC05: Verify error message for locked_out_user")
    public void testLockedOutUserLogin() {
        LoginPage loginPage = new LoginPage(getDriver());
        loginPage.loginExpectingFailure(TestDataReader.LOCKED_OUT_USER, TestDataReader.VALID_PASSWORD);

        Assert.assertTrue(loginPage.isErrorMessageDisplayed(), "Error message should be displayed for locked user.");
        Assert.assertEquals(loginPage.getErrorMessage(), TestDataReader.ERROR_LOCKED_OUT,
                "Error message should indicate user is locked out.");
    }

    @Test(priority = 7, groups = {"Smoke", "Regression"},
          description = "TC06: Verify logout functionality")
    public void testLogoutFunctionality() {
        LoginPage loginPage = new LoginPage(getDriver());
        ProductsPage productsPage = loginPage.login(TestDataReader.VALID_USERNAME, TestDataReader.VALID_PASSWORD);

        Assert.assertTrue(productsPage.isProductsPageLoaded(), "Products page should load before logout.");
        LoginPage loggedOutPage = productsPage.logout();

        Assert.assertTrue(loggedOutPage.isLoginPageLoaded(), "User should be redirected to Login page after logout.");
    }

    @DataProvider(name = "demoAccountsProvider")
    public Object[][] getDemoAccounts() {
        return new Object[][]{
                {TestDataReader.VALID_USERNAME, TestDataReader.VALID_PASSWORD, true},
                {TestDataReader.PERFORMANCE_GLITCH_USER, TestDataReader.VALID_PASSWORD, true},
                {TestDataReader.PROBLEM_USER, TestDataReader.VALID_PASSWORD, true},
                {TestDataReader.LOCKED_OUT_USER, TestDataReader.VALID_PASSWORD, false}
        };
    }

    @Test(priority = 8, groups = {"Regression"}, dataProvider = "demoAccountsProvider",
          description = "Data-Driven: Verify authentication across all demo accounts")
    public void testDataDrivenDemoAccounts(String username, String password, boolean expectedSuccess) {
        LoginPage loginPage = new LoginPage(getDriver());
        if (expectedSuccess) {
            ProductsPage productsPage = loginPage.login(username, password);
            Assert.assertTrue(productsPage.isProductsPageLoaded(),
                    "Account '" + username + "' was expected to login successfully.");
        } else {
            loginPage.loginExpectingFailure(username, password);
            Assert.assertTrue(loginPage.isErrorMessageDisplayed(),
                    "Account '" + username + "' was expected to produce an error.");
        }
    }
}
