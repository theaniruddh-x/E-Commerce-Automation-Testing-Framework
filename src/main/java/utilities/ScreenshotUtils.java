package utilities;

import org.apache.commons.io.FileUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Utility class to capture screenshots upon test failure or verification checkpoints.
 * Supports file-based storage and Base64 format for ExtentReports embedding.
 */
public class ScreenshotUtils {

    private static final Logger logger = LogManager.getLogger(ScreenshotUtils.class);

    /**
     * Captures screenshot and saves it to the configured screenshot directory.
     *
     * @param driver   WebDriver instance
     * @param testName Name of the test case
     * @return Absolute file path of the saved screenshot, or empty string on failure
     */
    public static String captureScreenshot(WebDriver driver, String testName) {
        if (driver == null) {
            logger.warn("WebDriver instance is null; cannot capture screenshot for: {}", testName);
            return "";
        }

        try {
            TakesScreenshot takesScreenshot = (TakesScreenshot) driver;
            File sourceFile = takesScreenshot.getScreenshotAs(OutputType.FILE);

            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss_SSS").format(new Date());
            String sanitizedTestName = testName.replaceAll("[^a-zA-Z0-9_-]", "_");
            String screenshotDir = ConfigReader.getScreenshotDir();

            File directory = new File(screenshotDir);
            if (!directory.exists()) {
                boolean created = directory.mkdirs();
                if (created) {
                    logger.debug("Created screenshot directory at: {}", directory.getAbsolutePath());
                }
            }

            String destinationPath = screenshotDir + sanitizedTestName + "_" + timestamp + ".png";
            File destinationFile = new File(destinationPath);

            FileUtils.copyFile(sourceFile, destinationFile);
            logger.info("Screenshot successfully captured: {}", destinationFile.getAbsolutePath());
            return destinationFile.getAbsolutePath();
        } catch (IOException e) {
            logger.error("IOException while saving screenshot for test '{}': {}", testName, e.getMessage(), e);
            return "";
        } catch (Exception e) {
            logger.error("Failed to capture screenshot for test '{}': {}", testName, e.getMessage(), e);
            return "";
        }
    }

    /**
     * Captures screenshot in Base64 string format.
     * Ideal for embedding directly into Extent HTML reports without relying on relative file paths.
     *
     * @param driver WebDriver instance
     * @return Base64 encoded screenshot string, or empty string on failure
     */
    public static String captureBase64(WebDriver driver) {
        if (driver == null) {
            logger.warn("WebDriver instance is null; cannot capture Base64 screenshot.");
            return "";
        }

        try {
            TakesScreenshot takesScreenshot = (TakesScreenshot) driver;
            return takesScreenshot.getScreenshotAs(OutputType.BASE64);
        } catch (Exception e) {
            logger.error("Failed to capture Base64 screenshot: {}", e.getMessage(), e);
            return "";
        }
    }
}
