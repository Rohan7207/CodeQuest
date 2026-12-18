package com.codequest.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Objects;
import java.util.Properties;
import java.util.function.Function;

/**
 * Loads MySQL 8 JDBC connection configuration from classpath properties and
 * environment variables without hardcoding sensitive credentials.
 */
public final class DatabaseConfig {

    public static final String ENV_DB_URL = "CODEQUEST_DB_URL";
    public static final String ENV_DB_USER = "CODEQUEST_DB_USER";
    public static final String ENV_DB_PASSWORD = "CODEQUEST_DB_PASSWORD";

    private static final String PROPERTIES_RESOURCE = "/application.properties";

    private final String url;
    private final String username;
    private final String password;

    private DatabaseConfig(String url, String username, String password) {
        this.url = url;
        this.username = username;
        this.password = password;
    }

    /**
     * Loads configuration from {@code /application.properties} and system environment variables.
     *
     * @return configured {@link DatabaseConfig} instance
     */
    public static DatabaseConfig load() {
        return load(System::getenv);
    }

    /**
     * Loads configuration using the supplied environment lookup function.
     *
     * @param envLookup function resolving environment variable names
     * @return configured {@link DatabaseConfig} instance
     */
    static DatabaseConfig load(Function<String, String> envLookup) {
        Objects.requireNonNull(envLookup, "envLookup must not be null");
        Properties props = loadClasspathProperties();

        String url = resolveValue(envLookup.apply(ENV_DB_URL), props.getProperty("db.url"));
        String username = resolveValue(envLookup.apply(ENV_DB_USER), props.getProperty("db.username"));
        String password = envLookup.apply(ENV_DB_PASSWORD);

        return new DatabaseConfig(url, username, password);
    }

    private static Properties loadClasspathProperties() {
        Properties props = new Properties();
        try (InputStream stream = DatabaseConfig.class.getResourceAsStream(PROPERTIES_RESOURCE)) {
            if (stream != null) {
                props.load(stream);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read " + PROPERTIES_RESOURCE, e);
        }
        return props;
    }

    private static String resolveValue(String preferred, String fallback) {
        if (preferred != null && !preferred.isBlank()) {
            return preferred.trim();
        }
        return fallback != null ? fallback.trim() : "";
    }

    public String getUrl() {
        return url;
    }

    public String getUsername() {
        return username;
    }

    public boolean isPasswordConfigured() {
        return password != null && !password.isBlank();
    }

    /**
     * Opens a JDBC connection to the configured MySQL 8 database.
     *
     * @return active {@link Connection}
     * @throws SQLException if establishing the connection fails
     * @throws IllegalStateException if required configuration is missing
     */
    public Connection getConnection() throws SQLException {
        if (url.isBlank() || username.isBlank()) {
            throw new IllegalStateException("Database URL and username must be configured.");
        }
        if (!isPasswordConfigured()) {
            throw new IllegalStateException(
                    "Database password is not configured. Set the " + ENV_DB_PASSWORD + " environment variable."
            );
        }
        return DriverManager.getConnection(url, username, password);
    }
}
