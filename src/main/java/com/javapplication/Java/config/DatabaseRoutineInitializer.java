package com.javapplication.Java.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.Statement;

/**
 * Loads stored SQL routines from the classpath into the database at startup.
 */
@Component
@Order(1)
@RequiredArgsConstructor
@Slf4j
public class DatabaseRoutineInitializer implements ApplicationRunner {

    private final DataSource dataSource;

    @Override
    public void run(ApplicationArguments args) {
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {

            String sql = new String(
                    new ClassPathResource("db/routines.sql").getInputStream().readAllBytes(),
                    StandardCharsets.UTF_8);

            statement.execute(sql);
            log.info("Database triggers and stored procedures initialized successfully");
        } catch (Exception e) {
            log.error("Failed to initialize database routines: {}", e.getMessage());
        }
    }
}
