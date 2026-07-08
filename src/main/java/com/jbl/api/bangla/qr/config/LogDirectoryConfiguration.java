package com.jbl.api.bangla.qr.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;
import org.springframework.lang.NonNull;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import jakarta.annotation.PostConstruct;

@Component
public class LogDirectoryConfiguration implements ApplicationListener<ApplicationReadyEvent> {

    @Value("${logging.file.path}")
    private String logDir;

    // Static block runs BEFORE Spring context creation - this ensures directory exists for logback
    static {
        createLogDirectoriesStatic();
    }

    // Create directories EARLY - before logback tries to use them
    @PostConstruct
    public void init() {
        createLogDirectories();
    }

    @Override
    public void onApplicationEvent(@NonNull ApplicationReadyEvent event) {
        // Ensure directories exist again after application is fully ready
        createLogDirectories();
    }

    // Static method that runs IMMEDIATELY when class is loaded
    private static void createLogDirectoriesStatic() {
        // Try to get from system properties first (may be set by Spring)
        String logDirPath = System.getProperty("logging.file.path");
        if (logDirPath == null) {
            // Fallback to default production path if no property is set
            logDirPath = "/opt/tomcat_10/apache-tomcat-10.1.41/logs/banglaqr-logs";
        }
        
        try {
            Path logsDir = Paths.get(logDirPath);
            if (!Files.exists(logsDir)) {
                Files.createDirectories(logsDir);
                System.out.println("STATIC: Created logs directory: " + logsDir.toAbsolutePath());
            }
        } catch (Exception e) {
            System.err.println("STATIC: Failed to create logs directory: " + e.getMessage());
            // Fallback - try to create using File API
            try {
                File logsDir = new File(logDirPath);
                if (!logsDir.exists()) {
                    boolean created = logsDir.mkdirs();
                    if (created) {
                        System.out.println("STATIC: Created logs directory using File API");
                    }
                }
            } catch (Exception ex) {
                System.err.println("STATIC: Failed to create logs directory with fallback method: " + ex.getMessage());
            }
        }
    }

    private void createLogDirectories() {
        // Use the injected property value from Spring
        String logDirPath = logDir;
        if (logDirPath == null || logDirPath.isBlank()) {
            logDirPath = "/opt/tomcat_10/apache-tomcat-10.1.41/logs/banglaqr-logs";  // Fallback
        }
        try {
            Path logsDir = Paths.get(logDirPath);
            if (!Files.exists(logsDir)) {
                Files.createDirectories(logsDir);
                System.out.println("Created logs directory: " + logsDir.toAbsolutePath());
            }
        } catch (Exception e) {
            System.err.println("Failed to create logs directory: " + e.getMessage());
            // Fallback - try to create using File API
            try {
                File logsDir = new File(logDirPath);
                if (!logsDir.exists()) {
                    boolean created = logsDir.mkdirs();
                    if (created) {
                        System.out.println("Created logs directory using File API");
                    }
                }
            } catch (Exception ex) {
                System.err.println("Failed to create logs directory with fallback method: " + ex.getMessage());
            }
        }
    }
}
