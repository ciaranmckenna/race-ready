package com.ciaranmckenna.raceready.service;

import com.ciaranmckenna.raceready.config.WorkloadProperties;

import java.math.BigDecimal;
import java.math.RoundingMode;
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
    private static final int ACWR_DECIMAL_PLACES = 2;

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
                ? Optional.of(acuteChronicWorkloadRatio(sessions, asOf))
                : Optional.empty();

        return new WorkloadSnapshot(dailyLoad, acuteLoad, chronicLoad, ratio);
    }

    /**
     * Calculates ACWR in decimal arithmetic, rounded half up. Dividing the
     * {@code double} loads would turn an exact 1.3 into 1.2999999999999998,
     * or an exact 1.305 into a value that rounds the wrong way.
     */
    private double acuteChronicWorkloadRatio(final Collection<SessionLoad> sessions, final LocalDate asOf) {
        BigDecimal acuteSum = sumOverWindow(sessions, asOf, properties.acuteWindowDays());
        BigDecimal chronicSum = sumOverWindow(sessions, asOf, properties.chronicWindowDays());

        // (acuteSum / acuteWeeks) / (chronicSum / chronicWeeks), with a single division.
        return acuteSum.multiply(BigDecimal.valueOf(properties.chronicWindowDays()))
                .divide(chronicSum.multiply(BigDecimal.valueOf(properties.acuteWindowDays())),
                        ACWR_DECIMAL_PLACES, RoundingMode.HALF_UP)
                .doubleValue();
    }

    private static BigDecimal sumOverWindow(final Collection<SessionLoad> sessions,
                                            final LocalDate asOf,
                                            final int windowDays) {
        return sessions.stream()
                .filter(session -> !session.localStartDate().isAfter(asOf)
                        && ChronoUnit.DAYS.between(session.localStartDate(), asOf) < windowDays)
                .map(session -> BigDecimal.valueOf(session.trainingLoad()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
