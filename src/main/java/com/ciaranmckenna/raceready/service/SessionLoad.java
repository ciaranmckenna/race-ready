package com.ciaranmckenna.raceready.service;

import java.time.LocalDate;
import java.util.Objects;

/**
 * The Training Load of one session, with the local calendar date on which
 * the session started in the athlete's local time.
 *
 * @param localStartDate the athlete's local date the session started
 * @param trainingLoad   the session's Training Load, never negative
 */
public record SessionLoad(LocalDate localStartDate, double trainingLoad) {

    public SessionLoad {
        Objects.requireNonNull(localStartDate, "localStartDate must not be null");
        if (Double.isNaN(trainingLoad) || trainingLoad < 0) {
            throw new IllegalArgumentException(
                    "trainingLoad must be a non-negative number, got: " + trainingLoad);
        }
    }
}
