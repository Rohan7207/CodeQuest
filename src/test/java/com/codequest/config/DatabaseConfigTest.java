package com.codequest.config;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DatabaseConfigTest {

    @Test
    void loadsDefaultsFromPropertiesWhenEnvironmentUnset() {
        DatabaseConfig config = DatabaseConfig.load(key -> null);

        assertEquals(
                "jdbc:mysql://localhost:3306/codequest?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC",
                config.getUrl()
        );
        assertEquals("root", config.getUsername());
        assertFalse(config.isPasswordConfigured());
    }

    @Test
    void blankEnvironmentVariablesFallBackToProperties() {
        Map<String, String> env = Map.of(
                DatabaseConfig.ENV_DB_URL, "   ",
                DatabaseConfig.ENV_DB_USER, "",
                DatabaseConfig.ENV_DB_PASSWORD, "   "
        );

        DatabaseConfig config = DatabaseConfig.load(env::get);

        assertEquals(
                "jdbc:mysql://localhost:3306/codequest?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC",
                config.getUrl()
        );
        assertEquals("root", config.getUsername());
        assertFalse(config.isPasswordConfigured());
    }

    @Test
    void environmentVariablesOverridePropertyDefaults() {
        Map<String, String> env = Map.of(
                DatabaseConfig.ENV_DB_URL, "jdbc:mysql://127.0.0.1:3307/codequest_test",
                DatabaseConfig.ENV_DB_USER, "codequest_user",
                DatabaseConfig.ENV_DB_PASSWORD, "sample-env-secret"
        );

        DatabaseConfig config = DatabaseConfig.load(env::get);

        assertEquals("jdbc:mysql://127.0.0.1:3307/codequest_test", config.getUrl());
        assertEquals("codequest_user", config.getUsername());
        assertTrue(config.isPasswordConfigured());
    }

    @Test
    void getConnectionThrowsWhenPasswordIsMissing() {
        DatabaseConfig config = DatabaseConfig.load(key -> null);

        IllegalStateException exception = assertThrows(IllegalStateException.class, config::getConnection);
        assertTrue(exception.getMessage().contains(DatabaseConfig.ENV_DB_PASSWORD));
    }
}
