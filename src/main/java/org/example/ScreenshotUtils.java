
package org.example;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

public class ScreenshotUtils {

    private static final String SCREENSHOT_DIR = "test-output" + File.separator + "screenshots";


    public static String capture(WebDriver driver, String stepName) {
        try {
            File src  = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            String dest = SCREENSHOT_DIR + File.separator + stepName + ".png";

            // Create directory if it does not exist
            Files.createDirectories(Paths.get(SCREENSHOT_DIR));
            Files.copy(src.toPath(), Paths.get(dest), StandardCopyOption.REPLACE_EXISTING);

            System.out.println("[SCREENSHOT] Saved → " + dest);
            // Return path relative to test-output/ so ExtentReport HTML can resolve it
            return "screenshots" + File.separator + stepName + ".png";
        } catch (Exception e) {
            System.out.println("[SCREENSHOT] Skipped for step: " + stepName
                    + " | Reason: " + e.getMessage());
            return null;
        }
    }
}
