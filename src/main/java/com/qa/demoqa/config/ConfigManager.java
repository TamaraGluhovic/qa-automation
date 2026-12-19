package com.qa.demoqa.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/**
 * Centralized configuration loader.
 * Values are loaded from {@code config.properties} and can be overridden
 * at runtime via JVM system properties (e.g. {@code -Dbrowser=edge -Dheadless=true}).
 */
public final class ConfigManager {

    private static final String CONFIG_FILE = "config.properties";
    private static final Properties PROPERTIES = loadProperties();

    private ConfigManager() {
    }

    private static Properties loadProperties() {
        Properties props = new Properties();
        try (InputStream is = ConfigManager.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (is == null) {
                throw new IllegalStateException("Could not find " + CONFIG_FILE + " on the classpath.");
            }
            props.load(is);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load " + CONFIG_FILE, e);
        }
        return props;
    }

    public static String get(String key) {
        String sysValue = System.getProperty(key);
        if (sysValue != null && !sysValue.trim().isEmpty()) {
            return sysValue.trim();
        }
        String value = PROPERTIES.getProperty(key);
        if (value == null) {
            throw new IllegalArgumentException("Missing configuration key: " + key);
        }
        return value.trim();
    }

    public static int getInt(String key) {
        return Integer.parseInt(get(key));
    }

    public static boolean getBoolean(String key) {
        return Boolean.parseBoolean(get(key));
    }

    public static String getBaseUrl() {
        return get("base.url");
    }

    public static String getApiBaseUrl() {
        return get("api.base.url");
    }

    public static String getWebTablesUrl() {
        return getBaseUrl() + get("webtables.path");
    }

    public static String getUploadDownloadUrl() {
        return getBaseUrl() + get("upload.download.path");
    }

    public static String getBrowser() {
        return get("browser").toLowerCase();
    }

    public static boolean isHeadless() {
        return getBoolean("headless");
    }

    public static int getExplicitWaitSeconds() {
        return getInt("explicit.wait.seconds");
    }

    public static int getPageLoadTimeoutSeconds() {
        return getInt("page.load.timeout.seconds");
    }

    public static int getDownloadTimeoutSeconds() {
        return getInt("download.timeout.seconds");
    }

    public static Path getDownloadDir() {
        return Paths.get(get("download.dir")).toAbsolutePath();
    }

    public static Path getScreenshotDir() {
        return Paths.get(get("screenshot.dir")).toAbsolutePath();
    }
}
