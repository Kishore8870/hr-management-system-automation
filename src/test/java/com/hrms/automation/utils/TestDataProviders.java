package com.hrms.automation.utils;

import org.testng.annotations.DataProvider;

public final class TestDataProviders {
    private TestDataProviders() { }

    @DataProvider(name = "invalidLogins")
    public static Object[][] invalidLogins() { return CsvReader.read("testdata/invalid-logins.csv"); }

    /** Columns: caseId; name; email; phone; department; designation; salary; joinDate; errorField; expectedError (semicolon separated). */
    @DataProvider(name = "invalidEmployees")
    public static Object[][] invalidEmployees() { return CsvReader.read("testdata/invalid-employees.csv", ";"); }
}
