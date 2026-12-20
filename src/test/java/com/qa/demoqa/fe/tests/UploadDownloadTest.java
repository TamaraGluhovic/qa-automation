package com.qa.demoqa.fe.tests;

import com.qa.demoqa.config.ConfigManager;
import com.qa.demoqa.fe.base.BaseFeTest;
import com.qa.demoqa.fe.pages.UploadDownloadPage;
import com.qa.demoqa.utils.FileUtils;
import com.qa.demoqa.utils.TestDataFactory;
import org.testng.annotations.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Frontend UI tests for DemoQA Upload and Download ({@code /upload-download}).
 */
public class UploadDownloadTest extends BaseFeTest {

    private static final String EXPECTED_DOWNLOAD_FILE = "sampleFile.jpeg";

    @Test(groups = {"fe", "positive"}, description = "Verify a valid file can be uploaded and its name is displayed.")
    public void shouldUploadValidFileSuccessfully() {
        Path tempFile = FileUtils.createTempTextFile(
                "demoqa_upload_" + TestDataFactory.uniqueSuffix(),
                ".txt",
                "QA Automation Assignment - file upload test payload");
        String expectedFileName = tempFile.getFileName().toString();

        try {
            UploadDownloadPage page = new UploadDownloadPage(getDriver())
                    .open()
                    .upload(tempFile);

            assertThat(page.isUploadedFilePathDisplayed())
                    .as("Uploaded file path confirmation should be visible")
                    .isTrue();
            assertThat(page.getUploadedFilePathText())
                    .as("Displayed path should contain the uploaded file name")
                    .endsWith(expectedFileName);
        } finally {
            FileUtils.deleteQuietly(tempFile);
        }
    }

    @Test(groups = {"fe", "positive"}, description = "Verify sample file downloads completely and is a valid non-empty JPEG.")
    public void shouldDownloadFileSuccessfully() throws IOException {
        Path downloadDir = ConfigManager.getDownloadDir();
        FileUtils.cleanDirectory(downloadDir);

        Path downloadedFile = null;
        try {
            UploadDownloadPage page = new UploadDownloadPage(getDriver())
                    .open()
                    .clickDownload();

            downloadedFile = page.waitForDownloadedFile(downloadDir, EXPECTED_DOWNLOAD_FILE);

            assertThat(downloadedFile)
                    .as("Downloaded file should exist")
                    .exists()
                    .isRegularFile();
            assertThat(Files.size(downloadedFile))
                    .as("Downloaded file should not be empty")
                    .isGreaterThan(0L);
            assertThat(FileUtils.isValidJpegHeader(downloadedFile))
                    .as("Downloaded file should have a valid JPEG header")
                    .isTrue();
        } finally {
            FileUtils.deleteQuietly(downloadedFile);
        }
    }
}
