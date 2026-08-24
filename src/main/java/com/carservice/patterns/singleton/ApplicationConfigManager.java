package com.carservice.patterns.singleton;

import org.springframework.core.env.Environment;

import java.util.HashMap;
import java.util.Map;

/**
 * Singleton pattern: ApplicationConfigManager
 * Uses double-checked locking with a volatile field for thread safety.
 * Also exposed as a Spring @Bean via SingletonConfig to support injection.
 */
public class ApplicationConfigManager {

    private static volatile ApplicationConfigManager instance;
    private final Map<String, String> configValues = new HashMap<>();

    // Private constructor prevents direct instantiation
    private ApplicationConfigManager() {
    }

    /**
     * Returns the single shared instance, creating it if necessary.
     * Thread-safe via double-checked locking.
     */
    public static ApplicationConfigManager getInstance() {
        if (instance == null) {
            synchronized (ApplicationConfigManager.class) {
                if (instance == null) {
                    instance = new ApplicationConfigManager();
                }
            }
        }
        return instance;
    }

    /**
     * Loads application-level configuration values from the Spring Environment.
     * Called once at startup by the @Bean factory method.
     */
    public void loadConfig(Environment env) {
        configValues.put("app.name", env.getProperty("spring.application.name", "car-service-management"));
        configValues.put("jwt.expiration", env.getProperty("jwt.expiration", "86400000"));
        configValues.put("datasource.url", env.getProperty("spring.datasource.url", ""));
    }

    /**
     * Returns the configuration value for the given key, or null if not found.
     */
    public String getValue(String key) {
        return configValues.get(key);
    }

    /**
     * Returns the configuration value for the given key, or the default value if not found.
     */
    public String getValue(String key, String defaultValue) {
        return configValues.getOrDefault(key, defaultValue);
    }
}
