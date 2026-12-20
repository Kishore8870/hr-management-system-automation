package com.hrms.automation.tests;

import com.hrms.automation.base.BaseTest;
import com.hrms.automation.pages.EmployeeFormPage;
import com.hrms.automation.pages.EmployeeListPage;
import com.hrms.automation.pages.EmployeeViewPage;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import static org.testng.Assert.*;

public class ViewEmployeeTests extends BaseTest {

    @Test(groups = {"smoke", "regression"}, description = "TC_VEW_001: View page shows every detail of the selected employee")
    public void viewShowsAllDetails() {
        EmployeeViewPage view = loginAsAdmin().openEmployees().viewEmployee("EMP001");
        SoftAssert soft = new SoftAssert();
        soft.assertEquals(view.heading(), "Aarav Sharma");
        soft.assertEquals(view.detail("id"), "EMP001");
        soft.assertEquals(view.detail("email"), "aarav.sharma@peopledesk.test");
        soft.assertEquals(view.detail("phone"), "9876543210");
        soft.assertEquals(view.detail("department"), "Engineering");
        soft.assertEquals(view.detail("designation"), "Software Engineer");
        soft.assertEquals(view.detail("salary"), "\u20B97,20,000");
        soft.assertEquals(view.detail("joindate"), "14 Jun 2021");
        soft.assertEquals(view.detail("status"), "Active");
        soft.assertAll();
    }

    @Test(groups = "regression", description = "TC_VEW_002: An employee on leave is shown with the On Leave status")
    public void viewShowsOnLeaveStatus() {
        assertEquals(loginAsAdmin().openEmployees().viewEmployee("EMP007").detail("status"), "On Leave");
    }

    @Test(groups = {"regression", "negative"}, description = "TC_VEW_003: Unknown employee ID shows a not-found message")
    public void unknownEmployeeShowsNotFound() {
        loginAsAdmin();
        driver.get(baseUrl() + "/employee-view.html?id=EMP999");
        EmployeeViewPage view = new EmployeeViewPage(driver);
        assertTrue(view.isNotFoundDisplayed());
    }

    @Test(groups = "regression", description = "TC_VEW_004: Edit from the view page opens the form prefilled with the same employee")
    public void editButtonOpensPrefilledForm() {
        EmployeeFormPage form = loginAsAdmin().openEmployees().viewEmployee("EMP003").clickEdit();
        assertEquals(form.title(), "Edit employee");
        assertEquals(form.fieldValue("id"), "EMP003");
        assertEquals(form.fieldValue("name"), "Karthik Raman");
    }

    @Test(groups = "regression", description = "TC_VEW_005: Back to list returns to the employee list")
    public void backButtonReturnsToList() {
        EmployeeListPage list = loginAsAdmin().openEmployees().viewEmployee("EMP002").clickBack();
        assertEquals(list.rowCount(), 8);
    }
}
