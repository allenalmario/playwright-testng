package base;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.microsoft.playwright.Page;
import factory.PlaywrightFactory;
import lombok.extern.slf4j.Slf4j;
import org.testng.ITestResult;
import org.testng.annotations.*;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.Properties;

@Slf4j
public class BaseTest {

    protected PlaywrightFactory playwrightFactory;
    protected Page page;
    protected Properties props;

    protected static ExtentReports extent;
    protected static ExtentTest test;

    @BeforeSuite(alwaysRun = true)
    public void setup() {
        log.info("--------------------SETUP----------------------");
        playwrightFactory = new PlaywrightFactory();
        playwrightFactory.initProperties();
        playwrightFactory.initPlaywright();
        page = playwrightFactory.getPage();
        props = playwrightFactory.getProps();

        extent = new ExtentReports();
        ExtentSparkReporter spark = new ExtentSparkReporter("target/test-output/ExtentReport.html");
        extent.attachReporter(spark);

        log.info("Creating Extent Report");
    }

    @BeforeMethod()
    public void beforeTest(Method method) {
        log.info("--------------------BEFORE_TEST----------------------");
        String testCaseName = method.getAnnotation(Test.class).description();
        log.info("Starting test case: {}", testCaseName);
        test = extent.createTest(testCaseName);

        // group by class name
        String className = method.getDeclaringClass().getSimpleName();
        test.assignCategory(className);
    }

    @AfterMethod()
    public void afterTest(Method method, ITestResult result) {
        log.info("--------------------AFTER_TEST----------------------");
        log.info("Test execution complete for: {}", method.getAnnotation(Test.class).description());
        String status = "";
        if (result.getStatus() == ITestResult.SUCCESS) {
            test.pass("Test passed");
            status = "PASSED";
        } else if (result.getStatus() == ITestResult.FAILURE) {
            test.fail("Test failed: " + result.getThrowable().getMessage());
            status = "FAILED";

            byte[] screenshotBytes = page.screenshot(new Page.ScreenshotOptions());

            // Save to file
            String screenshotPath = "target/screenshots/failure_" + System.currentTimeMillis() + ".png";

            try {
                // Make sure directory exists
                File screenshotDir = new File("target/screenshots");
                if (!screenshotDir.exists()) {
                    screenshotDir.mkdirs();
                }

                //Write screenshot to file
                Files.write(Paths.get(screenshotPath), screenshotBytes);
            } catch (IOException e) {
                log.error(e.getMessage());
                test.warning("Could not save screenshot to file: " + e.getMessage());
            }

            String base64Screenshot = Base64.getEncoder().encodeToString(screenshotBytes);

            test.fail("Screenshot of failure", MediaEntityBuilder.createScreenCaptureFromBase64String(base64Screenshot).build());

        } else if (result.getStatus() == ITestResult.SKIP) {
            test.skip("Test skipped");
            status = "SKIPPED";
        }
        log.info("Test status: {}", status);
    }

    @AfterSuite(alwaysRun = true)
    public void teardown() {
        log.info("--------------------TEAR_DOWN----------------------");
        log.info("All test execution is completed, see results below");
        deleteScreenshots("./target/screenshots");
        playwrightFactory.closeBrowser();
        playwrightFactory.quitPlaywright();
        if (extent != null) {
            extent.flush();
            log.info("Extent Report generated");
        }
    }

    public static void deleteScreenshots(String folderPath) {
        File folder = new File(folderPath);
        if (!folder.exists()) {
            log.info("The folder '" + folderPath + "' does not exist.");
            return;
        }

        for (File file: folder.listFiles()) {
            if (file.isFile()) {
                boolean deleted = file.delete();
                if (deleted) {
                    log.info("Deleted: " + file.getAbsolutePath());
                } else {
                    log.info("Failed to delete: " + file.getAbsolutePath());
                }
            }
        }
    }

}