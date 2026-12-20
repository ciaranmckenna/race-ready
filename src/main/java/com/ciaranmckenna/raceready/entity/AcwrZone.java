package com.ciaranmckenna.raceready.entity;

/**
 * The named zone an acute:chronic workload ratio (ACWR) falls into.
 *
 * <p>Zone boundaries are configurable through
 * {@link com.ciaranmckenna.raceready.config.WorkloadProperties}; see
 * {@code docs/GLOSSARY.md} for the definitions.</p>
 */
public enum AcwrZone {
    UNDERTRAINED,
    SWEET_SPOT,
    CAUTION,
    DANGER
}
