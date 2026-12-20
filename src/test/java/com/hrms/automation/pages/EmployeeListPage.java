package com.hrms.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;

import java.util.List;

public class EmployeeListPage extends BasePage {
    private static final By ROWS = By.cssSelector("#employee-table tbody tr");
    private static final By NAMES = By.cssSelector("#employee-table tbody .name-text");
    private static final By IDS = By.cssSelector("#employee-table tbody .c-id");
    private static final By SEARCH_INPUT = By.id("search-input");
    private static final By SEARCH_BTN = By.id("search-btn");
    private static final By CLEAR_BTN = By.id("clear-btn");
    private static final By DEPT_FILTER = By.id("department-filter");
    private static final By RESULT_COUNT = By.id("result-count");
    private static final By EMPTY_STATE = By.id("empty-state");
    private static final By ADD_BTN = By.id("add-employee-btn");
    private static final By MODAL = By.id("delete-modal");
    private static final By MODAL_TEXT = By.id("delete-modal-text");
    private static final By CONFIRM_DELETE = By.id("confirm-delete");
    private static final By CANCEL_DELETE = By.id("cancel-delete");

    public EmployeeListPage(WebDriver driver) {
        super(driver);
        waitForUrlContaining("employees.html");
        visible(RESULT_COUNT);
        wait.until(d -> !text(RESULT_COUNT).isEmpty());
    }

    public int rowCount() { return driver.findElements(ROWS).size(); }
    public List<String> employeeNames() { return driver.findElements(NAMES).stream().map(WebElement::getText).toList(); }
    public List<String> employeeIds() { return driver.findElements(IDS).stream().map(WebElement::getText).toList(); }
    public boolean hasEmployee(String id) { return !driver.findElements(rowLocator(id)).isEmpty(); }
    public String resultCountText() { return text(RESULT_COUNT); }
    public boolean isEmptyStateDisplayed() { return isDisplayed(EMPTY_STATE); }
    public String emptyStateText() { return text(EMPTY_STATE); }

    private By rowLocator(String id) { return By.cssSelector("#employee-table tbody tr[data-id='" + id + "']"); }

    /** Text of one cell in an employee's row; column is a css class such as c-email, c-department or c-status. */
    public String cell(String id, String column) { return visible(By.cssSelector("#employee-table tbody tr[data-id='" + id + "'] td." + column)).getText().trim(); }

    // ---- search & filter -------------------------------------------------
    public EmployeeListPage search(String term) { type(SEARCH_INPUT, term); return this; }
    public EmployeeListPage clickSearchButton() { click(SEARCH_BTN); return this; }
    public EmployeeListPage clearFilters() { click(CLEAR_BTN); return this; }
    public EmployeeListPage filterByDepartment(String department) { selectByText(DEPT_FILTER, department); return this; }
    public String searchBoxValue() { return value(SEARCH_INPUT); }

    // ---- row actions -----------------------------------------------------
    public EmployeeViewPage viewEmployee(String id) { click(By.cssSelector("tr[data-id='" + id + "'] .btn-view")); return new EmployeeViewPage(driver); }
    public EmployeeFormPage editEmployee(String id) { click(By.cssSelector("tr[data-id='" + id + "'] .btn-edit")); return new EmployeeFormPage(driver); }
    public EmployeeFormPage clickAddEmployee() { click(ADD_BTN); return new EmployeeFormPage(driver); }

    public EmployeeListPage clickDelete(String id) { click(By.cssSelector("tr[data-id='" + id + "'] .btn-delete")); visible(MODAL); return this; }
    public String deleteDialogText() { return text(MODAL_TEXT); }
    public boolean isDeleteDialogDisplayed() { return isDisplayed(MODAL); }
    public EmployeeListPage confirmDelete() { click(CONFIRM_DELETE); wait.until(d -> !isDisplayed(MODAL)); return this; }
    public EmployeeListPage closeDeleteDialogWithEscape() { new Actions(driver).sendKeys(Keys.ESCAPE).perform(); wait.until(d -> !isDisplayed(MODAL)); return this; }
    public EmployeeListPage cancelDelete() { click(CANCEL_DELETE); wait.until(d -> !isDisplayed(MODAL)); return this; }
}
