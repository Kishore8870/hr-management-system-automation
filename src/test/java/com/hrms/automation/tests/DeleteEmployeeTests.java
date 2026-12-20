package com.hrms.automation.tests;

import com.hrms.automation.base.BaseTest;
import com.hrms.automation.pages.EmployeeListPage;
import com.hrms.automation.pages.EmployeeViewPage;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class DeleteEmployeeTests extends BaseTest {

    @Test(groups = {"smoke", "regression"}, description = "TC_DEL_001: Confirming the dialog deletes the employee")
    public void deleteWithConfirmation() {
        EmployeeListPage list = loginAsAdmin().openEmployees().clickDelete("EMP003");
        assertEquals(list.deleteDialogText(), "Delete Karthik Raman (EMP003)? This cannot be undone.");
        list.confirmDelete();
        assertFalse(list.hasEmployee("EMP003"));
        assertEquals(list.rowCount(), 7);
        assertEquals(list.resultCountText(), "Showing 7 of 7 employees");
        assertEquals(list.toastMessage(), "Employee Karthik Raman (EMP003) deleted.");
    }

    @Test(groups = "regression", description = "TC_DEL_002: Cancelling the dialog keeps the employee")
    public void cancelKeepsEmployee() {
        EmployeeListPage list = loginAsAdmin().openEmployees().clickDelete("EMP005").cancelDelete();
        assertTrue(list.hasEmployee("EMP005"));
        assertEquals(list.rowCount(), 8);
    }

    @Test(groups = "regression", description = "TC_DEL_003: Deletion is permanent after a page refresh")
    public void deletionPersistsAfterRefresh() {
        loginAsAdmin().openEmployees().clickDelete("EMP006").confirmDelete();
        driver.navigate().refresh();
        EmployeeListPage list = new EmployeeListPage(driver);
        assertFalse(list.hasEmployee("EMP006"));
        assertEquals(list.rowCount(), 7);
    }

    @Test(groups = "regression", description = "TC_DEL_004: A deleted employee's view page shows not found")
    public void deletedEmployeeCannotBeViewed() {
        loginAsAdmin().openEmployees().clickDelete("EMP007").confirmDelete();
        driver.get(baseUrl() + "/employee-view.html?id=EMP007");
        assertTrue(new EmployeeViewPage(driver).isNotFoundDisplayed());
    }

    @Test(groups = "regression", description = "TC_DEL_005: Dashboard totals drop after a deletion")
    public void dashboardReflectsDeletion() {
        EmployeeListPage list = loginAsAdmin().openEmployees().clickDelete("EMP001").confirmDelete();
        var dashboard = list.openDashboard();
        assertEquals(dashboard.totalEmployees(), 7);
        assertEquals(dashboard.headcountFor("Engineering"), 2);
    }

    @Test(groups = "regression", description = "TC_DEL_006: Escape key closes the dialog without deleting")
    public void escapeClosesDialog() {
        EmployeeListPage list = loginAsAdmin().openEmployees().clickDelete("EMP002");
        list.closeDeleteDialogWithEscape();
        assertFalse(list.isDeleteDialogDisplayed());
        assertEquals(list.rowCount(), 8);
    }

    @Test(groups = "regression", description = "TC_DEL_007: An employee ID is never reused after its employee is deleted")
    public void deleteThenAddKeepsIdsConsistent() {
        EmployeeListPage list = loginAsAdmin().openEmployees().clickDelete("EMP008").confirmDelete();
        var form = list.openAddEmployee().fill(com.hrms.automation.utils.TestDataFactory.validEmployee());
        list = form.saveExpectingSuccess();
        assertEquals(list.rowCount(), 8);
        assertFalse(list.hasEmployee("EMP008"), "EMP008 belonged to a deleted employee and must not be reissued");
        assertTrue(list.hasEmployee("EMP009"), "The new employee receives the next unused ID");
    }
}
