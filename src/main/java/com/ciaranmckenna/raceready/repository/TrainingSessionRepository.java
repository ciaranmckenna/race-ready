package com.ciaranmckenna.raceready.repository;

import com.ciaranmckenna.raceready.entity.TrainingSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for {@link TrainingSession}.
 *
 * <p>Custom queries support the acute:chronic workload ratio
 * calculation and wearable-sync deduplication.</p>
 */
@Repository
public interface TrainingSessionRepository extends JpaRepository<TrainingSession, Long> {

    /**
     * Finds all sessions within a date range (inclusive).
     * Used to compute acute and chronic workload windows.
     *
     * @param start the start date (inclusive)
     * @param end   the end date (inclusive)
     * @return sessions ordered by date ascending
     */
    List<TrainingSession> findBySessionDateBetweenOrderBySessionDateAsc(LocalDate start, LocalDate end);

    /**
     * Finds a session by its external provider ID.
     * Used for deduplication during wearable data sync.
     *
     * @param externalId the wearable provider's exercise ID
     * @return the matching session, if any
     */
    Optional<TrainingSession> findByExternalId(String externalId);
}
