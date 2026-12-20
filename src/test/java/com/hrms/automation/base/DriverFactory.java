package com.hrms.automation.base;

import com.hrms.automation.config.ConfigReader;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import java.util.Arrays;
import java.util.Map;

/** Creates a WebDriver for the browser named in config.properties (chrome, firefox or edge). */
public final class DriverFactory {
    static {
        // Selenium logs a harmless "CDP version" warning on every start when the browser is newer than the Selenium release.
        java.util.logging.Logger.getLogger("org.openqa.selenium").setLevel(java.util.logging.Level.SEVERE);
    }

    private DriverFactory() { }

    public static WebDriver create() {
        String browser = ConfigReader.get("browser").toLowerCase();
        boolean headless = ConfigReader.getBoolean("headless");
        WebDriver driver = switch (browser) {
            case "chrome" -> new ChromeDriver(chromeOptions(headless));
            case "firefox" -> new FirefoxDriver(firefoxOptions(headless));
            case "edge" -> new EdgeDriver(edgeOptions(headless));
            default -> throw new IllegalArgumentException("Unsupported browser '" + browser + "'. Use chrome, firefox or edge.");
        };
        driver.manage().window().setSize(new Dimension(ConfigReader.getInt("window.width", 1366), ConfigReader.getInt("window.height", 900)));
        return driver;
    }

    private static ChromeOptions chromeOptions(boolean headless) {
        ChromeOptions o = new ChromeOptions();
        if (headless) o.addArguments("--headless=new");
        o.addArguments("--window-size=" + ConfigReader.get("window.width") + "," + ConfigReader.get("window.height"), "--disable-dev-shm-usage");
        o.setExperimentalOption("prefs", Map.of("credentials_enable_service", false, "profile.password_manager_enabled", false));
        Arrays.stream(ConfigReader.get("chrome.args").split(",")).map(String::trim).filter(s -> !s.isEmpty()).forEach(o::addArguments);
        if (!ConfigReader.get("chrome.binary").isEmpty()) o.setBinary(ConfigReader.get("chrome.binary"));
        return o;
    }

    private static EdgeOptions edgeOptions(boolean headless) {
        EdgeOptions o = new EdgeOptions();
        if (headless) o.addArguments("--headless=new");
        return o;
    }

    private static FirefoxOptions firefoxOptions(boolean headless) {
        FirefoxOptions o = new FirefoxOptions();
        if (headless) o.addArguments("-headless");
        return o;
    }
}
