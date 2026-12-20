package com.hrms.automation.tests;

import com.hrms.automation.base.BaseTest;
import com.hrms.automation.pages.DashboardPage;
import com.hrms.automation.pages.EmployeeFormPage;
import com.hrms.automation.pages.EmployeeListPage;
import com.hrms.automation.utils.TestDataFactory;
import org.testng.annotations.Test;

import java.util.List;

import static org.testng.Assert.*;

public class DashboardTests extends BaseTest {

    @Test(groups = {"smoke", "regression"}, description = "TC_DSH_001: Summary cards show the correct figures for the seeded data")
    public void summaryCardsShowSeedFigures() {
        DashboardPage d = loginAsAdmin();
        assertEquals(d.totalEmployees(), 8, "Total employees");
        assertEquals(d.activeEmployees(), 7, "Active employees (one is On Leave)");
        assertEquals(d.departmentCount(), 6, "Departments with employees");
        assertEquals(d.monthlyPayroll(), "\u20B94,41,667", "Monthly payroll = total annual salary / 12");
    }

    @Test(groups = "regression", description = "TC_DSH_002: Department breakdown lists the largest department first")
    public void departmentBreakdownIsSortedByHeadcount() {
        DashboardPage d = loginAsAdmin();
        assertEquals(d.departmentOrder().get(0), "Engineering");
        assertEquals(d.headcountFor("Engineering"), 3);
        assertEquals(d.headcountFor("Finance"), 1);
    }

    @Test(groups = "regression", description = "TC_DSH_003: Recent hires shows the five newest joiners, newest first")
    public void recentHiresAreNewestFirst() {
        List<String> names = loginAsAdmin().recentHireNames();
        assertEquals(names, List.of("Divya Krishnan", "Meera Iyer", "Aarav Sharma", "Anjali Verma", "Priya Nair"));
    }

    @Test(groups = "regression", description = "TC_DSH_004: Sidebar links open the Employees and Add employee pages")
    public void sidebarNavigationWorks() {
        DashboardPage d = loginAsAdmin();
        EmployeeListPage list = d.openEmployees();
        assertEquals(list.rowCount(), 8);
        EmployeeFormPage form = list.openAddEmployee();
        assertEquals(form.title(), "Add employee");
        assertTrue(form.openDashboard().isLoaded());
    }

    @Test(groups = "regression", description = "TC_DSH_005: The Add employee button on the dashboard opens an empty form")
    public void addEmployeeButtonOpensForm() {
        EmployeeFormPage form = loginAsAdmin().clickAddEmployee();
        assertEquals(form.title(), "Add employee");
        assertEquals(form.fieldValue("name"), "");
    }

    @Test(groups = "regression", description = "TC_DSH_006: Dashboard figures update after a new employee is added")
    public void dashboardReflectsNewEmployee() {
        DashboardPage start = loginAsAdmin();
        EmployeeListPage list = start.clickAddEmployee().fill(TestDataFactory.validEmployee().name("Zara Khan").department("Marketing")).saveExpectingSuccess();
        DashboardPage d = list.openDashboard();
        assertEquals(d.totalEmployees(), 9);
        assertEquals(d.activeEmployees(), 8);
        assertEquals(d.recentHireNames().get(0), "Zara Khan", "Join date 2024-01-15 is newer than every seeded hire");
        assertEquals(d.headcountFor("Marketing"), 2);
    }
}
