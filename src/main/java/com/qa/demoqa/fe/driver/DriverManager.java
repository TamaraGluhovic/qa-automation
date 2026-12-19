package com.qa.demoqa.fe.driver;

import com.qa.demoqa.config.ConfigManager;
import com.qa.demoqa.utils.FileUtils;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * Thread-safe WebDriver lifecycle manager supporting Chrome, Edge, and Firefox,
 * with headless execution and preconfigured download directory.
 */
public final class DriverManager {

    private static final Logger LOG = LoggerFactory.getLogger(DriverManager.class);
    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    private DriverManager() {
    }

    public static WebDriver getDriver() {
        WebDriver driver = DRIVER.get();
        if (driver == null) {
            throw new IllegalStateException("WebDriver has not been initialized for this thread.");
        }
        return driver;
    }

    public static boolean hasDriver() {
        return DRIVER.get() != null;
    }

    public static void initDriver() {
        String browser = ConfigManager.getBrowser();
        boolean headless = ConfigManager.isHeadless();
        Path downloadDir = FileUtils.ensureDirectoryExists(ConfigManager.getDownloadDir());

        LOG.info("Initializing WebDriver [browser={}, headless={}, downloadDir={}]",
                browser, headless, downloadDir);

        WebDriver driver;
        switch (browser) {
            case "chrome":
                driver = createChromeDriver(headless, downloadDir);
                break;
            case "edge":
                driver = createEdgeDriver(headless, downloadDir);
                break;
            case "firefox":
                driver = createFirefoxDriver(headless, downloadDir);
                break;
            default:
                throw new IllegalArgumentException(
                        "Unsupported browser: " + browser + ". Supported values: chrome, edge, firefox.");
        }

        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(ConfigManager.getPageLoadTimeoutSeconds()));
        if (!headless) {
            driver.manage().window().maximize();
        }
        DRIVER.set(driver);
    }

    public static void quitDriver() {
        WebDriver driver = DRIVER.get();
        if (driver != null) {
            try {
                LOG.info("Quitting WebDriver session.");
                driver.quit();
            } finally {
                DRIVER.remove();
            }
        }
    }

    private static WebDriver createChromeDriver(boolean headless, Path downloadDir) {
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        options.setExperimentalOption("prefs", buildChromiumDownloadPrefs(downloadDir));
        options.addArguments("--disable-notifications", "--disable-popup-blocking", "--remote-allow-origins=*");
        if (headless) {
            options.addArguments("--headless=new", "--window-size=1920,1080", "--no-sandbox", "--disable-dev-shm-usage");
        }
        return new ChromeDriver(options);
    }

    private static WebDriver createEdgeDriver(boolean headless, Path downloadDir) {
        WebDriverManager.edgedriver().setup();
        EdgeOptions options = new EdgeOptions();
        options.setExperimentalOption("prefs", buildChromiumDownloadPrefs(downloadDir));
        options.addArguments("--disable-notifications", "--disable-popup-blocking");
        if (headless) {
            options.addArguments("--headless=new", "--window-size=1920,1080", "--no-sandbox", "--disable-dev-shm-usage");
        }
        return new EdgeDriver(options);
    }

    private static WebDriver createFirefoxDriver(boolean headless, Path downloadDir) {
        WebDriverManager.firefoxdriver().setup();
        FirefoxOptions options = new FirefoxOptions();
        options.addPreference("browser.download.folderList", 2);
        options.addPreference("browser.download.dir", downloadDir.toString());
        options.addPreference("browser.helperApps.neverAsk.saveToDisk", "image/jpeg,application/octet-stream");
        options.addPreference("browser.download.manager.showWhenStarting", false);
        if (headless) {
            options.addArguments("-headless", "--width=1920", "--height=1080");
        }
        return new FirefoxDriver(options);
    }

    private static Map<String, Object> buildChromiumDownloadPrefs(Path downloadDir) {
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("download.default_directory", downloadDir.toString());
        prefs.put("download.prompt_for_download", false);
        prefs.put("download.directory_upgrade", true);
        prefs.put("safebrowsing.enabled", true);
        return prefs;
    }
}
