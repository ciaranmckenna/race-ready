package com.ciaranmckenna.raceready.dto;

import com.ciaranmckenna.raceready.entity.Sport;
import com.ciaranmckenna.raceready.entity.TrainingLoadSource;

import java.time.LocalDate;

/**
 * Immutable response DTO for a training session.
 *
 * <p>Uses a Java record — no Lombok. Fields mirror the entity but
 * exclude audit timestamps and internal identifiers that the API
 * consumer does not need.</p>
 */
public record TrainingSessionResponse(
        Long id,
        LocalDate sessionDate,
        Sport sport,
        int durationMinutes,
        Integer averageHeartRate,
        Integer maxHeartRate,
        Integer distanceMetres,
        double trainingLoad,
        TrainingLoadSource trainingLoadSource,
        String externalId
) {
}
