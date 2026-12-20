package com.hrms.automation.tests;

import com.hrms.automation.base.BaseTest;
import com.hrms.automation.model.Employee;
import com.hrms.automation.pages.EmployeeFormPage;
import com.hrms.automation.pages.EmployeeListPage;
import com.hrms.automation.pages.EmployeeViewPage;
import com.hrms.automation.utils.TestDataFactory;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class AddEmployeeTests extends BaseTest {

    @Test(groups = {"smoke", "regression"}, description = "TC_ADD_001: A valid employee can be added and appears in the list")
    public void addValidEmployee() {
        Employee e = TestDataFactory.validEmployee().name("Nisha Patel").department("Finance").designation("Financial Analyst");
        EmployeeListPage list = loginAsAdmin().openAddEmployee().fill(e).saveExpectingSuccess();
        assertEquals(list.toastMessage(), "Employee Nisha Patel (EMP009) added successfully.");
        assertEquals(list.rowCount(), 9);
        assertTrue(list.hasEmployee("EMP009"));
        assertEquals(list.cell("EMP009", "c-department"), "Finance");
        assertEquals(list.cell("EMP009", "c-email"), e.email);
    }

    @DataProvider(name = "validEmployees")
    public Object[][] validEmployees() {
        return new Object[][]{
                {TestDataFactory.validEmployee().name("Isha Reddy").department("Sales").designation("Sales Executive").status("Active")},
                {TestDataFactory.validEmployee().name("Vikram Singh").department("Operations").designation("Logistics Coordinator").status("On Leave")},
                {TestDataFactory.validEmployee().name("Lakshmi Menon").department("Human Resources").designation("Recruiter").status("Active")},
        };
    }

    @Test(groups = "regression", dataProvider = "validEmployees", description = "TC_ADD_002: Employees across departments and statuses are saved correctly (data driven)")
    public void addEmployeesAcrossDepartments(Employee e) {
        EmployeeListPage list = loginAsAdmin().openAddEmployee().fill(e).saveExpectingSuccess();
        assertEquals(list.cell("EMP009", "c-department"), e.department);
        assertEquals(list.cell("EMP009", "c-status"), e.status);
        assertTrue(list.employeeNames().contains(e.name));
    }

    @Test(groups = "regression", description = "TC_ADD_003: Employee IDs continue the sequence (EMP009, EMP010)")
    public void employeeIdsAreSequential() {
        EmployeeListPage list = loginAsAdmin().openAddEmployee().fill(TestDataFactory.validEmployee()).saveExpectingSuccess();
        list = list.openAddEmployee().fill(TestDataFactory.validEmployee()).saveExpectingSuccess();
        assertTrue(list.employeeIds().containsAll(java.util.List.of("EMP009", "EMP010")));
        assertEquals(list.rowCount(), 10);
    }

    @Test(groups = "regression", description = "TC_ADD_004: A new employee is persisted after a page refresh and can be viewed")
    public void newEmployeeIsPersisted() {
        Employee e = TestDataFactory.validEmployee().name("Arjun Das").designation("Backend Developer").salary("1250000");
        EmployeeListPage list = loginAsAdmin().openAddEmployee().fill(e).saveExpectingSuccess();
        driver.navigate().refresh();
        list = new EmployeeListPage(driver);
        assertTrue(list.hasEmployee("EMP009"));
        EmployeeViewPage view = list.viewEmployee("EMP009");
        assertEquals(view.detail("name"), "Arjun Das");
        assertEquals(view.detail("salary"), "\u20B912,50,000");
    }

    @Test(groups = "regression", description = "TC_ADD_005: Cancel returns to the list without saving anything")
    public void cancelDoesNotSave() {
        EmployeeListPage list = loginAsAdmin().openAddEmployee().fill(TestDataFactory.validEmployee()).cancel();
        assertEquals(list.rowCount(), 8);
    }

    @Test(groups = "regression", description = "TC_ADD_006: The empty Add form has the expected defaults")
    public void addFormDefaults() {
        EmployeeFormPage form = loginAsAdmin().openAddEmployee();
        assertEquals(form.title(), "Add employee");
        assertEquals(form.fieldValue("status"), "Active");
        assertEquals(form.fieldValue("department"), "");
        assertTrue(form.allErrors().isEmpty(), "No validation messages before the first submit");
    }

    @Test(groups = "regression", description = "TC_ADD_007: Leading, trailing and repeated spaces in the name are cleaned up")
    public void nameWhitespaceIsNormalised() {
        EmployeeListPage list = loginAsAdmin().openAddEmployee().fill(TestDataFactory.validEmployee().name("   Ravi    Kumar  ")).saveExpectingSuccess();
        assertEquals(list.employeeNames().get(8), "Ravi Kumar", "Stored name must have single spaces and no padding");
        assertTrue(list.employeeNames().contains("Ravi Kumar"));
    }

    @DataProvider(name = "boundaryValues")
    public Object[][] boundaryValues() {
        return new Object[][]{
                {"name has the minimum 2 characters", TestDataFactory.validEmployee().name("Al")},
                {"name has the maximum 50 characters", TestDataFactory.validEmployee().name("A".repeat(50))},
                {"name with apostrophe, hyphen and dot", TestDataFactory.validEmployee().name("D'Souza-Rao Jr.")},
                {"salary is the minimum (1)", TestDataFactory.validEmployee().salary("1")},
                {"salary is the maximum (10000000)", TestDataFactory.validEmployee().salary("10000000")},
                {"phone starts with 6", TestDataFactory.validEmployee().phone("6000000001")},
                {"phone starts with 9", TestDataFactory.validEmployee().phone("9999999999")},
                {"join date is the earliest allowed (1990-01-01)", TestDataFactory.validEmployee().joinDate("1990-01-01")},
        };
    }

    @Test(groups = "regression", dataProvider = "boundaryValues", description = "TC_ADD_008: Boundary values that must be accepted (data driven)")
    public void boundaryValuesAreAccepted(String scenario, Employee e) {
        EmployeeListPage list = loginAsAdmin().openAddEmployee().fill(e).saveExpectingSuccess();
        assertTrue(list.hasEmployee("EMP009"), "Employee must be saved when " + scenario);
    }
}
