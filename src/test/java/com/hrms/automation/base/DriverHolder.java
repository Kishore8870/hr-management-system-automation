package com.hrms.automation.base;

import org.openqa.selenium.WebDriver;

/** Thread-safe access to the current test's driver (used by listeners to take failure screenshots). */
public final class DriverHolder {
    private static final ThreadLocal<WebDriver> CURRENT = new ThreadLocal<>();
    private DriverHolder() { }
    public static void set(WebDriver driver) { CURRENT.set(driver); }
    public static WebDriver get() { return CURRENT.get(); }
    public static void clear() { CURRENT.remove(); }
}
