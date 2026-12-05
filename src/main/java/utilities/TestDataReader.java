package utilities;

import java.util.HashMap;
import java.util.Map;

/**
 * Utility class providing structured test data for DataProviders and test methods.
 * Centralizes credentials, checkout information, expected messages, and product details.
 */
public class TestDataReader {

    // Login Data
    public static final String VALID_USERNAME = ConfigReader.getDefaultUsername();
    public static final String VALID_PASSWORD = ConfigReader.getDefaultPassword();
    public static final String LOCKED_OUT_USER = ConfigReader.getLockedUsername();
    public static final String PROBLEM_USER = ConfigReader.getProblemUsername();
    public static final String PERFORMANCE_GLITCH_USER = ConfigReader.getPerformanceUsername();

    // Standard Expected Error Messages
    public static final String ERROR_LOCKED_OUT = "Epic sadface: Sorry, this user has been locked out.";
    public static final String ERROR_INVALID_CREDENTIALS = "Epic sadface: Username and password do not match any user in this service";
    public static final String ERROR_USERNAME_REQUIRED = "Epic sadface: Username is required";
    public static final String ERROR_PASSWORD_REQUIRED = "Epic sadface: Password is required";

    // Checkout Error Messages
    public static final String ERROR_FIRST_NAME_REQUIRED = "Error: First Name is required";
    public static final String ERROR_LAST_NAME_REQUIRED = "Error: Last Name is required";
    public static final String ERROR_POSTAL_CODE_REQUIRED = "Error: Postal Code is required";

    // Expected Success Messages
    public static final String ORDER_CONFIRMATION_HEADER = "Thank you for your order!";
    public static final String ORDER_CONFIRMATION_TEXT = "Your order has been dispatched, and will arrive just as fast as the pony can get there!";

    // Sample Products on SauceDemo
    public static final String BACKPACK = "Sauce Labs Backpack";
    public static final String BIKE_LIGHT = "Sauce Labs Bike Light";
    public static final String BOLT_TSHIRT = "Sauce Labs Bolt T-Shirt";
    public static final String FLEECE_JACKET = "Sauce Labs Fleece Jacket";
    public static final String ONESIE = "Sauce Labs Onesie";
    public static final String RED_TSHIRT = "Test.allTheThings() T-Shirt (Red)";

    /**
     * Customer Checkout Information model
     */
    public static class CustomerData {
        private final String firstName;
        private final String lastName;
        private final String postalCode;

        public CustomerData(String firstName, String lastName, String postalCode) {
            this.firstName = firstName;
            this.lastName = lastName;
            this.postalCode = postalCode;
        }

        public String getFirstName() {
            return firstName;
        }

        public String getLastName() {
            return lastName;
        }

        public String getPostalCode() {
            return postalCode;
        }
    }

    public static CustomerData getValidCustomerData() {
        return new CustomerData("John", "Doe", "94043");
    }

    public static CustomerData getAlternativeCustomerData() {
        return new CustomerData("Alice", "Smith", "10001");
    }

    /**
     * Map of known product prices for inventory validation
     */
    public static Map<String, Double> getKnownProductPrices() {
        Map<String, Double> prices = new HashMap<>();
        prices.put(BACKPACK, 29.99);
        prices.put(BIKE_LIGHT, 9.99);
        prices.put(BOLT_TSHIRT, 15.99);
        prices.put(FLEECE_JACKET, 49.99);
        prices.put(ONESIE, 7.99);
        prices.put(RED_TSHIRT, 15.99);
        return prices;
    }
}
