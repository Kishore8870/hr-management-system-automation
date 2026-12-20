package com.hrms.automation.utils;

import com.hrms.automation.base.BaseTest;
import com.hrms.automation.base.DriverFactory;
import com.hrms.automation.model.Employee;
import com.hrms.automation.pages.*;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Not a test: drives the real application once and saves documentation screenshots to docs/screenshots.
 * Run: java -cp "target/test-classes:libs/*" com.hrms.automation.utils.ScreenshotTour [outputDir]
 */
public final class ScreenshotTour {
    private ScreenshotTour() { }

    public static void main(String[] args) throws Exception {
        Path out = Path.of(args.length > 0 ? args[0] : "docs/screenshots");
        Files.createDirectories(out);
        WebDriver d = DriverFactory.create();
        try {
            d.get(BaseTest.baseUrl() + "/index.html");
            LoginPage login = new LoginPage(d);
            shot(d, out, "01-login");
            login.attemptLogin("admin", "wrong-password");
            login.errorMessage();
            shot(d, out, "02-login-invalid-credentials");
            DashboardPage dashboard = login.login("admin", "Admin@123");
            shot(d, out, "03-dashboard");
            EmployeeListPage list = dashboard.openEmployees();
            shot(d, out, "04-employee-list");
            list.search("engineer");
            shot(d, out, "05-search-results");
            list.clearFilters();
            EmployeeFormPage form = list.openAddEmployee();
            form.saveExpectingErrors();
            shot(d, out, "06-add-employee-validation-errors");
            form.fill(new Employee().name("Nisha Patel").email("nisha.patel@peopledesk.test").phone("9123456780").department("Finance")
                    .designation("Financial Analyst").salary("560000").joinDate("2024-02-12").status("Active"));
            shot(d, out, "07-add-employee-filled");
            list = form.saveExpectingSuccess();
            list.toastMessage();
            shot(d, out, "08-employee-added");
            EmployeeViewPage view = list.viewEmployee("EMP001");
            shot(d, out, "09-view-employee");
            form = view.clickEdit();
            shot(d, out, "10-edit-employee");
            list = form.cancel();
            list.clickDelete("EMP007");
            shot(d, out, "11-delete-confirmation");
            list.cancelDelete();
            d.manage().window().setSize(new Dimension(420, 900));
            list.openDashboard();
            shot(d, out, "12-dashboard-mobile-width");
        } finally {
            d.quit();
            AppServer.stop();
        }
        System.out.println("Screenshots saved to " + out.toAbsolutePath());
    }

    private static void shot(WebDriver d, Path dir, String name) throws Exception {
        Files.write(dir.resolve(name + ".png"), ((TakesScreenshot) d).getScreenshotAs(OutputType.BYTES));
    }
}
