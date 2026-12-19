package com.qa.demoqa.utils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Stream;

/**
 * File helper utilities for upload/download tests and cleanup.
 */
public final class FileUtils {

    private FileUtils() {
    }

    public static Path ensureDirectoryExists(Path dir) {
        try {
            return Files.createDirectories(dir);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to create directory: " + dir, e);
        }
    }

    public static void cleanDirectory(Path dir) {
        if (!Files.exists(dir)) {
            ensureDirectoryExists(dir);
            return;
        }
        try (Stream<Path> walk = Files.walk(dir)) {
            walk.sorted(Comparator.reverseOrder())
                    .filter(p -> !p.equals(dir))
                    .forEach(p -> {
                        try {
                            Files.deleteIfExists(p);
                        } catch (IOException ignored) {
                            // Best-effort cleanup for locked browser files
                        }
                    });
        } catch (IOException e) {
            throw new IllegalStateException("Failed to clean directory: " + dir, e);
        }
    }

    public static Path createTempTextFile(String prefix, String suffix, String content) {
        try {
            Path file = Files.createTempFile(prefix, suffix);
            Files.write(file, content.getBytes(StandardCharsets.UTF_8));
            file.toFile().deleteOnExit();
            return file;
        } catch (IOException e) {
            throw new IllegalStateException("Failed to create temp file: " + prefix + suffix, e);
        }
    }

    public static void deleteQuietly(Path path) {
        if (path == null) {
            return;
        }
        try {
            Files.deleteIfExists(path);
        } catch (IOException ignored) {
            // Best-effort cleanup
        }
    }

    public static boolean isValidJpegHeader(Path file) {
        try {
            byte[] bytes = Files.readAllBytes(file);
            return bytes.length >= 3
                    && (bytes[0] & 0xFF) == 0xFF
                    && (bytes[1] & 0xFF) == 0xD8
                    && (bytes[2] & 0xFF) == 0xFF;
        } catch (IOException e) {
            return false;
        }
    }
}
