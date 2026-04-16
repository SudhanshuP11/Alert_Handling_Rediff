package org.example;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.io.File;
import java.time.Duration;

public class
RediffTest {

    static final String XLFILE = System.getProperty("user.dir")
            + File.separator + "src"
            + File.separator + "main"
            + File.separator + "java"
            + File.separator + "DataExcel"
            + File.separator + "testdata.xlsx";

    static final String XLSHEET = "TestData";
    static final String BASE_URL = "https://www.rediff.com/";

    WebDriver driver;
    WebDriverWait wait;

    @BeforeClass(alwaysRun = true)
    public void setUp() {
        System.out.println("[INFO] Launching Chrome browser");
        driver = BrowserFactory.getDriver();
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    @Test(priority = 1, description = "Open Rediff homepage and verify it loads")
    public void testOpenHomePage() {
        ExtentTest test = ExtentReportListener.getTest();
        driver.get(BASE_URL);
        driver.manage().window().maximize();
        wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
        test.info("Navigated to homepage: " + BASE_URL);
        test.info("Page title: " + driver.getTitle());

        String screenshotPath = ScreenshotUtils.capture(driver, "01_HomePage");
        if (screenshotPath != null) test.addScreenCaptureFromPath(screenshotPath, "01_HomePage");

        Assert.assertTrue(driver.getTitle().length() > 0, "Homepage should load with a title");
    }

    @Test(priority = 2, description = "Validate Sign-In alert text", dependsOnMethods = "testOpenHomePage")
    public void testSignInAlert() throws Exception {
        ExtentTest test = ExtentReportListener.getTest();
        String expectedAlertText = ExcelUtils.getCellData(XLFILE, XLSHEET, 1, 0);
        test.info("Expected Sign-In alert: " + expectedAlertText);

        driver.findElement(By.xpath("//*[@id=\"signin_info\"]/a[1]")).click();
        test.info("Clicked Sign-In link");
        driver.findElement(By.xpath("//button[@name='proceed']")).click();
        test.info("Clicked Proceed button");

        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        String actualText = alert.getText();
        alert.accept();
        test.info("Alert accepted. Actual text: " + actualText);

        boolean passed = actualText.equals(expectedAlertText);
        ExcelUtils.writeResult(XLFILE, XLSHEET, 1, actualText, passed);

        String screenshotPath = ScreenshotUtils.capture(driver, "02_After_SignIn_Alert");
        if (screenshotPath != null) test.addScreenCaptureFromPath(screenshotPath, "02_After_SignIn_Alert");

        test.log(passed ? Status.PASS : Status.FAIL,
                "Sign-In alert — Expected: [" + expectedAlertText + "] | Actual: [" + actualText + "]");

        Assert.assertEquals(actualText, expectedAlertText, "Sign-In alert text mismatch");
    }

    @Test(priority = 3, description = "Validate Forgot Password alert text", dependsOnMethods = "testSignInAlert")
    public void testForgotPasswordAlert() throws Exception {
        ExtentTest test = ExtentReportListener.getTest();
        String expectedAlertText = ExcelUtils.getCellData(XLFILE, XLSHEET, 2, 0);
        test.info("Expected Forgot Password alert: " + expectedAlertText);

        driver.findElement(By.xpath("//a[normalize-space()='Forgot password?']")).click();
        test.info("Clicked Forgot Password link");
        driver.findElement(By.xpath("//button[@name='next']")).click();
        test.info("Clicked Next button");

        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        String actualText = alert.getText();
        alert.accept();
        test.info("Alert accepted. Actual text: " + actualText);

        boolean passed = actualText.equals(expectedAlertText);
        ExcelUtils.writeResult(XLFILE, XLSHEET, 2, actualText, passed);

        String screenshotPath = ScreenshotUtils.capture(driver, "03_After_ForgotPwd_Alert");
        if (screenshotPath != null) test.addScreenCaptureFromPath(screenshotPath, "03_After_ForgotPwd_Alert");

        test.log(passed ? Status.PASS : Status.FAIL,
                "Forgot Password alert — Expected: [" + expectedAlertText + "] | Actual: [" + actualText + "]");

        Assert.assertEquals(actualText, expectedAlertText, "Forgot Password alert text mismatch");
    }

    @Test(priority = 4, description = "Validate Privacy Policy page opens in new tab", dependsOnMethods = "testForgotPasswordAlert")
    public void testPrivacyPolicyPage() throws Exception {
        ExtentTest test = ExtentReportListener.getTest();

        // Navigate directly to homepage
        driver.get(BASE_URL);
        wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
        test.info("Navigated to homepage for Privacy Policy check");

        // Find Privacy Policy link (footer — off-screen)
        WebElement privacyLink = wait.until(
                ExpectedConditions.presenceOfElementLocated(
                        By.xpath("//a[normalize-space()='Privacy Policy']")));

        // Scroll to footer link
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("arguments[0].scrollIntoView(true);", privacyLink);
        Thread.sleep(500);

        // Get the href and open it in a NEW TAB using JavaScript (window.open)
        String href = privacyLink.getAttribute("href");
        test.info("Privacy Policy link href: " + href);

        String originalTab = driver.getWindowHandle();
        js.executeScript("window.open(arguments[0], '_blank');", href);

        // Wait for new tab to open
        wait.until(ExpectedConditions.numberOfWindowsToBe(2));
        test.info("New tab opened successfully");

        // Switch to the new tab
        for (String handle : driver.getWindowHandles()) {
            if (!handle.equals(originalTab)) {
                driver.switchTo().window(handle);
                break;
            }
        }

        // Wait for the policy page to load in the new tab
        wait.until(driver1 -> driver1.getCurrentUrl().contains("policy"));

        String pageTitle = driver.getTitle();
        String currentUrl = driver.getCurrentUrl();
        boolean passed = currentUrl.contains("policy");
        test.info("Privacy Policy page title: " + pageTitle);
        test.info("Privacy Policy page URL: " + currentUrl);

        ExcelUtils.writeResult(XLFILE, XLSHEET, 3,
                passed ? "Displayed: " + pageTitle : "Page load failed", passed);

        String screenshotPath = ScreenshotUtils.capture(driver, "04_PrivacyPolicy_Page");
        if (screenshotPath != null) test.addScreenCaptureFromPath(screenshotPath, "04_PrivacyPolicy_Page");

        test.log(passed ? Status.PASS : Status.FAIL,
                "Privacy Policy URL contains 'policy': " + passed);

        Assert.assertTrue(passed, "Privacy Policy page URL should contain 'policy'");

        // Close the new tab and switch back to the original tab
        driver.close();
        driver.switchTo().window(originalTab);
        test.info("Closed new tab, switched back to original");
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
            System.out.println("[INFO] Browser closed. Execution complete.");
            System.out.println("[INFO] Test results saved to: " + XLFILE);
            System.out.println("[INFO] Screenshots saved to: test-output/screenshots/");
            System.out.println("[INFO] Extent Report saved to: test-output/ExtentReport.html");
        }
    }
}
