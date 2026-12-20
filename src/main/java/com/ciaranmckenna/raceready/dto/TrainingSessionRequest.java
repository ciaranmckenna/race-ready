package com.ciaranmckenna.raceready.dto;

import com.ciaranmckenna.raceready.entity.Sport;
import com.ciaranmckenna.raceready.entity.TrainingLoadSource;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;

/**
 * Immutable request DTO for creating or updating a training session.
 *
 * <p>Bean Validation annotations ensure the payload is valid before
 * it reaches the service layer.</p>
 */
public record TrainingSessionRequest(
        @NotNull(message = "Session date is required")
        LocalDate sessionDate,

        @NotNull(message = "Sport is required")
        Sport sport,

        @Positive(message = "Duration must be positive")
        int durationMinutes,

        Integer averageHeartRate,

        Integer maxHeartRate,

        Integer distanceMetres,

        @Positive(message = "Training load must be positive")
        double trainingLoad,

        @NotNull(message = "Training load source is required")
        TrainingLoadSource trainingLoadSource,

        String externalId
) {
}
