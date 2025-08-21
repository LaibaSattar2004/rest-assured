package base;
import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import org.testng.ITestResult;
import org.testng.annotations.*;

import java.lang.reflect.Method;

public class BaseTest {

    protected static ExtentReports extent;
    protected static ThreadLocal<ExtentTest> test = new ThreadLocal<>();

    @BeforeSuite
    public void setupExtentReport() {
        ExtentSparkReporter spark = new ExtentSparkReporter("test-output/ExtentReport.html");
        extent = new ExtentReports();
        extent.attachReporter(spark);
        extent.setSystemInfo("Tester", "Laiba Sattar Khan");
        extent.setSystemInfo("Environment", "QA");
        extent.setSystemInfo("Platform", "REST API");
    }

    @BeforeMethod
    public void startTest(Method method) {
        ExtentTest extentTest = extent.createTest(method.getName());
        test.set(extentTest);
    }

    @AfterMethod
    public void tearDownMethod(ITestResult result) {
        ExtentTest extentTest = test.get();

        if (result.getStatus() == ITestResult.FAILURE) {
            extentTest.fail(result.getThrowable());
        } else if (result.getStatus() == ITestResult.SKIP) {
            extentTest.skip("Test skipped: " + result.getName());
        } else {
            extentTest.pass("Test passed: " + result.getName());
        }

        test.remove();
    }

    @AfterSuite
    public void tearDownExtentReport() {
        extent.flush();
    }

    public ExtentTest getTest() {
        return test.get();
    }
}
