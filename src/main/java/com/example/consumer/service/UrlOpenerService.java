package com.example.consumer.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.concurrent.TimeUnit;

/**
 * UrlOpenerService - Service to open URLs using curl command.
 *
 * This service executes curl commands to fetch the content of website URLs.
 * It uses ProcessBuilder to execute the curl command and captures the output.
 */
@Service
public class UrlOpenerService {

    private static final Logger logger = LoggerFactory.getLogger(UrlOpenerService.class);
    private static final int CURL_TIMEOUT_SECONDS = 10;

    /**
     * Open a URL using curl command.
     *
     * @param url The URL to open
     */
    public void openUrl(String url) {
        logger.info("Opening URL with curl: {}", url);

        try {
            // Build curl command
            ProcessBuilder processBuilder = new ProcessBuilder(
                    "curl",
                    "-s",  // Silent mode (no progress bar)
                    "-L",  // Follow redirects
                    "-m", String.valueOf(CURL_TIMEOUT_SECONDS),  // Max time for the request
                    url
            );

            // Start the process
            Process process = processBuilder.start();

            // Read the output in a separate thread to avoid blocking
            Thread outputThread = new Thread(() -> {
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(process.getInputStream()))) {
                    String line;
                    int lineCount = 0;
                    logger.info("Curl response for URL: {}", url);
                    while ((line = reader.readLine()) != null && lineCount < 20) {
                        // Log only first 20 lines to avoid flooding logs
                        logger.debug("  {}", line);
                        lineCount++;
                    }
                    if (lineCount >= 20) {
                        logger.debug("  ... (output truncated)");
                    }
                } catch (Exception e) {
                    logger.error("Error reading curl output", e);
                }
            });
            outputThread.start();

            // Wait for process to complete (with timeout)
            boolean completed = process.waitFor(CURL_TIMEOUT_SECONDS + 5, TimeUnit.SECONDS);

            if (completed) {
                int exitCode = process.exitValue();
                if (exitCode == 0) {
                    logger.info("Successfully opened URL with curl: {}", url);
                } else {
                    logger.error("Curl command failed with exit code {} for URL: {}", exitCode, url);
                }
            } else {
                logger.error("Curl command timed out for URL: {}", url);
                process.destroyForcibly();
            }

        } catch (Exception e) {
            logger.error("Error executing curl command for URL: {}", url, e);
        }
    }

    /**
     * Check if curl is available on the system.
     *
     * @return true if curl is available, false otherwise
     */
    public boolean isCurlAvailable() {
        try {
            ProcessBuilder processBuilder = new ProcessBuilder("curl", "--version");
            Process process = processBuilder.start();
            boolean completed = process.waitFor(5, TimeUnit.SECONDS);
            return completed && process.exitValue() == 0;
        } catch (Exception e) {
            logger.warn("Curl is not available on this system", e);
            return false;
        }
    }
}
