package com.hrms.automation.utils;

import com.hrms.automation.model.Employee;

import java.util.concurrent.atomic.AtomicInteger;

public final class TestDataFactory {
    private static final AtomicInteger COUNTER = new AtomicInteger(1);
    private TestDataFactory() { }

    /** A valid, unique employee (unique email and phone) that passes every form validation rule. */
    public static Employee validEmployee() {
        int n = COUNTER.getAndIncrement();
        return new Employee().name("Test Employee").email("test.employee" + n + "@peopledesk.test")
                .phone(String.format("9%09d", 100000 + n)).department("Engineering").designation("QA Analyst")
                .salary("500000").joinDate("2024-01-15").status("Active");
    }
}
