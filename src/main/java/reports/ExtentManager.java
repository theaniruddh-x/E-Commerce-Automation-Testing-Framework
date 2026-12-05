package reports;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import utilities.ConfigReader;

import java.io.File;

/**
 * Thread-safe ExtentReports management class.
 * Configures the Spark Reporter and provides thread-isolated ExtentTest instances.
 */
public class ExtentManager {

    private static final Logger logger = LogManager.getLogger(ExtentManager.class);
    private static ExtentReports extent;
    private static final ThreadLocal<ExtentTest> extentTestThreadLocal = new ThreadLocal<>();

    /**
     * Initializes the ExtentReports instance if not already initialized.
     */
    public static synchronized ExtentReports getInstance() {
        if (extent == null) {
            String reportDir = ConfigReader.getReportDir();
            File dir = new File(reportDir);
            if (!dir.exists()) {
                boolean created = dir.mkdirs();
                if (created) {
                    logger.debug("Created report directory: {}", dir.getAbsolutePath());
                }
            }

            String reportPath = reportDir + ConfigReader.getReportName();
            ExtentSparkReporter sparkReporter = new ExtentSparkReporter(reportPath);

            sparkReporter.config().setDocumentTitle("SauceDemo Automation Execution Report");
            sparkReporter.config().setReportName("Swag Labs E-Commerce Test Automation Suite");
            sparkReporter.config().setTheme(Theme.STANDARD);
            sparkReporter.config().setTimeStampFormat("EEEE, MMMM dd, yyyy, hh:mm a '('zzz')'");
            sparkReporter.config().setEncoding("UTF-8");

            extent = new ExtentReports();
            extent.attachReporter(sparkReporter);

            // Add environment and runtime system information
            extent.setSystemInfo("Application", "SauceDemo (Swag Labs)");
            extent.setSystemInfo("Environment", "QA / Production Simulation");
            extent.setSystemInfo("URL", ConfigReader.getUrl());
            extent.setSystemInfo("Browser", ConfigReader.getBrowser().toUpperCase());
            extent.setSystemInfo("OS", System.getProperty("os.name"));
            extent.setSystemInfo("Java Version", System.getProperty("java.version"));
            extent.setSystemInfo("User", System.getProperty("user.name"));

            logger.info("ExtentReports initialized successfully at: {}", reportPath);
        }
        return extent;
    }

    /**
     * Creates an ExtentTest node and binds it to the current thread.
     */
    public static ExtentTest createTest(String testName, String description) {
        ExtentTest test = getInstance().createTest(testName, description);
        extentTestThreadLocal.set(test);
        return test;
    }

    /**
     * Gets the current thread's ExtentTest instance.
     */
    public static ExtentTest getTest() {
        return extentTestThreadLocal.get();
    }

    /**
     * Removes the current thread's ExtentTest instance to prevent memory leaks.
     */
    public static void removeTest() {
        extentTestThreadLocal.remove();
    }

    /**
     * Flushes the ExtentReports writing all data to HTML report file.
     */
    public static synchronized void flush() {
        if (extent != null) {
            extent.flush();
            logger.info("ExtentReports flushed and written to disk.");
        }
    }
}
