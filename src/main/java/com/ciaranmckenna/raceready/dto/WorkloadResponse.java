package com.ciaranmckenna.raceready.dto;

import com.ciaranmckenna.raceready.entity.AcwrZone;

import java.time.LocalDate;

/**
 * Workload figures for one date. Nullable fields are null when the figure is
 * undefined; a null Injury-Risk Flag means unknown, not safe.
 *
 * @param date             the athlete's local date the figures are for
 * @param dailyLoad        Daily Load on the date
 * @param acuteLoad        Acute Load ending on the date
 * @param chronicLoad      Chronic Load ending on the date
 * @param acwr             ACWR, or null
 * @param acwrZone         zone of the ACWR, or null
 * @param injuryRiskFlag   true in the Danger Zone, or null when ACWR is undefined
 * @param trainingMonotony Training Monotony, or null
 * @param strain           Strain, or null
 */
public record WorkloadResponse(
        LocalDate date,
        double dailyLoad,
        double acuteLoad,
        double chronicLoad,
        Double acwr,
        AcwrZone acwrZone,
        Boolean injuryRiskFlag,
        Double trainingMonotony,
        Double strain
) {
}
