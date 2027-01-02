package com.ciaranmckenna.raceready;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Smoke test — verifies the Spring context loads successfully.
 */
@SpringBootTest
class RaceReadyApplicationTests {

    @Value("${spring.datasource.url}")
    private String datasourceUrl;

    @Test
    void contextLoads() {
        // If the context fails to load, this test fails automatically.
    }

    @Test
    @DisplayName("Should run tests against an in-memory database")
    void shouldUseInMemoryDatabaseInTests() {
        assertThat(datasourceUrl).startsWith("jdbc:h2:mem:");
    }
}
