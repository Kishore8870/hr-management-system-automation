package com.hrms.automation.tests;

import com.hrms.automation.base.BaseTest;
import com.hrms.automation.model.Employee;
import com.hrms.automation.pages.EmployeeFormPage;
import com.hrms.automation.pages.EmployeeListPage;
import com.hrms.automation.utils.TestDataFactory;
import com.hrms.automation.utils.TestDataProviders;
import org.testng.annotations.Test;

import java.util.Map;

import static org.testng.Assert.*;

public class FormValidationTests extends BaseTest {

    @Test(groups = {"regression", "negative"}, dataProvider = "invalidEmployees", dataProviderClass = TestDataProviders.class,
            description = "TC_VAL_001: Invalid employee data is rejected with a specific message (data driven)")
    public void invalidDataIsRejected(String caseId, String name, String email, String phone, String department,
                                      String designation, String salary, String joinDate, String errorField, String expectedError) {
        Employee e = new Employee().name(name).email(email).phone(phone).department(department)
                .designation(designation).salary(salary).joinDate(joinDate);
        EmployeeFormPage form = loginAsAdmin().openAddEmployee().fill(e).saveExpectingErrors();
        Map<String, String> errors = form.allErrors();
        assertEquals(errors.get(errorField), expectedError, "Message for case " + caseId);
        assertEquals(errors.size(), 1, "Only the field under test should be flagged for case " + caseId + ": " + errors);
        assertTrue(form.currentUrl().contains("employee-form.html"), "Form must stay open for case " + caseId);
    }

    @Test(groups = {"smoke", "regression", "negative"}, description = "TC_VAL_002: Submitting an empty form flags every required field")
    public void emptyFormFlagsAllRequiredFields() {
        Map<String, String> errors = loginAsAdmin().openAddEmployee().saveExpectingErrors().allErrors();
        assertEquals(errors.size(), 7, "Errors: " + errors);
        assertEquals(errors.get("name"), "Full name is required.");
        assertEquals(errors.get("email"), "Email address is required.");
        assertEquals(errors.get("phone"), "Phone number is required.");
        assertEquals(errors.get("department"), "Select a department.");
        assertEquals(errors.get("designation"), "Designation is required.");
        assertEquals(errors.get("salary"), "Salary is required.");
        assertEquals(errors.get("joinDate"), "Join date is required.");
    }

    @Test(groups = {"regression", "negative"}, description = "TC_VAL_003: Whitespace-only values count as empty")
    public void whitespaceOnlyValuesAreTreatedAsEmpty() {
        EmployeeFormPage form = loginAsAdmin().openAddEmployee().setName("     ").setDesignation("   ").saveExpectingErrors();
        assertEquals(form.errorFor("name"), "Full name is required.");
        assertEquals(form.errorFor("designation"), "Designation is required.");
    }

    @Test(groups = "regression", description = "TC_VAL_004: A field's error disappears as soon as the user edits it")
    public void errorClearsWhenUserTypes() {
        EmployeeFormPage form = loginAsAdmin().openAddEmployee().saveExpectingErrors();
        assertFalse(form.errorFor("name").isEmpty());
        form.setName("Anita");
        assertEquals(form.errorFor("name"), "");
        assertFalse(form.errorFor("email").isEmpty(), "Other errors stay until those fields are corrected");
    }

    @Test(groups = {"regression", "negative"}, description = "TC_VAL_005: A rejected form does not create an employee")
    public void invalidSubmissionSavesNothing() {
        EmployeeFormPage form = loginAsAdmin().openAddEmployee().fill(TestDataFactory.validEmployee().phone("123")).saveExpectingErrors();
        assertFalse(form.errorFor("phone").isEmpty());
        driver.get(baseUrl() + "/employees.html");
        assertEquals(new EmployeeListPage(driver).rowCount(), 8);
    }

    @Test(groups = "regression", description = "TC_VAL_006: After correcting the errors the same form saves successfully")
    public void correctedFormSaves() {
        Employee e = TestDataFactory.validEmployee().salary("abc");
        EmployeeFormPage form = loginAsAdmin().openAddEmployee().fill(e).saveExpectingErrors();
        assertEquals(form.errorFor("salary"), "Salary must be a whole number.");
        EmployeeListPage list = form.setSalary("600000").saveExpectingSuccess();
        assertTrue(list.hasEmployee("EMP009"));
    }
}
