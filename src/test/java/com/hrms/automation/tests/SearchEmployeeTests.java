package com.hrms.automation.tests;

import com.hrms.automation.base.BaseTest;
import com.hrms.automation.pages.EmployeeListPage;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.List;

import static org.testng.Assert.*;

public class SearchEmployeeTests extends BaseTest {

    private EmployeeListPage employeeList() { return loginAsAdmin().openEmployees(); }

    @Test(groups = {"smoke", "regression"}, description = "TC_SRC_001: List shows all seeded employees before any search")
    public void listShowsAllEmployeesInitially() {
        EmployeeListPage list = employeeList();
        assertEquals(list.rowCount(), 8);
        assertEquals(list.resultCountText(), "Showing 8 of 8 employees");
    }

    @DataProvider(name = "searchTerms")
    public Object[][] searchTerms() {
        return new Object[][]{
                {"sharma", List.of("Aarav Sharma")},
                {"EMP004", List.of("Meera Iyer")},
                {"priya.nair@peopledesk.test", List.of("Priya Nair")},
                {"Accountant", List.of("Karthik Raman")},
                {"Marketing", List.of("Divya Krishnan")},
                {"engineer", List.of("Aarav Sharma", "Meera Iyer", "Anjali Verma")},
        };
    }

    @Test(groups = {"smoke", "regression"}, dataProvider = "searchTerms", description = "TC_SRC_002: Search matches name, ID, email, designation and department (data driven)")
    public void searchFindsMatchingEmployees(String term, List<String> expectedNames) {
        EmployeeListPage list = employeeList().search(term);
        assertEquals(list.employeeNames(), expectedNames, "Results for '" + term + "'");
        assertEquals(list.resultCountText(), "Showing " + expectedNames.size() + " of 8 employees");
    }

    @Test(groups = "regression", description = "TC_SRC_003: Search is case insensitive and ignores surrounding spaces")
    public void searchIgnoresCaseAndSpaces() {
        assertEquals(employeeList().search("  AARAV  ").employeeNames(), List.of("Aarav Sharma"));
    }

    @Test(groups = {"regression", "negative"}, description = "TC_SRC_004: A term with no match shows the empty state")
    public void noMatchShowsEmptyState() {
        EmployeeListPage list = employeeList().search("zzzz-no-such-person");
        assertTrue(list.isEmptyStateDisplayed());
        assertEquals(list.emptyStateText(), "No employees match your search.");
        assertEquals(list.rowCount(), 0);
        assertEquals(list.resultCountText(), "Showing 0 of 8 employees");
    }

    @Test(groups = "regression", description = "TC_SRC_005: Clear resets the search box, filter and list")
    public void clearRestoresFullList() {
        EmployeeListPage list = employeeList().search("sharma").filterByDepartment("Engineering");
        assertEquals(list.rowCount(), 1);
        list.clearFilters();
        assertEquals(list.searchBoxValue(), "");
        assertEquals(list.rowCount(), 8);
    }

    @Test(groups = "regression", description = "TC_SRC_006: Department filter lists only that department")
    public void departmentFilterWorks() {
        EmployeeListPage list = employeeList().filterByDepartment("Engineering");
        assertEquals(list.employeeNames(), List.of("Aarav Sharma", "Meera Iyer", "Anjali Verma"));
    }

    @Test(groups = "regression", description = "TC_SRC_007: Search and department filter work together")
    public void searchCombinedWithFilter() {
        EmployeeListPage list = employeeList().filterByDepartment("Engineering").search("qa");
        assertEquals(list.employeeNames(), List.of("Meera Iyer"));
        list.search("accountant");
        assertEquals(list.rowCount(), 0, "Accountant is in Finance, not Engineering");
    }

    @Test(groups = "regression", description = "TC_SRC_008: The Search button applies the typed term")
    public void searchButtonWorks() {
        assertEquals(employeeList().search("rohan").clickSearchButton().employeeNames(), List.of("Rohan Mehta"));
    }

    @Test(groups = {"regression", "negative"}, description = "TC_SRC_009: Special characters in the search box are treated as plain text")
    public void specialCharactersDoNotBreakSearch() {
        EmployeeListPage list = employeeList().search("<script>alert(1)</script>");
        assertEquals(list.rowCount(), 0);
        assertTrue(list.isEmptyStateDisplayed());
    }

    @Test(groups = "regression", description = "TC_SRC_010: A newly added employee can be found by search")
    public void newEmployeeIsSearchable() {
        EmployeeListPage list = employeeList().openAddEmployee()
                .fill(com.hrms.automation.utils.TestDataFactory.validEmployee().name("Qwerty Zimmerman")).saveExpectingSuccess();
        assertEquals(list.search("zimmerman").employeeNames(), List.of("Qwerty Zimmerman"));
    }
}
