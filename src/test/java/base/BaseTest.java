package base;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.testng.annotations.*;
import pages.CartPage;
import pages.LoginPage;
import pages.ProductsPage;
import reports.ExtentManager;
import utilities.ConfigReader;
import listeners.TestListener;

import java.time.Duration;

/**
 * BaseTest serves as the parent class for all TestNG test classes.
 * Manages thread-safe WebDriver lifecycles, configuration loading, suite setup, and teardown.
 */
@Listeners(TestListener.class)
public abstract class BaseTest {

    protected static final Logger logger = LogManager.getLogger(BaseTest.class);
    private static final ThreadLocal<WebDriver> driverThreadLocal = new ThreadLocal<>();

    @BeforeSuite(alwaysRun = true)
    public void setupSuite() {
        logger.info("Initializing Test Automation Suite...");
        ExtentManager.getInstance();
    }

    @BeforeMethod(alwaysRun = true)
    @Parameters({"browser"})
    public void setupMethod(@Optional String browserOverride) {
        String browser = (browserOverride != null && !browserOverride.isEmpty())
                ? browserOverride
                : ConfigReader.getBrowser();

        boolean headless = ConfigReader.isHeadless();
        logger.info("Starting browser session - Browser: {}, Headless: {}", browser, headless);

        WebDriver driver = initializeDriver(browser, headless);
        driverThreadLocal.set(driver);

        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(ConfigReader.getImplicitWait()));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(ConfigReader.getPageLoadTimeout()));
        driver.manage().window().maximize();

        String url = ConfigReader.getUrl();
        logger.info("Navigating to application URL: {}", url);
        driver.get(url);
    }

    @AfterMethod(alwaysRun = true)
    public void teardownMethod() {
        WebDriver driver = driverThreadLocal.get();
        if (driver != null) {
            try {
                logger.info("Quitting WebDriver session.");
                driver.quit();
            } catch (Exception e) {
                logger.error("Error quitting driver: {}", e.getMessage());
            } finally {
                driverThreadLocal.remove();
            }
        }
    }

    @AfterSuite(alwaysRun = true)
    public void teardownSuite() {
        logger.info("Flushing ExtentReports upon suite completion.");
        ExtentManager.flush();
    }

    /**
     * Initializes the appropriate WebDriver instance based on browser configuration.
     */
    private WebDriver initializeDriver(String browser, boolean headless) {
        switch (browser.toLowerCase()) {
            case "firefox":
                WebDriverManager.firefoxdriver().setup();
                FirefoxOptions firefoxOptions = new FirefoxOptions();
                if (headless) {
                    firefoxOptions.addArguments("-headless");
                }
                return new FirefoxDriver(firefoxOptions);

            case "edge":
                WebDriverManager.edgedriver().setup();
                EdgeOptions edgeOptions = new EdgeOptions();
                if (headless) {
                    edgeOptions.addArguments("--headless=new");
                }
                return new EdgeDriver(edgeOptions);

            case "chrome":
            default:
                try {
                    WebDriverManager.chromedriver().setup();
                } catch (Exception e) {
                    logger.warn("WebDriverManager setup encountered an issue: {}. Falling back to Selenium Manager.", e.getMessage());
                }
                ChromeOptions chromeOptions = new ChromeOptions();
                if (headless) {
                    chromeOptions.addArguments("--headless=new");
                }
                chromeOptions.addArguments("--window-size=1920,1080");
                chromeOptions.addArguments("--no-sandbox");
                chromeOptions.addArguments("--disable-dev-shm-usage");
                chromeOptions.addArguments("--disable-notifications");
                chromeOptions.addArguments("--remote-allow-origins=*");
                return new ChromeDriver(chromeOptions);
        }
    }

    /**
     * Returns the thread-safe WebDriver instance for the current test thread.
     */
    public static WebDriver getDriver() {
        return driverThreadLocal.get();
    }

    /**
     * Convenience method to login directly with standard credentials and return ProductsPage.
     * Ensures cart state is reset so tests start with a pristine session.
     */
    protected ProductsPage loginAsStandardUser() {
        LoginPage loginPage = new LoginPage(getDriver());
        ProductsPage productsPage = loginPage.login(ConfigReader.getDefaultUsername(), ConfigReader.getDefaultPassword());
        try {
            if (productsPage.getCartBadgeCount() > 0) {
                CartPage cartPage = productsPage.openCart();
                cartPage.removeAllProducts();
                cartPage.clickContinueShopping();
            }
        } catch (Exception e) {
            logger.debug("Cart reset check completed: {}", e.getMessage());
        }
        return productsPage;
    }
}
