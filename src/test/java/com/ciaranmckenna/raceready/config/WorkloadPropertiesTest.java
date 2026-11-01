package com.ciaranmckenna.raceready.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests for {@link WorkloadProperties} validation logic.
 *
 * <p>These are pure unit tests — no Spring context needed.
 * The compact constructor enforces domain invariants.</p>
 */
class WorkloadPropertiesTest {

    @Test
    @DisplayName("Should create valid properties with default values")
    void shouldCreateValidProperties() {
        // Given / When
        WorkloadProperties props = new WorkloadProperties(7, 28, 1.5, 1.3, 0.8);

        // Then
        assertThat(props.acuteWindowDays()).isEqualTo(7);
        assertThat(props.chronicWindowDays()).isEqualTo(28);
        assertThat(props.dangerZoneThreshold()).isEqualTo(1.5);
        assertThat(props.sweetSpotUpper()).isEqualTo(1.3);
        assertThat(props.sweetSpotLower()).isEqualTo(0.8);
    }

    @Test
    @DisplayName("Should reject non-positive acute window")
    void shouldRejectNonPositiveAcuteWindow() {
        assertThatThrownBy(() -> new WorkloadProperties(0, 28, 1.5, 1.3, 0.8))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("acuteWindowDays must be positive");
    }

    @Test
    @DisplayName("Should reject chronic window not greater than acute window")
    void shouldRejectChronicNotGreaterThanAcute() {
        assertThatThrownBy(() -> new WorkloadProperties(7, 7, 1.5, 1.3, 0.8))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("chronicWindowDays");
    }

    @Test
    @DisplayName("Should reject sweet spot lower not less than upper")
    void shouldRejectSweetSpotLowerNotLessThanUpper() {
        assertThatThrownBy(() -> new WorkloadProperties(7, 28, 1.5, 0.8, 0.8))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("sweetSpotLower");
    }

    @Test
    @DisplayName("Should reject sweet spot upper not less than danger zone")
    void shouldRejectSweetSpotUpperNotLessThanDangerZone() {
        assertThatThrownBy(() -> new WorkloadProperties(7, 28, 1.3, 1.3, 0.8))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("sweetSpotUpper");
    }
}
