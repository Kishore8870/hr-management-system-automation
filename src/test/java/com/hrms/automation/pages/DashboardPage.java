package com.hrms.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

public class DashboardPage extends BasePage {
    private static final By WELCOME = By.id("welcome");
    private static final By TOTAL = By.id("stat-total");
    private static final By ACTIVE = By.id("stat-active");
    private static final By DEPARTMENTS = By.id("stat-departments");
    private static final By PAYROLL = By.id("stat-payroll");
    private static final By RECENT_NAMES = By.cssSelector("#recent-hires tbody td.c-name");
    private static final By DEPT_ROWS = By.cssSelector("#dept-breakdown li");
    private static final By ADD_BTN = By.id("add-employee-btn");

    public DashboardPage(WebDriver driver) {
        super(driver);
        waitForUrlContaining("dashboard.html");
        visible(WELCOME);
    }

    public boolean isLoaded() { return isDisplayed(WELCOME) && currentUrl().contains("dashboard.html"); }
    public String welcomeText() { return text(WELCOME); }
    public int totalEmployees() { return Integer.parseInt(text(TOTAL)); }
    public int activeEmployees() { return Integer.parseInt(text(ACTIVE)); }
    public int departmentCount() { return Integer.parseInt(text(DEPARTMENTS)); }
    public String monthlyPayroll() { return text(PAYROLL); }

    public List<String> recentHireNames() { return driver.findElements(RECENT_NAMES).stream().map(WebElement::getText).toList(); }

    /** Department names in the order they appear in the breakdown (largest first). */
    public List<String> departmentOrder() {
        return driver.findElements(DEPT_ROWS).stream().map(li -> li.getDomAttribute("data-dept")).toList();
    }

    public int headcountFor(String department) {
        return Integer.parseInt(driver.findElement(By.cssSelector("#dept-breakdown li[data-dept='" + department + "'] .dept-count")).getText().trim());
    }

    public EmployeeFormPage clickAddEmployee() { click(ADD_BTN); return new EmployeeFormPage(driver); }
}
