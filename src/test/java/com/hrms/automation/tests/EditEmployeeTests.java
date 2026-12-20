package com.hrms.automation.tests;

import com.hrms.automation.base.BaseTest;
import com.hrms.automation.pages.EmployeeFormPage;
import com.hrms.automation.pages.EmployeeListPage;
import com.hrms.automation.pages.EmployeeViewPage;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import static org.testng.Assert.*;

public class EditEmployeeTests extends BaseTest {

    @Test(groups = "regression", description = "TC_EDT_001: Edit form is prefilled with the employee's current data")
    public void editFormIsPrefilled() {
        EmployeeFormPage form = loginAsAdmin().openEmployees().editEmployee("EMP005");
        SoftAssert soft = new SoftAssert();
        soft.assertEquals(form.title(), "Edit employee");
        soft.assertEquals(form.fieldValue("id"), "EMP005");
        soft.assertEquals(form.fieldValue("name"), "Rohan Mehta");
        soft.assertEquals(form.fieldValue("email"), "rohan.mehta@peopledesk.test");
        soft.assertEquals(form.fieldValue("phone"), "9700011122");
        soft.assertEquals(form.fieldValue("department"), "Sales");
        soft.assertEquals(form.fieldValue("designation"), "Sales Manager");
        soft.assertEquals(form.fieldValue("salary"), "850000");
        soft.assertEquals(form.fieldValue("joinDate"), "2018-08-01");
        soft.assertEquals(form.fieldValue("status"), "Active");
        soft.assertTrue(form.isIdReadOnly(), "Employee ID must be read only");
        soft.assertAll();
    }

    @Test(groups = {"smoke", "regression"}, description = "TC_EDT_002: Changes to designation and salary are saved and shown on the view page")
    public void updateDesignationAndSalary() {
        EmployeeListPage list = loginAsAdmin().openEmployees().editEmployee("EMP004")
                .setDesignation("Senior QA Engineer").setSalary("750000").saveExpectingSuccess();
        assertEquals(list.toastMessage(), "Employee Meera Iyer (EMP004) updated successfully.");
        assertEquals(list.cell("EMP004", "c-designation"), "Senior QA Engineer");
        EmployeeViewPage view = list.viewEmployee("EMP004");
        assertEquals(view.detail("salary"), "\u20B97,50,000");
    }

    @Test(groups = "regression", description = "TC_EDT_003: Department and status can be changed")
    public void updateDepartmentAndStatus() {
        EmployeeListPage list = loginAsAdmin().openEmployees().editEmployee("EMP006")
                .setDepartment("Sales").setStatus("On Leave").saveExpectingSuccess();
        assertEquals(list.cell("EMP006", "c-department"), "Sales");
        assertEquals(list.cell("EMP006", "c-status"), "On Leave");
        assertEquals(list.openDashboard().activeEmployees(), 6, "Active count drops from 7 to 6");
    }

    @Test(groups = {"regression", "negative"}, description = "TC_EDT_004: Email already used by another employee is rejected")
    public void duplicateEmailIsRejected() {
        EmployeeFormPage form = loginAsAdmin().openEmployees().editEmployee("EMP002")
                .setEmail("aarav.sharma@peopledesk.test").saveExpectingErrors();
        assertEquals(form.errorFor("email"), "An employee with this email already exists.");
        assertTrue(form.currentUrl().contains("employee-form.html"));
    }

    @Test(groups = "regression", description = "TC_EDT_005: Saving without changing the email is not treated as a duplicate")
    public void ownEmailIsAllowed() {
        EmployeeListPage list = loginAsAdmin().openEmployees().editEmployee("EMP002").setDesignation("Senior HR Executive").saveExpectingSuccess();
        assertEquals(list.cell("EMP002", "c-designation"), "Senior HR Executive");
    }

    @Test(groups = {"regression", "negative"}, description = "TC_EDT_006: Invalid values are rejected while editing")
    public void invalidValuesAreRejectedOnEdit() {
        EmployeeFormPage form = loginAsAdmin().openEmployees().editEmployee("EMP001").setPhone("12345").setSalary("0").saveExpectingErrors();
        assertEquals(form.errorFor("phone"), "Phone number must be 10 digits starting with 6, 7, 8 or 9.");
        assertEquals(form.errorFor("salary"), "Salary must be greater than zero.");
        driver.get(baseUrl() + "/employees.html");
        assertEquals(new EmployeeListPage(driver).cell("EMP001", "c-department"), "Engineering", "Nothing must be saved");
    }

    @Test(groups = "regression", description = "TC_EDT_007: Cancel leaves the employee unchanged")
    public void cancelLeavesEmployeeUnchanged() {
        EmployeeListPage list = loginAsAdmin().openEmployees().editEmployee("EMP008").setDesignation("Changed Title").cancel();
        assertEquals(list.cell("EMP008", "c-designation"), "DevOps Engineer");
    }

    @Test(groups = {"regression", "negative"}, description = "TC_EDT_008: Editing an unknown employee ID shows a not-found message")
    public void editUnknownEmployeeShowsNotFound() {
        loginAsAdmin();
        driver.get(baseUrl() + "/employee-form.html?id=EMP404");
        assertTrue(new EmployeeFormPage(driver).isNotFoundDisplayed());
    }
}
