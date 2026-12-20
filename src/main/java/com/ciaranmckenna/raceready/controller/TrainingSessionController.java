package com.ciaranmckenna.raceready.controller;

import com.ciaranmckenna.raceready.dto.TrainingSessionRequest;
import com.ciaranmckenna.raceready.dto.TrainingSessionResponse;
import com.ciaranmckenna.raceready.entity.TrainingSession;
import com.ciaranmckenna.raceready.repository.TrainingSessionRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Creates training sessions. Invalid payloads, such as a missing
 * Training Load source, are rejected with HTTP 400 by Bean Validation.
 */
@RestController
@RequestMapping("/api/training-sessions")
public class TrainingSessionController {

    private final TrainingSessionRepository repository;

    public TrainingSessionController(TrainingSessionRepository repository) {
        this.repository = repository;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TrainingSessionResponse create(@Valid @RequestBody TrainingSessionRequest request) {
        TrainingSession session = new TrainingSession(
                request.sessionDate(),
                request.sport(),
                request.durationMinutes(),
                request.trainingLoad(),
                request.trainingLoadSource());
        session.setAverageHeartRate(request.averageHeartRate());
        session.setMaxHeartRate(request.maxHeartRate());
        session.setDistanceMetres(request.distanceMetres());
        session.setExternalId(request.externalId());
        TrainingSession saved = repository.save(session);
        return new TrainingSessionResponse(
                saved.getId(),
                saved.getSessionDate(),
                saved.getSport(),
                saved.getDurationMinutes(),
                saved.getAverageHeartRate(),
                saved.getMaxHeartRate(),
                saved.getDistanceMetres(),
                saved.getTrainingLoad(),
                saved.getTrainingLoadSource(),
                saved.getExternalId());
    }
}
