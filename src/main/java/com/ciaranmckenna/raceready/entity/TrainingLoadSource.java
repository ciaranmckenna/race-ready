package com.ciaranmckenna.raceready.entity;

/**
 * Where a session's Training Load came from.
 *
 * <p>Sources are on different scales and are deliberately not converted
 * (see ADR 0001). The first available source wins: Polar Cardio Load,
 * then TRIMP computed from heart rate, then an RPE-based estimate.</p>
 */
public enum TrainingLoadSource {

    CARDIO_LOAD,
    TRIMP,
    RPE_ESTIMATE
}
