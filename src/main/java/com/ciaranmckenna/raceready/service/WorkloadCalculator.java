package com.ciaranmckenna.raceready.service;

import com.ciaranmckenna.raceready.config.WorkloadProperties;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Collection;
import java.util.Optional;

/**
 * Calculates Daily Load, Acute Load, Chronic Load and ACWR as defined in
 * {@code docs/GLOSSARY.md}. A pure calculation with no persistence.
 */
public class WorkloadCalculator {

    private static final double DAYS_PER_WEEK = 7.0;

    private final WorkloadProperties properties;

    public WorkloadCalculator(final WorkloadProperties properties) {
        this.properties = properties;
    }

    /**
     * Calculates the workload figures for one date.
     *
     * @param sessions all known sessions; those after {@code asOf} are ignored
     * @param asOf     the local date the windows end on, inclusive
     * @return the workload snapshot for that date
     */
    public WorkloadSnapshot calculate(final Collection<SessionLoad> sessions, final LocalDate asOf) {
        double dailyLoad = 0;
        double acuteSum = 0;
        double chronicSum = 0;
        LocalDate firstSessionDate = null;

        for (SessionLoad session : sessions) {
            LocalDate date = session.localStartDate();
            if (date.isAfter(asOf)) {
                continue;
            }
            if (firstSessionDate == null || date.isBefore(firstSessionDate)) {
                firstSessionDate = date;
            }
            long daysAgo = ChronoUnit.DAYS.between(date, asOf);
            if (daysAgo == 0) {
                dailyLoad += session.trainingLoad();
            }
            if (daysAgo < properties.acuteWindowDays()) {
                acuteSum += session.trainingLoad();
            }
            if (daysAgo < properties.chronicWindowDays()) {
                chronicSum += session.trainingLoad();
            }
        }

        double acuteLoad = acuteSum / (properties.acuteWindowDays() / DAYS_PER_WEEK);
        double chronicLoad = chronicSum / (properties.chronicWindowDays() / DAYS_PER_WEEK);

        boolean enoughHistory = firstSessionDate != null
                && ChronoUnit.DAYS.between(firstSessionDate, asOf) >= properties.chronicWindowDays();
        Optional<Double> ratio = enoughHistory && chronicLoad > 0
                ? Optional.of(acuteLoad / chronicLoad)
                : Optional.empty();

        return new WorkloadSnapshot(dailyLoad, acuteLoad, chronicLoad, ratio);
    }
}
