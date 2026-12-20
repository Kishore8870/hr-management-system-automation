package com.hrms.automation.listeners;

import com.hrms.automation.base.DriverHolder;
import com.hrms.automation.utils.ScreenshotUtil;
import org.openqa.selenium.WebDriver;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.nio.file.Path;

/** Captures a screenshot whenever a test fails and stores its path on the result for the report. */
public class TestListener implements ITestListener {
    @Override
    public void onTestFailure(ITestResult result) {
        WebDriver driver = DriverHolder.get();
        if (driver == null) return;
        try {
            Path shot = ScreenshotUtil.capture(driver, result.getTestClass().getRealClass().getSimpleName() + "_" + result.getMethod().getMethodName());
            result.setAttribute("screenshot", shot.toAbsolutePath().toString());
            System.out.println("[FAILED] " + result.getName() + " -> screenshot: " + shot);
        } catch (Exception e) {
            System.out.println("[WARN] Could not capture screenshot: " + e.getMessage());
        }
    }
}
