package com.example.taskbot.config;

import liquibase.integration.spring.SpringLiquibase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import javax.sql.DataSource;

@Configuration
public class LiquibaseConfig {

    private static final Logger log = LoggerFactory.getLogger(LiquibaseConfig.class);

    @Bean
    @Profile("!test") // Не запускаем Liquibase в тестах!!!
    public SpringLiquibase liquibase(DataSource dataSource) {
        log.info("Initializing Liquibase...");

        SpringLiquibase liquibase = new SpringLiquibase();
        liquibase.setDataSource(dataSource);
        liquibase.setChangeLog("classpath:db/changelog/db.changelog-master.yaml");
        liquibase.setContexts("development, production");
        liquibase.setShouldRun(true);

        liquibase.setDropFirst(false); // Не удалять данные при запуске!!!
        liquibase.setDefaultSchema("public");

        log.info("Liquibase configured successfully");
        return liquibase;
    }
}