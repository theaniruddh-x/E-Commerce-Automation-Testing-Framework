package listeners;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;
import base.BaseTest;
import reports.ExtentManager;
import utilities.ScreenshotUtils;

import java.util.Arrays;

/**
 * TestNG Listener integrating TestNG lifecycle events with ExtentReports, Log4j2, and Screenshot capture.
 */
public class TestListener implements ITestListener {

    private static final Logger logger = LogManager.getLogger(TestListener.class);

    @Override
    public void onStart(ITestContext context) {
        logger.info("================================================================================");
        logger.info("TEST SUITE STARTED: {}", context.getName());
        logger.info("================================================================================");
    }

    @Override
    public void onFinish(ITestContext context) {
        logger.info("================================================================================");
        logger.info("TEST SUITE FINISHED: {}", context.getName());
        logger.info("Passed: {}, Failed: {}, Skipped: {}",
                context.getPassedTests().size(),
                context.getFailedTests().size(),
                context.getSkippedTests().size());
        logger.info("================================================================================");
        ExtentManager.flush();
    }

    @Override
    public void onTestStart(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        String description = result.getMethod().getDescription();
        Object[] parameters = result.getParameters();

        String displayName = testName;
        if (parameters != null && parameters.length > 0) {
            displayName += " " + Arrays.toString(parameters);
        }

        logger.info("--> STARTING TEST: {}", displayName);

        ExtentTest test = ExtentManager.createTest(displayName, description != null ? description : testName);
        for (String group : result.getMethod().getGroups()) {
            test.assignCategory(group);
        }
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        long duration = result.getEndMillis() - result.getStartMillis();
        logger.info("--> TEST PASSED: {} (Duration: {} ms)", testName, duration);

        ExtentTest test = ExtentManager.getTest();
        if (test != null) {
            test.log(Status.PASS, "Test passed successfully in " + duration + " ms");
        }
        ExtentManager.removeTest();
    }

    @Override
    public void onTestFailure(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        long duration = result.getEndMillis() - result.getStartMillis();
        Throwable throwable = result.getThrowable();

        logger.error("--> TEST FAILED: {} (Duration: {} ms). Reason: {}",
                testName, duration, throwable != null ? throwable.getMessage() : "Unknown");

        ExtentTest test = ExtentManager.getTest();
        if (test != null) {
            test.log(Status.FAIL, "Test failed: " + (throwable != null ? throwable.getMessage() : ""));
            if (throwable != null) {
                test.fail(throwable);
            }

            WebDriver driver = BaseTest.getDriver();
            if (driver != null) {
                try {
                    String base64Screenshot = ScreenshotUtils.captureBase64(driver);
                    String screenshotPath = ScreenshotUtils.captureScreenshot(driver, testName);

                    if (base64Screenshot != null && !base64Screenshot.isEmpty()) {
                        test.fail("Failure Screenshot (Embedded)",
                                MediaEntityBuilder.createScreenCaptureFromBase64String(base64Screenshot).build());
                    } else if (screenshotPath != null && !screenshotPath.isEmpty()) {
                        test.fail("Failure Screenshot",
                                MediaEntityBuilder.createScreenCaptureFromPath(screenshotPath).build());
                    }
                } catch (Exception e) {
                    logger.error("Failed to attach screenshot to ExtentReport: {}", e.getMessage());
                }
            }
        }
        ExtentManager.removeTest();
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        logger.warn("--> TEST SKIPPED: {}. Reason: {}",
                testName, result.getThrowable() != null ? result.getThrowable().getMessage() : "Skipped");

        ExtentTest test = ExtentManager.getTest();
        if (test != null) {
            test.log(Status.SKIP, "Test skipped: " + (result.getThrowable() != null ? result.getThrowable().getMessage() : ""));
        }
        ExtentManager.removeTest();
    }
}
