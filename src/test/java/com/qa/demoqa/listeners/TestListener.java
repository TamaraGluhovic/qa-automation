package com.qa.demoqa.listeners;

import com.qa.demoqa.config.ConfigManager;
import com.qa.demoqa.fe.driver.DriverManager;
import com.qa.demoqa.utils.FileUtils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * TestNG listener providing structured execution logging and automatic
 * screenshot capture when a Frontend (UI) test fails.
 */
public class TestListener implements ITestListener {

    private static final Logger LOG = LoggerFactory.getLogger(TestListener.class);
    private static final DateTimeFormatter TS_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    @Override
    public void onTestStart(ITestResult result) {
        LOG.info("=== START: {}.{} ===",
                result.getTestClass().getRealClass().getSimpleName(),
                result.getMethod().getMethodName());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        LOG.info("=== PASS: {}.{} ({} ms) ===",
                result.getTestClass().getRealClass().getSimpleName(),
                result.getMethod().getMethodName(),
                result.getEndMillis() - result.getStartMillis());
    }

    @Override
    public void onTestFailure(ITestResult result) {
        LOG.error("=== FAIL: {}.{} - {} ===",
                result.getTestClass().getRealClass().getSimpleName(),
                result.getMethod().getMethodName(),
                result.getThrowable() != null ? result.getThrowable().getMessage() : "Unknown error");
        captureScreenshotIfBrowserActive(result.getMethod().getMethodName());
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        LOG.warn("=== SKIP: {}.{} ===",
                result.getTestClass().getRealClass().getSimpleName(),
                result.getMethod().getMethodName());
    }

    private void captureScreenshotIfBrowserActive(String testName) {
        if (!DriverManager.hasDriver()) {
            return;
        }
        try {
            byte[] screenshot = ((TakesScreenshot) DriverManager.getDriver()).getScreenshotAs(OutputType.BYTES);
            Path dir = FileUtils.ensureDirectoryExists(ConfigManager.getScreenshotDir());
            String fileName = testName + "_" + LocalDateTime.now().format(TS_FORMAT) + ".png";
            Path target = dir.resolve(fileName);
            Files.write(target, screenshot);
            LOG.info("Saved failure screenshot to {}", target);
        } catch (IOException | RuntimeException e) {
            LOG.warn("Could not capture failure screenshot: {}", e.getMessage());
        }
    }
}
