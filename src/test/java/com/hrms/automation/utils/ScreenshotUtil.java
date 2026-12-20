package com.hrms.automation.utils;

import com.hrms.automation.config.ConfigReader;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class ScreenshotUtil {
    private ScreenshotUtil() { }

    /** Saves a PNG of the current browser viewport and returns its path. */
    public static Path capture(WebDriver driver, String name) throws IOException {
        Path dir = Path.of(ConfigReader.get("screenshot.dir"));
        Files.createDirectories(dir);
        String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS"));
        Path file = dir.resolve(name.replaceAll("[^A-Za-z0-9_.-]", "_") + "_" + stamp + ".png");
        Files.write(file, ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES));
        return file;
    }
}
