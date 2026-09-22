package com.jbl.api.bangla.qr.config;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.classic.encoder.PatternLayoutEncoder;
import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.rolling.FixedWindowRollingPolicy;
import ch.qos.logback.core.rolling.RollingFileAppender;
import ch.qos.logback.core.rolling.SizeAndTimeBasedRollingPolicy;
import ch.qos.logback.core.rolling.SizeBasedTriggeringPolicy;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.classic.spi.ILoggingEvent;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import jakarta.annotation.PostConstruct;

@Configuration
public class LogbackConfiguration {

    // Read LOG_DIR from application properties based on active profile - no hardcoded default
    @Value("${logging.file.path}")
    private String logDir;

    private static final String LOG_PATTERN = "%d{yyyy-MM-dd HH:mm:ss} %-5level %logger{36} - %msg%n";

    @PostConstruct
    public void configureLogback() {
        // Create directory first using the property value
        createLogDirectory();

        // Get logback context
        LoggerContext context = (LoggerContext) LoggerFactory.getILoggerFactory();

        // Configure console appender
        ConsoleAppender<ILoggingEvent> consoleAppender = createConsoleAppender(context);

        // Configure file appenders using dynamic LOG_DIR
        RollingFileAppender<ILoggingEvent> accountQueryAppender = createRollingFileAppender(context, "ACCOUNT_QUERY", "account_query.log");
        RollingFileAppender<ILoggingEvent> errorAppender = createRollingFileAppender(context, "ERROR_LOG", "error.log");
        RollingFileAppender<ILoggingEvent> ftQueryAppender = createDailyRollingFileAppender(context, "FT_QUERY", "ft_query.log");

        // Configure loggers
        configureLogger(context, "account_query", Level.INFO, false, accountQueryAppender, consoleAppender);
        configureLogger(context, "ERROR", Level.ERROR, false, errorAppender, consoleAppender);
        configureLogger(context, "ft_query", Level.INFO, false, ftQueryAppender, consoleAppender);

        // Configure root logger
        Logger rootLogger = context.getLogger(Logger.ROOT_LOGGER_NAME);
        rootLogger.setLevel(Level.INFO);
        rootLogger.addAppender(consoleAppender);

        System.out.println("Logback configuration completed with Java config! LOG_DIR: " + logDir);
    }

    private void createLogDirectory() {
        try {
            Path logsDir = Paths.get(logDir);
            if (!Files.exists(logsDir)) {
                Files.createDirectories(logsDir);
                System.out.println("Created logs directory: " + logsDir.toAbsolutePath());
            }
        } catch (Exception e) {
            System.err.println("Failed to create logs directory: " + e.getMessage());
            // Fallback
            try {
                File logsDir = new File(logDir);
                if (!logsDir.exists()) {
                    boolean created = logsDir.mkdirs();
                    if (created) {
                        System.out.println("Created logs directory using File API");
                    }
                }
            } catch (Exception ex) {
                System.err.println("Failed to create logs directory with fallback: " + ex.getMessage());
            }
        }
    }

    private ConsoleAppender<ILoggingEvent> createConsoleAppender(LoggerContext context) {
        ConsoleAppender<ILoggingEvent> consoleAppender = new ConsoleAppender<>();
        consoleAppender.setContext(context);
        consoleAppender.setName("CONSOLE");

        PatternLayoutEncoder encoder = new PatternLayoutEncoder();
        encoder.setContext(context);
        encoder.setPattern(LOG_PATTERN);
        encoder.start();

        consoleAppender.setEncoder(encoder);
        consoleAppender.start();
        return consoleAppender;
    }

    private RollingFileAppender<ILoggingEvent> createRollingFileAppender(LoggerContext context, String name, String fileName) {
        RollingFileAppender<ILoggingEvent> fileAppender = new RollingFileAppender<>();
        fileAppender.setContext(context);
        fileAppender.setName(name);
        fileAppender.setFile(logDir + "/" + fileName);

        PatternLayoutEncoder encoder = new PatternLayoutEncoder();
        encoder.setContext(context);
        encoder.setPattern(LOG_PATTERN);
        encoder.start();

        FixedWindowRollingPolicy rollingPolicy = new FixedWindowRollingPolicy();
        rollingPolicy.setContext(context);
        rollingPolicy.setFileNamePattern(logDir + "/" + fileName.replace(".log", ".%i.log"));
        rollingPolicy.setMinIndex(1);
        rollingPolicy.setMaxIndex(3);
        rollingPolicy.setParent(fileAppender);
        rollingPolicy.start();

        SizeBasedTriggeringPolicy<ILoggingEvent> triggeringPolicy = new SizeBasedTriggeringPolicy<>();
        triggeringPolicy.setContext(context);
        triggeringPolicy.setMaxFileSize(FileSize.valueOf("10MB"));
        triggeringPolicy.start();

        fileAppender.setEncoder(encoder);
        fileAppender.setRollingPolicy(rollingPolicy);
        fileAppender.setTriggeringPolicy(triggeringPolicy);
        fileAppender.start();

        return fileAppender;
    }

    // Daily rollover + size cap (10MB), 30-day retention - used for FT audit logging
    private RollingFileAppender<ILoggingEvent> createDailyRollingFileAppender(LoggerContext context, String name, String fileName) {
        RollingFileAppender<ILoggingEvent> fileAppender = new RollingFileAppender<>();
        fileAppender.setContext(context);
        fileAppender.setName(name);
        fileAppender.setFile(logDir + "/" + fileName);

        PatternLayoutEncoder encoder = new PatternLayoutEncoder();
        encoder.setContext(context);
        encoder.setPattern(LOG_PATTERN);
        encoder.start();

        SizeAndTimeBasedRollingPolicy<ILoggingEvent> rollingPolicy = new SizeAndTimeBasedRollingPolicy<>();
        rollingPolicy.setContext(context);
        String baseName = fileName.replace(".log", "");
        rollingPolicy.setFileNamePattern(logDir + "/" + baseName + ".%d{yyyy-MM-dd}.%i.log");
        rollingPolicy.setMaxFileSize(FileSize.valueOf("10MB"));
        rollingPolicy.setMaxHistory(30);
        rollingPolicy.setParent(fileAppender);
        rollingPolicy.start();

        fileAppender.setEncoder(encoder);
        fileAppender.setRollingPolicy(rollingPolicy);
        fileAppender.start();

        return fileAppender;
    }

    private void configureLogger(LoggerContext context, String loggerName, Level level, boolean additivity,
            RollingFileAppender<ILoggingEvent> fileAppender, ConsoleAppender<ILoggingEvent> consoleAppender) {
        Logger logger = context.getLogger(loggerName);
        logger.setLevel(level);
        logger.setAdditive(additivity);
        logger.addAppender(fileAppender);
        logger.addAppender(consoleAppender);
    }
}
