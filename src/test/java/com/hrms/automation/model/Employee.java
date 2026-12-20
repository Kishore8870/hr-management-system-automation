package com.hrms.automation.model;

/** Test-data holder for the Add / Edit employee form. All values are Strings, exactly as typed by a user. */
public class Employee {
    public String name = "", email = "", phone = "", department = "", designation = "", salary = "", joinDate = "", status = "Active";

    public Employee name(String v) { name = v; return this; }
    public Employee email(String v) { email = v; return this; }
    public Employee phone(String v) { phone = v; return this; }
    public Employee department(String v) { department = v; return this; }
    public Employee designation(String v) { designation = v; return this; }
    public Employee salary(String v) { salary = v; return this; }
    public Employee joinDate(String v) { joinDate = v; return this; }
    public Employee status(String v) { status = v; return this; }

    @Override public String toString() { return name + " <" + email + ">"; }
}
