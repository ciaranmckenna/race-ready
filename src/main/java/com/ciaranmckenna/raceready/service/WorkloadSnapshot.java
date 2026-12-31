package com.ciaranmckenna.raceready.service;

import java.util.Optional;

/**
 * Workload figures for one date. Acute Load and Chronic Load are in
 * weekly-load units. The ratio is rounded half up to 2 decimal places and empty
 * when undefined.
 *
 * @param dailyLoad                 Daily Load on the date
 * @param acuteLoad                 Acute Load ending on the date
 * @param chronicLoad               Chronic Load ending on the date
 * @param acuteChronicWorkloadRatio ACWR, or empty when undefined
 */
public record WorkloadSnapshot(
        double dailyLoad,
        double acuteLoad,
        double chronicLoad,
        Optional<Double> acuteChronicWorkloadRatio
) {
}
