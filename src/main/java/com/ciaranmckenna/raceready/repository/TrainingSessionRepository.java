package com.ciaranmckenna.raceready.repository;

import com.ciaranmckenna.raceready.entity.TrainingSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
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
     * Finds all sessions up to and including a date.
     *
     * @param end the last date (inclusive)
     * @return the sessions, in no particular order
     */
    List<TrainingSession> findBySessionDateLessThanEqual(LocalDate end);

    /**
     * Finds a session by its external provider ID.
     * Used for deduplication during wearable data sync.
     *
     * @param externalId the wearable provider's exercise ID
     * @return the matching session, if any
     */
    Optional<TrainingSession> findByExternalId(String externalId);

    /**
     * Saves a synced session, updating the stored session when one with the
     * same External ID exists. Sessions with no External ID are never
     * deduplicated and are always inserted.
     *
     * @param incoming the session received from the wearable provider
     * @return the persisted session
     */
    @Transactional
    default TrainingSession upsertByExternalId(TrainingSession incoming) {
        if (incoming.getExternalId() == null) {
            return save(incoming);
        }
        return findByExternalId(incoming.getExternalId())
                .map(stored -> {
                    stored.setSessionDate(incoming.getSessionDate());
                    stored.setSport(incoming.getSport());
                    stored.setDurationMinutes(incoming.getDurationMinutes());
                    stored.setAverageHeartRate(incoming.getAverageHeartRate());
                    stored.setMaxHeartRate(incoming.getMaxHeartRate());
                    stored.setDistanceMetres(incoming.getDistanceMetres());
                    stored.setTrainingLoad(incoming.getTrainingLoad());
                    stored.setTrainingLoadSource(incoming.getTrainingLoadSource());
                    stored.setUpdatedAt(LocalDateTime.now());
                    return save(stored);
                })
                .orElseGet(() -> save(incoming));
    }
}
