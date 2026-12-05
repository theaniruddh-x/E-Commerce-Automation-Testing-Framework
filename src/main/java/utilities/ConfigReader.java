package utilities;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Utility class to read application configuration properties from config.properties.
 * Supports classpath loading, external file loading, and system property overrides.
 */
public class ConfigReader {

    private static final Logger logger = LogManager.getLogger(ConfigReader.class);
    private static Properties properties;
    private static final String DEFAULT_CONFIG_FILE = "config.properties";

    static {
        loadProperties();
    }

    private static synchronized void loadProperties() {
        if (properties == null) {
            properties = new Properties();
            InputStream inputStream = null;
            try {
                // First attempt: Load from classpath
                inputStream = ConfigReader.class.getClassLoader().getResourceAsStream(DEFAULT_CONFIG_FILE);

                // Second attempt: Load from file system directly
                if (inputStream == null) {
                    File file = new File(DEFAULT_CONFIG_FILE);
                    if (file.exists()) {
                        inputStream = new FileInputStream(file);
                    } else {
                        File testResourceFile = new File("src/test/resources/" + DEFAULT_CONFIG_FILE);
                        if (testResourceFile.exists()) {
                            inputStream = new FileInputStream(testResourceFile);
                        }
                    }
                }

                if (inputStream != null) {
                    properties.load(inputStream);
                    logger.info("Configuration properties loaded successfully.");
                } else {
                    logger.warn("config.properties not found in classpath or local directory. Using system defaults.");
                }
            } catch (IOException e) {
                logger.error("Failed to load configuration properties: {}", e.getMessage(), e);
            } finally {
                if (inputStream != null) {
                    try {
                        inputStream.close();
                    } catch (IOException e) {
                        logger.error("Error closing config input stream: {}", e.getMessage());
                    }
                }
            }
        }
    }

    public static String getProperty(String key) {
        // Allow command line override via -Dkey=value
        String systemProp = System.getProperty(key);
        if (systemProp != null && !systemProp.trim().isEmpty()) {
            return systemProp.trim();
        }
        if (properties != null && properties.containsKey(key)) {
            return properties.getProperty(key).trim();
        }
        return null;
    }

    public static String getProperty(String key, String defaultValue) {
        String value = getProperty(key);
        return (value != null && !value.isEmpty()) ? value : defaultValue;
    }

    public static String getUrl() {
        return getProperty("url", "https://www.saucedemo.com/");
    }

    public static String getBrowser() {
        return getProperty("browser", "chrome");
    }

    public static boolean isHeadless() {
        String headless = getProperty("headless", "true");
        return Boolean.parseBoolean(headless);
    }

    public static int getImplicitWait() {
        return Integer.parseInt(getProperty("implicit.wait", "5"));
    }

    public static int getExplicitWait() {
        return Integer.parseInt(getProperty("explicit.wait", "10"));
    }

    public static int getPageLoadTimeout() {
        return Integer.parseInt(getProperty("page.load.timeout", "30"));
    }

    public static String getScreenshotDir() {
        return getProperty("screenshot.dir", "screenshots/");
    }

    public static String getReportDir() {
        return getProperty("report.dir", "reports/");
    }

    public static String getReportName() {
        return getProperty("report.name", "ExtentReport.html");
    }

    public static String getDefaultUsername() {
        return getProperty("default.username", "standard_user");
    }

    public static String getDefaultPassword() {
        return getProperty("default.password", "secret_sauce");
    }

    public static String getLockedUsername() {
        return getProperty("locked.username", "locked_out_user");
    }

    public static String getProblemUsername() {
        return getProperty("problem.username", "problem_user");
    }

    public static String getPerformanceUsername() {
        return getProperty("performance.username", "performance_glitch_user");
    }
}
