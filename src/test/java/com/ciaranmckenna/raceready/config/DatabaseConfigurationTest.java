package com.ciaranmckenna.raceready.config;

import static org.assertj.core.api.Assertions.assertThat;

import com.ciaranmckenna.raceready.RaceReadyApplication;
import com.ciaranmckenna.raceready.entity.Sport;
import com.ciaranmckenna.raceready.entity.TrainingLoadSource;
import com.ciaranmckenna.raceready.entity.TrainingSession;
import com.ciaranmckenna.raceready.repository.TrainingSessionRepository;
import java.nio.file.Path;
import java.time.LocalDate;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.test.context.ConfigDataApplicationContextInitializer;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.ConfigurableApplicationContext;

class DatabaseConfigurationTest {

    /** Loads the shipped configuration only, without the in-memory override used by tests. */
    private static final String SHIPPED_CONFIGURATION = "spring.config.location=classpath:/application.yml";

    private final ApplicationContextRunner shippedConfiguration = new ApplicationContextRunner()
            .withInitializer(new ConfigDataApplicationContextInitializer())
            .withPropertyValues(SHIPPED_CONFIGURATION);

    @Test
    @DisplayName("Should keep the database file under ~/.race-ready by default")
    void shouldKeepDatabaseFileInHomeDirectoryByDefault() {
        shippedConfiguration.run(context -> assertThat(context.getEnvironment().getProperty("spring.datasource.url"))
                .isEqualTo("jdbc:h2:file:" + System.getProperty("user.home") + "/.race-ready/raceready"));
    }

    @Test
    @DisplayName("Should listen on the loopback address only by default")
    void shouldListenOnLoopbackByDefault() {
        shippedConfiguration.run(context -> assertThat(context.getEnvironment().getProperty("server.address"))
                .isEqualTo("127.0.0.1"));
    }

    @Test
    @DisplayName("Should keep sessions across a restart and apply migrations only once")
    void shouldKeepSessionsAcrossRestart(@TempDir Path directory) {
        Path database = directory.resolve("data").resolve("raceready");

        try (ConfigurableApplicationContext firstRun = start(database)) {
            firstRun.getBean(TrainingSessionRepository.class).save(new TrainingSession(
                    LocalDate.of(2026, 1, 15), Sport.RUNNING, 60, 120.0, TrainingLoadSource.TRIMP));
        }

        assertThat(directory.resolve("data").resolve("raceready.mv.db")).exists();

        try (ConfigurableApplicationContext secondRun = start(database)) {
            assertThat(secondRun.getBean(TrainingSessionRepository.class).findAll())
                    .extracting(TrainingSession::getSessionDate)
                    .containsExactly(LocalDate.of(2026, 1, 15));
            // Nothing is left to apply to a file that is already migrated
            assertThat(secondRun.getBean(Flyway.class).migrate().migrationsExecuted).isZero();
            assertThat(secondRun.getBean(Flyway.class).info().applied()).hasSize(2);
        }
    }

    private static ConfigurableApplicationContext start(Path database) {
        return new SpringApplicationBuilder(RaceReadyApplication.class)
                .web(WebApplicationType.NONE)
                .run("--" + SHIPPED_CONFIGURATION, "--race-ready.database.path=" + database);
    }
}
