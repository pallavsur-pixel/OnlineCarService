package com.carservice.config;

import com.carservice.patterns.singleton.ApplicationConfigManager;
import com.carservice.patterns.singleton.DatabaseConnectionManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

/**
 * Exposes the Singleton pattern classes as Spring @Bean instances.
 * This satisfies both the viva requirement (explicit getInstance()) and
 * allows Spring injection of these singletons.
 */
@Configuration
public class SingletonConfig {

    @Bean
    public ApplicationConfigManager applicationConfigManager(Environment environment) {
        ApplicationConfigManager manager = ApplicationConfigManager.getInstance();
        manager.loadConfig(environment);
        return manager;
    }

    @Bean
    public DatabaseConnectionManager databaseConnectionManager(Environment environment) {
        DatabaseConnectionManager manager = DatabaseConnectionManager.getInstance();
        String url = environment.getProperty("spring.datasource.url", "");
        manager.setDataSourceUrl(url);
        return manager;
    }
}
