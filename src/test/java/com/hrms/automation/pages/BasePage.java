package com.hrms.automation.pages;

import com.hrms.automation.config.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/** Shared Selenium helpers (explicit waits only) plus the sidebar present on every signed-in page. */
public abstract class BasePage {
    protected final WebDriver driver;
    protected final WebDriverWait wait;

    private static final By NAV_DASHBOARD = By.id("nav-dashboard");
    private static final By NAV_EMPLOYEES = By.id("nav-employees");
    private static final By NAV_ADD = By.id("nav-add");
    private static final By LOGOUT = By.id("logout-btn");
    private static final By CURRENT_USER = By.id("current-user");
    private static final By TOAST = By.id("toast");

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getInt("explicit.wait.seconds", 10)));
    }

    protected WebElement visible(By locator) { return wait.until(ExpectedConditions.visibilityOfElementLocated(locator)); }

    protected void click(By locator) { wait.until(ExpectedConditions.elementToBeClickable(locator)).click(); }

    protected void type(By locator, String text) {
        WebElement el = visible(locator);
        el.clear();
        if (text != null && !text.isEmpty()) el.sendKeys(text);
    }

    protected String text(By locator) { return visible(locator).getText().trim(); }

    protected String value(By locator) { return visible(locator).getDomProperty("value"); }

    protected boolean isDisplayed(By locator) {
        List<WebElement> found = driver.findElements(locator);
        return !found.isEmpty() && found.get(0).isDisplayed();
    }

    protected void selectByText(By locator, String text) { new Select(visible(locator)).selectByVisibleText(text); }

    /** Date inputs are locale dependent, so the value is set through JavaScript (standard workaround). */
    protected void setDate(By locator, String isoDate) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].value=arguments[1];arguments[0].dispatchEvent(new Event('input',{bubbles:true}));arguments[0].dispatchEvent(new Event('change',{bubbles:true}));",
                visible(locator), isoDate);
    }

    protected void waitForUrlContaining(String fragment) { wait.until(ExpectedConditions.urlContains(fragment)); }

    public String currentUrl() { return driver.getCurrentUrl(); }

    // ---- sidebar / toast -------------------------------------------------
    public DashboardPage openDashboard() { click(NAV_DASHBOARD); return new DashboardPage(driver); }
    public EmployeeListPage openEmployees() { click(NAV_EMPLOYEES); return new EmployeeListPage(driver); }
    public EmployeeFormPage openAddEmployee() { click(NAV_ADD); return new EmployeeFormPage(driver); }

    public LoginPage signOut() { click(LOGOUT); waitForUrlContaining("index.html"); return new LoginPage(driver); }

    public String signedInUser() { return text(CURRENT_USER); }

    public String toastMessage() { return text(TOAST); }
}
