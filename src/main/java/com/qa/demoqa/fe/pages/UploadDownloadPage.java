package com.qa.demoqa.fe.pages;

import com.qa.demoqa.config.ConfigManager;
import com.qa.demoqa.fe.core.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Page Object for DemoQA Upload and Download ({@code /upload-download}).
 */
public class UploadDownloadPage extends BasePage {

    private static final By UPLOAD_INPUT = By.id("uploadFile");
    private static final By UPLOADED_FILE_PATH = By.id("uploadedFilePath");
    private static final By DOWNLOAD_BUTTON = By.id("downloadButton");

    public UploadDownloadPage(WebDriver driver) {
        super(driver);
    }

    public UploadDownloadPage open() {
        navigateTo(ConfigManager.getUploadDownloadUrl());
        waitForVisibility(DOWNLOAD_BUTTON);
        return this;
    }

    public UploadDownloadPage upload(Path filePath) {
        uploadFile(UPLOAD_INPUT, filePath.toAbsolutePath().toString());
        return this;
    }

    public String getUploadedFilePathText() {
        return getText(UPLOADED_FILE_PATH);
    }

    public boolean isUploadedFilePathDisplayed() {
        return isDisplayed(UPLOADED_FILE_PATH);
    }

    public UploadDownloadPage clickDownload() {
        click(DOWNLOAD_BUTTON);
        return this;
    }

    /**
     * Waits until a completed file (not ending in {@code .crdownload}, {@code .tmp}, or {@code .part})
     * matching the expected filename appears in {@code downloadDir}.
     */
    public Path waitForDownloadedFile(Path downloadDir, String expectedFileName) {
        WebDriverWait downloadWait = new WebDriverWait(
                driver, Duration.ofSeconds(ConfigManager.getDownloadTimeoutSeconds()));
        return downloadWait.until(d -> findCompletedFile(downloadDir, expectedFileName).orElse(null));
    }

    private Optional<Path> findCompletedFile(Path downloadDir, String expectedFileName) {
        try (Stream<Path> files = Files.list(downloadDir)) {
            return files
                    .filter(Files::isRegularFile)
                    .filter(p -> {
                        String name = p.getFileName().toString();
                        return name.equals(expectedFileName)
                                && !name.endsWith(".crdownload")
                                && !name.endsWith(".tmp")
                                && !name.endsWith(".part");
                    })
                    .filter(p -> {
                        try {
                            return Files.size(p) > 0;
                        } catch (IOException e) {
                            return false;
                        }
                    })
                    .findFirst();
        } catch (IOException e) {
            return Optional.empty();
        }
    }
}
