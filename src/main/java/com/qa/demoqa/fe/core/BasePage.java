package com.qa.demoqa.fe.core;

import com.qa.demoqa.config.ConfigManager;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.List;

/**
 * Base Page Object providing reusable, explicit-wait Selenium wrapper methods.
 * Eliminates raw driver calls and sleeps in concrete page objects.
 */
public abstract class BasePage {

    protected final Logger log = LoggerFactory.getLogger(getClass());
    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(ConfigManager.getExplicitWaitSeconds()));
    }

    protected void navigateTo(String url) {
        log.info("Navigating to {}", url);
        driver.get(url);
        removeAdBanners();
    }

    protected WebElement waitForVisibility(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected WebElement waitForClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    protected boolean waitForInvisibility(By locator) {
        try {
            return wait.until(ExpectedConditions.invisibilityOfElementLocated(locator));
        } catch (TimeoutException e) {
            return false;
        }
    }

    protected WebElement waitForPresence(By locator) {
        return wait.until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    protected List<WebElement> findElements(By locator) {
        return driver.findElements(locator);
    }

    protected void click(By locator) {
        log.debug("Clicking element: {}", locator);
        WebElement element = waitForClickable(locator);
        scrollIntoView(element);
        try {
            element.click();
        } catch (ElementClickInterceptedException e) {
            log.warn("Click intercepted on {}, falling back to JS click.", locator);
            jsClick(element);
        }
    }

    protected void jsClick(WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
    }

    protected void type(By locator, String text) {
        log.debug("Typing '{}' into element: {}", text, locator);
        WebElement element = waitForVisibility(locator);
        scrollIntoView(element);
        element.clear();
        element.sendKeys(text);
    }

    protected void uploadFile(By inputLocator, String absolutePath) {
        log.info("Uploading file '{}' via {}", absolutePath, inputLocator);
        WebElement input = waitForPresence(inputLocator);
        input.sendKeys(absolutePath);
    }

    protected String getText(By locator) {
        return waitForVisibility(locator).getText().trim();
    }

    protected String getAttribute(By locator, String attributeName) {
        return waitForPresence(locator).getAttribute(attributeName);
    }

    protected boolean isDisplayed(By locator) {
        try {
            return driver.findElement(locator).isDisplayed();
        } catch (NoSuchElementException e) {
            return false;
        }
    }

    protected void scrollIntoView(WebElement element) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block: 'center', inline: 'nearest'});", element);
    }

    /**
     * Checks HTML5 constraint validation state using the DOM {@code checkValidity()} API.
     */
    protected boolean isFieldValid(By locator) {
        WebElement element = waitForPresence(locator);
        Boolean valid = (Boolean) ((JavascriptExecutor) driver)
                .executeScript("return arguments[0].checkValidity();", element);
        return Boolean.TRUE.equals(valid);
    }

    /**
     * Removes DemoQA's floating footer/ad overlays that can intercept Selenium clicks.
     */
    protected void removeAdBanners() {
        try {
            ((JavascriptExecutor) driver).executeScript(
                    "document.querySelectorAll('#fixedban, footer, iframe[id^=\"google_ads\"]').forEach(el => el.remove());");
        } catch (Exception ignored) {
            // Non-critical DOM cleanup
        }
    }
}
