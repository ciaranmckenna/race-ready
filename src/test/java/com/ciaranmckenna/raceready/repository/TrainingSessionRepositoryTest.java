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

    @Test
    @DisplayName("Should update the stored session when a re-synced session has the same external ID")
    void shouldUpdateExistingSessionWhenExternalIdMatches() {
        // Given - a stored session, later corrected by the wearable provider
        TrainingSession unsaved = new TrainingSession(LocalDate.of(2025, 1, 15), Sport.RUNNING, 60, 120.0, TrainingLoadSource.TRIMP);
        unsaved.setExternalId("polar-12345");
        TrainingSession persisted = repository.save(unsaved);

        TrainingSession corrected = new TrainingSession(LocalDate.of(2025, 1, 16), Sport.CYCLING, 75, 150.0, TrainingLoadSource.TRIMP);
        corrected.setExternalId("polar-12345");
        corrected.setAverageHeartRate(140);
        corrected.setMaxHeartRate(170);
        corrected.setDistanceMetres(20000);

        // When
        TrainingSession result = repository.upsertByExternalId(corrected);

        // Then - same row updated, no duplicate
        assertThat(result.getId()).isEqualTo(persisted.getId());
        assertThat(repository.findAll()).hasSize(1);
        assertThat(repository.findByExternalId("polar-12345"))
                .hasValueSatisfying(session -> {
                    assertThat(session.getSessionDate()).isEqualTo(LocalDate.of(2025, 1, 16));
                    assertThat(session.getSport()).isEqualTo(Sport.CYCLING);
                    assertThat(session.getDurationMinutes()).isEqualTo(75);
                    assertThat(session.getAverageHeartRate()).isEqualTo(140);
                    assertThat(session.getMaxHeartRate()).isEqualTo(170);
                    assertThat(session.getDistanceMetres()).isEqualTo(20000);
                    assertThat(session.getTrainingLoad()).isEqualTo(150.0);
                });
    }

    @Test
    @DisplayName("Should update the Training Load source when a re-synced session has a new source")
    void shouldUpdateTrainingLoadSourceWhenResynced() {
        // Given - a session first stored with an estimated load
        TrainingSession estimated = new TrainingSession(LocalDate.of(2025, 1, 15), Sport.RUNNING, 60, 300.0,
                TrainingLoadSource.RPE_ESTIMATE);
        estimated.setExternalId("polar-67890");
        repository.save(estimated);

        TrainingSession resynced = new TrainingSession(LocalDate.of(2025, 1, 15), Sport.RUNNING, 60, 110.0,
                TrainingLoadSource.CARDIO_LOAD);
        resynced.setExternalId("polar-67890");

        // When
        repository.upsertByExternalId(resynced);
        repository.flush();

        // Then - the load and its source change together
        assertThat(repository.findByExternalId("polar-67890"))
                .hasValueSatisfying(session -> {
                    assertThat(session.getTrainingLoad()).isEqualTo(110.0);
                    assertThat(session.getTrainingLoadSource()).isEqualTo(TrainingLoadSource.CARDIO_LOAD);
                });
    }

    @Test
    @DisplayName("Should keep both sessions when neither has an external ID")
    void shouldKeepBothSessionsWhenExternalIdIsNull() {
        // Given - two manual entries with no external ID
        TrainingSession first = new TrainingSession(LocalDate.of(2025, 1, 15), Sport.RUNNING, 60, 120.0, TrainingLoadSource.TRIMP);
        TrainingSession second = new TrainingSession(LocalDate.of(2025, 1, 16), Sport.CYCLING, 90, 100.0, TrainingLoadSource.TRIMP);

        // When
        TrainingSession savedFirst = repository.upsertByExternalId(first);
        TrainingSession savedSecond = repository.upsertByExternalId(second);

        // Then
        assertThat(savedFirst.getId()).isNotEqualTo(savedSecond.getId());
        assertThat(repository.findAll()).hasSize(2);
    }

    @Test
    @DisplayName("Should find sessions up to and including a date")
    void shouldFindSessionsUpToDate() {
        LocalDate date = LocalDate.of(2025, 2, 10);
        for (int offset = -1; offset <= 1; offset++) {
            repository.save(new TrainingSession(
                    date.plusDays(offset), Sport.RUNNING, 60, 100.0, TrainingLoadSource.TRIMP));
        }

        assertThat(repository.findBySessionDateLessThanEqual(date))
                .extracting(TrainingSession::getSessionDate)
                .containsExactlyInAnyOrder(date.minusDays(1), date);
    }
}
