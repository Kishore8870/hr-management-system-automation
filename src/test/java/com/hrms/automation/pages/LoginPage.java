package com.hrms.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {
    private static final By USERNAME = By.id("username");
    private static final By PASSWORD = By.id("password");
    private static final By LOGIN_BTN = By.id("login-btn");
    private static final By LOGIN_ERROR = By.id("login-error");
    private static final By LOGIN_INFO = By.id("login-info");
    private static final By USERNAME_ERROR = By.id("err-username");
    private static final By PASSWORD_ERROR = By.id("err-password");

    public LoginPage(WebDriver driver) {
        super(driver);
        visible(LOGIN_BTN);
    }

    public LoginPage enterCredentials(String username, String password) {
        type(USERNAME, username);
        type(PASSWORD, password);
        return this;
    }

    /** Successful login: waits for and returns the dashboard. */
    public DashboardPage login(String username, String password) {
        enterCredentials(username, password);
        click(LOGIN_BTN);
        return new DashboardPage(driver);
    }

    /** Login expected to be rejected: stays on the login page. */
    public LoginPage attemptLogin(String username, String password) {
        enterCredentials(username, password);
        click(LOGIN_BTN);
        return this;
    }

    public String errorMessage() { return text(LOGIN_ERROR); }
    public boolean isErrorDisplayed() { return isDisplayed(LOGIN_ERROR); }
    public String infoMessage() { return text(LOGIN_INFO); }
    public String usernameError() { return text(USERNAME_ERROR); }
    public String passwordError() { return text(PASSWORD_ERROR); }
    public String passwordFieldType() { return visible(PASSWORD).getDomAttribute("type"); }
    public boolean isLoginFormDisplayed() { return isDisplayed(LOGIN_BTN); }
}
