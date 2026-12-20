package com.hrms.automation.pages;

import com.hrms.automation.model.Employee;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.util.LinkedHashMap;
import java.util.Map;

/** Page object for both "Add employee" and "Edit employee" (same form, different title and prefilled values). */
public class EmployeeFormPage extends BasePage {
    public static final String[] FIELD_KEYS = {"name", "email", "phone", "department", "designation", "salary", "joinDate"};
    private static final By TITLE = By.id("form-title");
    private static final By ID = By.id("emp-id");
    private static final By NAME = By.id("emp-name");
    private static final By EMAIL = By.id("emp-email");
    private static final By PHONE = By.id("emp-phone");
    private static final By DEPARTMENT = By.id("emp-department");
    private static final By DESIGNATION = By.id("emp-designation");
    private static final By SALARY = By.id("emp-salary");
    private static final By JOIN_DATE = By.id("emp-joindate");
    private static final By STATUS = By.id("emp-status");
    private static final By SAVE = By.id("save-btn");
    private static final By CANCEL = By.id("cancel-btn");
    private static final By NOT_FOUND = By.id("not-found");

    public EmployeeFormPage(WebDriver driver) {
        super(driver);
        waitForUrlContaining("employee-form.html");
        visible(TITLE);
    }

    public String title() { return text(TITLE); }
    public boolean isNotFoundDisplayed() { return isDisplayed(NOT_FOUND); }

    // ---- typing ----------------------------------------------------------
    public EmployeeFormPage fill(Employee e) {
        type(NAME, e.name);
        type(EMAIL, e.email);
        type(PHONE, e.phone);
        if (!e.department.isEmpty()) selectByText(DEPARTMENT, e.department);
        type(DESIGNATION, e.designation);
        type(SALARY, e.salary);
        setDate(JOIN_DATE, e.joinDate);
        if (!e.status.isEmpty()) selectByText(STATUS, e.status);
        return this;
    }

    public EmployeeFormPage setName(String v) { type(NAME, v); return this; }
    public EmployeeFormPage setEmail(String v) { type(EMAIL, v); return this; }
    public EmployeeFormPage setPhone(String v) { type(PHONE, v); return this; }
    public EmployeeFormPage setDepartment(String v) { selectByText(DEPARTMENT, v); return this; }
    public EmployeeFormPage setDesignation(String v) { type(DESIGNATION, v); return this; }
    public EmployeeFormPage setSalary(String v) { type(SALARY, v); return this; }
    public EmployeeFormPage setStatus(String v) { selectByText(STATUS, v); return this; }

    // ---- submitting ------------------------------------------------------
    /** Saves a valid form: waits for the redirect to the employee list. */
    public EmployeeListPage saveExpectingSuccess() {
        click(SAVE);
        return new EmployeeListPage(driver);
    }

    /** Saves an invalid form: the page stays put and shows validation messages. */
    public EmployeeFormPage saveExpectingErrors() { click(SAVE); return this; }

    public EmployeeListPage cancel() { click(CANCEL); return new EmployeeListPage(driver); }

    // ---- reading ---------------------------------------------------------
    public String fieldValue(String key) {
        return switch (key) {
            case "id" -> value(ID);
            case "name" -> value(NAME);
            case "email" -> value(EMAIL);
            case "phone" -> value(PHONE);
            case "department" -> value(DEPARTMENT);
            case "designation" -> value(DESIGNATION);
            case "salary" -> value(SALARY);
            case "joinDate" -> value(JOIN_DATE);
            case "status" -> value(STATUS);
            default -> throw new IllegalArgumentException("Unknown field " + key);
        };
    }

    public boolean isIdReadOnly() { return visible(ID).getDomAttribute("readonly") != null; }

    /** Validation message under a field ("" when there is none). */
    public String errorFor(String key) { return driver.findElement(By.id("err-" + key)).getText().trim(); }

    /** All visible validation messages, keyed by field. */
    public Map<String, String> allErrors() {
        Map<String, String> errors = new LinkedHashMap<>();
        for (String key : FIELD_KEYS) {
            String msg = errorFor(key);
            if (!msg.isEmpty()) errors.put(key, msg);
        }
        return errors;
    }
}
