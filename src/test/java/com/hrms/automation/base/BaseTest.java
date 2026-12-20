package com.hrms.automation.base;

import com.hrms.automation.config.ConfigReader;
import com.hrms.automation.pages.DashboardPage;
import com.hrms.automation.pages.LoginPage;
import com.hrms.automation.utils.AppServer;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeMethod;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;

/** Every test gets a fresh browser and a clean (re-seeded) application state. */
public abstract class BaseTest {
    public static final String ADMIN_USER = "admin";
    public static final String ADMIN_PASSWORD = "Admin@123";
    protected WebDriver driver;

    /** URL of the application under test: base.url if configured, otherwise the embedded local server. */
    public static synchronized String baseUrl() {
        String configured = ConfigReader.get("base.url");
        if (!configured.isEmpty()) return configured.replaceAll("/+$", "");
        try {
            return AppServer.start(Path.of(ConfigReader.get("app.dir")), 0);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not start the embedded app server", e);
        }
    }

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        driver = DriverFactory.create();
        DriverHolder.set(driver);
        driver.get(baseUrl() + "/index.html");
        ((JavascriptExecutor) driver).executeScript("localStorage.clear(); sessionStorage.clear();");
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (driver != null) driver.quit();
        DriverHolder.clear();
    }

    @AfterSuite(alwaysRun = true)
    public void stopApp() { AppServer.stop(); }

    protected LoginPage openLoginPage() {
        driver.get(baseUrl() + "/index.html");
        return new LoginPage(driver);
    }

    protected DashboardPage loginAsAdmin() {
        return openLoginPage().login(ADMIN_USER, ADMIN_PASSWORD);
    }
}
