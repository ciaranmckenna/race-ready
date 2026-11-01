package com.ciaranmckenna.raceready.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Type-safe configuration for workload calculation thresholds.
 *
 * <p>Bound to the {@code race-ready.workload} prefix in application.yml.
 * Values follow the acute:chronic workload ratio model from
 * Banister (1991) and Hulin et al. (2014).</p>
 */
@ConfigurationProperties(prefix = "race-ready.workload")
public record WorkloadProperties(
        int acuteWindowDays,
        int chronicWindowDays,
        double dangerZoneThreshold,
        double sweetSpotUpper,
        double sweetSpotLower
) {

    /**
     * Validates that the configuration is internally consistent.
     *
     * @throws IllegalStateException if any constraint is violated
     */
    public WorkloadProperties {
        if (acuteWindowDays <= 0) {
            throw new IllegalStateException("acuteWindowDays must be positive, got: " + acuteWindowDays);
        }
        if (chronicWindowDays <= acuteWindowDays) {
            throw new IllegalStateException(
                    "chronicWindowDays (%d) must be greater than acuteWindowDays (%d)"
                            .formatted(chronicWindowDays, acuteWindowDays));
        }
        if (sweetSpotLower >= sweetSpotUpper) {
            throw new IllegalStateException(
                    "sweetSpotLower (%.2f) must be less than sweetSpotUpper (%.2f)"
                            .formatted(sweetSpotLower, sweetSpotUpper));
        }
        if (sweetSpotUpper >= dangerZoneThreshold) {
            throw new IllegalStateException(
                    "sweetSpotUpper (%.2f) must be less than dangerZoneThreshold (%.2f)"
                            .formatted(sweetSpotUpper, dangerZoneThreshold));
        }
    }
}
