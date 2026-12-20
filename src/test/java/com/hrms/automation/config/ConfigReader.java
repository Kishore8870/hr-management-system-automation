package com.hrms.automation.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Properties;

/** Reads config.properties; a -Dkey=value system property always wins over the file. */
public final class ConfigReader {
    private static final Properties FILE = new Properties();

    static {
        try (InputStream in = ConfigReader.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in != null) FILE.load(in);
        } catch (IOException e) {
            throw new UncheckedIOException("Unable to read config.properties", e);
        }
    }

    private ConfigReader() { }

    public static String get(String key) {
        String override = System.getProperty(key);
        return (override != null ? override : FILE.getProperty(key, "")).trim();
    }

    public static int getInt(String key, int fallback) {
        try { return Integer.parseInt(get(key)); } catch (NumberFormatException e) { return fallback; }
    }

    public static boolean getBoolean(String key) { return Boolean.parseBoolean(get(key)); }
}
