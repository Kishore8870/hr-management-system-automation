package com.hrms.automation.demo;

import com.hrms.automation.base.BaseTest;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;

/**
 * INTENTIONALLY FAILING test. It is NOT part of testng.xml. Run it with testng-failure-demo.xml
 * to see the failure screenshot and the failed row in the execution report.
 */
public class FailureDemoTest extends BaseTest {
    @Test(description = "DEMO_001: Intentional failure - expects the wrong dashboard total to show the screenshot-on-failure feature")
    public void intentionalFailureCapturesScreenshot() {
        assertEquals(loginAsAdmin().totalEmployees(), 99, "Deliberately wrong expected value (the real total is 8)");
    }
}
