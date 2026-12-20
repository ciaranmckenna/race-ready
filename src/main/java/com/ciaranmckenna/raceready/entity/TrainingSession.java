package com.ciaranmckenna.raceready.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * A single training session recorded by the athlete.
 *
 * <p>Maps to the Polar exercise model. The {@code trainingLoad} is the
 * session's training impulse (TRIMP), used to compute the acute:chronic
 * workload ratio. Heart rate zones and duration feed into monotony and
 * strain calculations.</p>
 *
 * <p>This is a JPA entity (mutable state required for ORM), not a record.</p>
 */
@Entity
@Table(name = "training_session")
public class TrainingSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Column(name = "session_date", nullable = false)
    private LocalDate sessionDate;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "sport", nullable = false, length = 50)
    private Sport sport;

    /** Duration in minutes. */
    @Positive
    @Column(name = "duration_minutes", nullable = false)
    private int durationMinutes;

    /** Average heart rate in bpm. */
    @Positive
    @Column(name = "average_heart_rate")
    private Integer averageHeartRate;

    /** Maximum heart rate in bpm. */
    @Positive
    @Column(name = "max_heart_rate")
    private Integer maxHeartRate;

    /** Distance in metres. */
    @Positive
    @Column(name = "distance_metres")
    private Integer distanceMetres;

    /**
     * Training load (TRIMP) — the single number that feeds the
     * acute:chronic workload ratio. Sourced from the wearable or
     * estimated from duration × RPE.
     */
    @Positive
    @Column(name = "training_load", nullable = false)
    private double trainingLoad;

    /** Where the training load came from; sources are not converted (ADR 0001). */
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "training_load_source", nullable = false, length = 20)
    private TrainingLoadSource trainingLoadSource;

    /** External ID from the wearable provider (e.g. Polar exercise ID). */
    @Column(name = "external_id", length = 100)
    private String externalId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // -- Constructors --

    /** JPA requires a no-arg constructor. */
    protected TrainingSession() {
    }

    public TrainingSession(LocalDate sessionDate, Sport sport, int durationMinutes, double trainingLoad,
                           TrainingLoadSource trainingLoadSource) {
        this.sessionDate = sessionDate;
        this.sport = sport;
        this.durationMinutes = durationMinutes;
        this.trainingLoad = trainingLoad;
        this.trainingLoadSource = trainingLoadSource;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    // -- Getters and setters --

    public Long getId() {
        return id;
    }

    public LocalDate getSessionDate() {
        return sessionDate;
    }

    public void setSessionDate(LocalDate sessionDate) {
        this.sessionDate = sessionDate;
    }

    public Sport getSport() {
        return sport;
    }

    public void setSport(Sport sport) {
        this.sport = sport;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public Integer getAverageHeartRate() {
        return averageHeartRate;
    }

    public void setAverageHeartRate(Integer averageHeartRate) {
        this.averageHeartRate = averageHeartRate;
    }

    public Integer getMaxHeartRate() {
        return maxHeartRate;
    }

    public void setMaxHeartRate(Integer maxHeartRate) {
        this.maxHeartRate = maxHeartRate;
    }

    public Integer getDistanceMetres() {
        return distanceMetres;
    }

    public void setDistanceMetres(Integer distanceMetres) {
        this.distanceMetres = distanceMetres;
    }

    public double getTrainingLoad() {
        return trainingLoad;
    }

    public void setTrainingLoad(double trainingLoad) {
        this.trainingLoad = trainingLoad;
    }

    public TrainingLoadSource getTrainingLoadSource() {
        return trainingLoadSource;
    }

    public void setTrainingLoadSource(TrainingLoadSource trainingLoadSource) {
        this.trainingLoadSource = trainingLoadSource;
    }

    public String getExternalId() {
        return externalId;
    }

    public void setExternalId(String externalId) {
        this.externalId = externalId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    // -- equals and hashCode on business key (externalId or id) --

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TrainingSession that = (TrainingSession) o;
        if (id != null && that.id != null) {
            return Objects.equals(id, that.id);
        }
        return Objects.equals(externalId, that.externalId)
                && Objects.equals(sessionDate, that.sessionDate);
    }

    @Override
    public int hashCode() {
        if (id != null) {
            return Objects.hash(id);
        }
        return Objects.hash(externalId, sessionDate);
    }

    @Override
    public String toString() {
        return "TrainingSession{id=%d, date=%s, sport=%s, load=%.1f}"
                .formatted(id, sessionDate, sport, trainingLoad);
    }
}
