package com.ciaranmckenna.raceready.entity;

/**
 * Supported sport types for training sessions.
 *
 * <p>Maps to the Polar exercise sport categories. Start small —
 * endurance sports only — and expand as new wearable integrations
 * are added.</p>
 */
public enum Sport {

    RUNNING("Running"),
    CYCLING("Cycling"),
    SWIMMING("Swimming"),
    STRENGTH("Strength Training"),
    WALKING("Walking"),
    OTHER("Other");

    private final String displayName;

    Sport(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
