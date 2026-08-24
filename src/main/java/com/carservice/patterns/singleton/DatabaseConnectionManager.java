package com.carservice.patterns.singleton;

/**
 * Singleton pattern: DatabaseConnectionManager
 * Uses double-checked locking with a volatile field for thread safety.
 * Also exposed as a Spring @Bean via SingletonConfig to support injection.
 */
public class DatabaseConnectionManager {

    private static volatile DatabaseConnectionManager instance;
    private String dataSourceUrl;

    // Private constructor prevents direct instantiation
    private DatabaseConnectionManager() {
    }

    /**
     * Returns the single shared instance, creating it if necessary.
     * Thread-safe via double-checked locking.
     */
    public static DatabaseConnectionManager getInstance() {
        if (instance == null) {
            synchronized (DatabaseConnectionManager.class) {
                if (instance == null) {
                    instance = new DatabaseConnectionManager();
                }
            }
        }
        return instance;
    }

    /**
     * Sets the data source URL. Called once at startup.
     */
    public void setDataSourceUrl(String url) {
        this.dataSourceUrl = url;
    }

    /**
     * Returns the configured datasource URL.
     */
    public String getDataSourceUrl() {
        return dataSourceUrl;
    }
}
