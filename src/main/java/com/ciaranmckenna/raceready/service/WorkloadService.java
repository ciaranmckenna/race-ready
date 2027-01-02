package com.ciaranmckenna.raceready.service;

import com.ciaranmckenna.raceready.config.WorkloadProperties;
import com.ciaranmckenna.raceready.dto.WorkloadResponse;
import com.ciaranmckenna.raceready.entity.AcwrZone;
import com.ciaranmckenna.raceready.repository.TrainingSessionRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

/**
 * Builds the daily workload from stored sessions, including the Injury-Risk
 * Flag as defined in {@code docs/GLOSSARY.md}.
 */
@Service
public class WorkloadService {

    private final TrainingSessionRepository repository;
    private final WorkloadProperties properties;
    private final WorkloadCalculator calculator;

    public WorkloadService(final TrainingSessionRepository repository, final WorkloadProperties properties) {
        this.repository = repository;
        this.properties = properties;
        this.calculator = new WorkloadCalculator(properties);
    }

    /**
     * Returns the workload for one date.
     *
     * @param date the athlete's local date
     * @return the figures for windows ending on that date
     */
    public WorkloadResponse workloadOn(final LocalDate date) {
        // All history is needed to know whether ACWR is defined yet.
        List<SessionLoad> sessions = repository.findBySessionDateLessThanEqual(date).stream()
                .map(session -> new SessionLoad(session.getSessionDate(), session.getTrainingLoad()))
                .toList();
        WorkloadSnapshot snapshot = calculator.calculate(sessions, date);

        Double acwr = snapshot.acuteChronicWorkloadRatio().orElse(null);
        AcwrZone zone = acwr == null ? null : properties.classify(acwr);
        Boolean injuryRiskFlag = zone == null ? null : zone == AcwrZone.DANGER;

        return new WorkloadResponse(
                date,
                snapshot.dailyLoad(),
                snapshot.acuteLoad(),
                snapshot.chronicLoad(),
                acwr,
                zone,
                injuryRiskFlag,
                snapshot.trainingMonotony().orElse(null),
                snapshot.strain().orElse(null));
    }
}
