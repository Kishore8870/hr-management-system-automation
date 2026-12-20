package com.hrms.automation.tests;

import com.hrms.automation.base.BaseTest;
import com.hrms.automation.pages.DashboardPage;
import com.hrms.automation.pages.LoginPage;
import com.hrms.automation.utils.TestDataProviders;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class LoginTests extends BaseTest {

    @Test(groups = {"smoke", "regression"}, description = "TC_LGN_001: Admin signs in with valid credentials and lands on the dashboard")
    public void validLoginOpensDashboard() {
        DashboardPage dashboard = openLoginPage().login(ADMIN_USER, ADMIN_PASSWORD);
        assertTrue(dashboard.isLoaded(), "Dashboard should be displayed after a valid login");
        assertEquals(dashboard.welcomeText(), "Welcome back, Admin");
        assertEquals(dashboard.signedInUser(), "Admin");
    }

    @Test(groups = "regression", description = "TC_LGN_002: Username is trimmed and not case sensitive")
    public void usernameIsTrimmedAndCaseInsensitive() {
        DashboardPage dashboard = openLoginPage().login("  ADMIN  ", ADMIN_PASSWORD);
        assertTrue(dashboard.isLoaded());
    }

    @Test(groups = {"regression", "negative"}, dataProvider = "invalidLogins", dataProviderClass = TestDataProviders.class,
            description = "TC_LGN_003: Login is rejected for invalid credentials (data driven)")
    public void invalidCredentialsAreRejected(String caseId, String username, String password, String expectedError) {
        LoginPage login = openLoginPage().attemptLogin(username, password);
        assertEquals(login.errorMessage(), expectedError, "Error message for case " + caseId);
        assertTrue(currentUrlIsLogin(), "User must stay on the login page for case " + caseId);
    }

    @Test(groups = {"regression", "negative"}, description = "TC_LGN_004: A password with a trailing space is rejected")
    public void passwordWithTrailingSpaceIsRejected() {
        LoginPage login = openLoginPage().attemptLogin(ADMIN_USER, ADMIN_PASSWORD + " ");
        assertEquals(login.errorMessage(), "Invalid username or password.");
    }

    @Test(groups = {"regression", "negative"}, description = "TC_LGN_005: Empty username shows a required message")
    public void emptyUsernameShowsValidation() {
        LoginPage login = openLoginPage().attemptLogin("", ADMIN_PASSWORD);
        assertEquals(login.usernameError(), "Username is required.");
        assertFalse(login.isErrorDisplayed(), "Credential error must not be shown for an empty field");
    }

    @Test(groups = {"regression", "negative"}, description = "TC_LGN_006: Empty password shows a required message")
    public void emptyPasswordShowsValidation() {
        LoginPage login = openLoginPage().attemptLogin(ADMIN_USER, "");
        assertEquals(login.passwordError(), "Password is required.");
    }

    @Test(groups = {"regression", "negative"}, description = "TC_LGN_007: Both fields empty show both required messages")
    public void emptyFormShowsBothValidations() {
        LoginPage login = openLoginPage().attemptLogin("", "");
        assertEquals(login.usernameError(), "Username is required.");
        assertEquals(login.passwordError(), "Password is required.");
        assertTrue(currentUrlIsLogin());
    }

    @Test(groups = "regression", description = "TC_LGN_008: Password field masks the typed characters")
    public void passwordFieldIsMasked() {
        assertEquals(openLoginPage().passwordFieldType(), "password");
    }

    @Test(groups = {"smoke", "regression"}, description = "TC_LGN_009: Logout returns to the login page with a confirmation message")
    public void logoutReturnsToLoginPage() {
        LoginPage login = loginAsAdmin().signOut();
        assertTrue(login.isLoginFormDisplayed());
        assertEquals(login.infoMessage(), "You have been signed out.");
    }

    @Test(groups = "regression", description = "TC_LGN_010: Browser Back after logout does not expose the dashboard")
    public void backButtonAfterLogoutDoesNotShowDashboard() {
        loginAsAdmin().signOut();
        driver.navigate().back();
        LoginPage login = new LoginPage(driver);
        assertTrue(login.isLoginFormDisplayed(), "Login page must be shown instead of the dashboard");
        assertFalse(driver.getCurrentUrl().contains("dashboard.html"));
    }

    @Test(groups = {"regression", "negative"}, description = "TC_LGN_011: Protected page redirects an anonymous visitor to login")
    public void protectedPageRedirectsToLogin() {
        driver.get(baseUrl() + "/employees.html");
        LoginPage login = new LoginPage(driver);
        assertEquals(login.infoMessage(), "Please sign in to continue.");
        assertTrue(currentUrlIsLogin());
    }

    @Test(groups = "regression", description = "TC_LGN_012: Signed-in user opening the login page is sent to the dashboard")
    public void signedInUserSkipsLoginPage() {
        loginAsAdmin();
        driver.get(baseUrl() + "/index.html");
        assertTrue(new DashboardPage(driver).isLoaded());
    }

    @Test(groups = "regression", description = "TC_LGN_013: Session survives a page refresh")
    public void sessionSurvivesRefresh() {
        loginAsAdmin();
        driver.navigate().refresh();
        assertTrue(new DashboardPage(driver).isLoaded());
    }

    private boolean currentUrlIsLogin() { return driver.getCurrentUrl().contains("index.html"); }
}
