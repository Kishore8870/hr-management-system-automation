package com.hrms.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class EmployeeViewPage extends BasePage {
    private static final By HEADING = By.id("view-heading");
    private static final By NOT_FOUND = By.id("not-found");
    private static final By EDIT = By.id("edit-btn");
    private static final By BACK = By.id("back-btn");

    public EmployeeViewPage(WebDriver driver) {
        super(driver);
        waitForUrlContaining("employee-view.html");
        visible(HEADING);
    }

    public String heading() { return text(HEADING); }
    public boolean isNotFoundDisplayed() { return isDisplayed(NOT_FOUND); }

    /** Value of a detail row: id, name, email, phone, department, designation, salary, joindate or status. */
    public String detail(String field) { return text(By.id("view-" + field)); }

    public EmployeeFormPage clickEdit() { click(EDIT); return new EmployeeFormPage(driver); }
    public EmployeeListPage clickBack() { click(BACK); return new EmployeeListPage(driver); }
}
