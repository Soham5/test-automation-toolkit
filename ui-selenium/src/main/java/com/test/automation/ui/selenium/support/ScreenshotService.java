package com.test.automation.ui.selenium.support;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Optional;

/** Captures and stores browser screenshots. */
public final class ScreenshotService {

    private ScreenshotService() {
    }

    /** Returns the PNG of the visible page, or empty when the driver cannot take screenshots. */
    public static Optional<byte[]> capture(WebDriver driver) {
        if (driver instanceof TakesScreenshot camera) {
            return Optional.of(camera.getScreenshotAs(OutputType.BYTES));
        }
        return Optional.empty();
    }

    /** Writes the PNG to {@code directory}; the name is sanitized so it can never leave the directory. */
    public static Path save(byte[] png, Path directory, String name) {
        String safeName = name.replaceAll("[^A-Za-z0-9._-]", "_");
        Path target = directory.resolve(safeName + "-" + Instant.now().toEpochMilli() + ".png");
        try {
            Files.createDirectories(directory);
            return Files.write(target, png);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot write screenshot " + target, e);
        }
    }
}
