package com.arcsystems.UmlCreator.presentation.config;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DatabaseConfig {

    @Bean
    public String sqliteJdbcUrl(@Value("${umlcreator.db.path:}") String customDbPath) {
        Path dbPath = resolveDbPath(customDbPath);

        try {
            Files.createDirectories(dbPath.getParent());
        } catch (Exception ex) {
            throw new IllegalStateException("Could not create database directory", ex);
        }

        return "jdbc:sqlite:" + dbPath;
    }

    private Path resolveDbPath(String customDbPath) {
        if (customDbPath != null && !customDbPath.isBlank()) {
            return Paths.get(customDbPath);
        }

        String os = System.getProperty("os.name", "").toLowerCase();

        if (os.contains("win")) {
            String appData = System.getenv("APPDATA");
            if (appData != null && !appData.isBlank()) {
                return Paths.get(appData, "umlcreator", "data.db");
            }
        }

        if (os.contains("mac")) {
            return Paths.get(System.getProperty("user.home"), "Library", "Application Support", "umlcreator", "data.db");
        }

        return Paths.get(System.getProperty("user.home"), ".umlcreator", "data.db");
    }
}
