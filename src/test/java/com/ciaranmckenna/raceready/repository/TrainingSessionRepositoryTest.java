package com.ciaranmckenna.raceready.repository;

import com.ciaranmckenna.raceready.entity.Sport;
import com.ciaranmckenna.raceready.entity.TrainingLoadSource;
import com.ciaranmckenna.raceready.entity.TrainingSession;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Repository integration tests using {@code @DataJpaTest}.
 *
 * <p>Runs against H2 in-memory with Flyway migrations applied,
 * validating that the entity mapping and custom queries work
 * against the actual schema.</p>
 */
@DataJpaTest
class TrainingSessionRepositoryTest {

    @Autowired
    private TrainingSessionRepository repository;

    @Test
    @DisplayName("Should save and retrieve a training session")
    void shouldSaveAndRetrieveTrainingSession() {
        // Given
        TrainingSession session = new TrainingSession(
                LocalDate.of(2025, 1, 15),
                Sport.RUNNING,
                60,
                120.0,
                TrainingLoadSource.TRIMP
        );
        session.setAverageHeartRate(145);
        session.setMaxHeartRate(172);
        session.setDistanceMetres(12000);
        session.setExternalId("polar-12345");

        // When
        TrainingSession saved = repository.save(session);

        // Then
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getSessionDate()).isEqualTo(LocalDate.of(2025, 1, 15));
        assertThat(saved.getSport()).isEqualTo(Sport.RUNNING);
        assertThat(saved.getDurationMinutes()).isEqualTo(60);
        assertThat(saved.getTrainingLoad()).isEqualTo(120.0);
        assertThat(saved.getAverageHeartRate()).isEqualTo(145);
        assertThat(saved.getExternalId()).isEqualTo("polar-12345");
    }

    @Test
    @DisplayName("Should persist the Training Load source with each session")
    void shouldPersistTrainingLoadSource() {
        // Given
        TrainingSession session = new TrainingSession(
                LocalDate.of(2025, 2, 1), Sport.CYCLING, 90, 150.0,
                TrainingLoadSource.CARDIO_LOAD);

        // When
        repository.saveAndFlush(session);
        TrainingSession found = repository.findById(session.getId()).orElseThrow();

        // Then
        assertThat(found.getTrainingLoadSource()).isEqualTo(TrainingLoadSource.CARDIO_LOAD);
    }

    @Test
    @DisplayName("Should find sessions within a date range for workload window")
    void shouldFindSessionsWithinDateRange() {
        // Given — three sessions, two within the window
        LocalDate windowStart = LocalDate.of(2025, 1, 10);
        LocalDate windowEnd = LocalDate.of(2025, 1, 17);

        TrainingSession inWindow1 = new TrainingSession(
                LocalDate.of(2025, 1, 12), Sport.RUNNING, 45, 80.0, TrainingLoadSource.TRIMP);
        TrainingSession inWindow2 = new TrainingSession(
                LocalDate.of(2025, 1, 15), Sport.CYCLING, 90, 150.0, TrainingLoadSource.CARDIO_LOAD);
        TrainingSession outsideWindow = new TrainingSession(
                LocalDate.of(2025, 1, 5), Sport.SWIMMING, 30, 50.0, TrainingLoadSource.RPE_ESTIMATE);

        repository.saveAll(List.of(inWindow1, inWindow2, outsideWindow));

        // When
        List<TrainingSession> results =
                repository.findBySessionDateBetweenOrderBySessionDateAsc(windowStart, windowEnd);

        // Then
        assertThat(results).hasSize(2);
        assertThat(results.get(0).getSessionDate()).isEqualTo(LocalDate.of(2025, 1, 12));
        assertThat(results.get(1).getSessionDate()).isEqualTo(LocalDate.of(2025, 1, 15));
    }

    @Test
    @DisplayName("Should find session by external ID for deduplication")
    void shouldFindByExternalId() {
        // Given
        TrainingSession session = new TrainingSession(
                LocalDate.of(2025, 1, 20), Sport.RUNNING, 30, 60.0, TrainingLoadSource.TRIMP);
        session.setExternalId("polar-99999");
        repository.save(session);

        // When
        Optional<TrainingSession> found = repository.findByExternalId("polar-99999");

        // Then
        assertThat(found).isPresent();
        assertThat(found.get().getTrainingLoad()).isEqualTo(60.0);
    }

    @Test
    @DisplayName("Should return empty when external ID does not exist")
    void shouldReturnEmptyForUnknownExternalId() {
        // When
        Optional<TrainingSession> found = repository.findByExternalId("does-not-exist");

        // Then
        assertThat(found).isEmpty();
    }
}
