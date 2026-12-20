package com.ciaranmckenna.raceready.config;

import com.ciaranmckenna.raceready.entity.AcwrZone;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests for {@link WorkloadProperties#classify(double)}.
 *
 * <p>Pure unit tests with no Spring context. Zone definitions come from
 * {@code docs/GLOSSARY.md}.</p>
 */
class WorkloadPropertiesZoneTest {

    private final WorkloadProperties properties = new WorkloadProperties(7, 28, 1.5, 1.3, 0.8);

    @Test
    @DisplayName("Should classify an ACWR just below 0.8 as Undertrained")
    void shouldClassifyJustBelowLowerBoundAsUndertrained() {
        assertThat(properties.classify(0.79)).isEqualTo(AcwrZone.UNDERTRAINED);
    }

    @Test
    @DisplayName("Should classify an ACWR of exactly 0.8 as Sweet Spot")
    void shouldClassifyLowerBoundAsSweetSpot() {
        assertThat(properties.classify(0.8)).isEqualTo(AcwrZone.SWEET_SPOT);
    }

    @Test
    @DisplayName("Should classify an ACWR of exactly 1.3 as Sweet Spot")
    void shouldClassifyUpperBoundAsSweetSpot() {
        assertThat(properties.classify(1.3)).isEqualTo(AcwrZone.SWEET_SPOT);
    }

    @Test
    @DisplayName("Should classify an ACWR just above 1.3 as Caution")
    void shouldClassifyJustAboveUpperBoundAsCaution() {
        assertThat(properties.classify(1.31)).isEqualTo(AcwrZone.CAUTION);
    }

    @Test
    @DisplayName("Should classify an ACWR just below 1.5 as Caution")
    void shouldClassifyJustBelowDangerThresholdAsCaution() {
        assertThat(properties.classify(1.49)).isEqualTo(AcwrZone.CAUTION);
    }

    @Test
    @DisplayName("Should classify an ACWR of exactly 1.5 as Danger")
    void shouldClassifyDangerThresholdAsDanger() {
        assertThat(properties.classify(1.5)).isEqualTo(AcwrZone.DANGER);
    }

    @Test
    @DisplayName("Should classify an ACWR well above 1.5 as Danger")
    void shouldClassifyHighRatioAsDanger() {
        assertThat(properties.classify(2.4)).isEqualTo(AcwrZone.DANGER);
    }

    @Test
    @DisplayName("Should classify the doubles adjacent to each boundary correctly")
    void shouldClassifyAdjacentDoublesAroundEachBoundary() {
        assertThat(properties.classify(Math.nextDown(0.8))).isEqualTo(AcwrZone.UNDERTRAINED);
        assertThat(properties.classify(Math.nextUp(0.8))).isEqualTo(AcwrZone.SWEET_SPOT);
        assertThat(properties.classify(Math.nextDown(1.3))).isEqualTo(AcwrZone.SWEET_SPOT);
        assertThat(properties.classify(Math.nextUp(1.3))).isEqualTo(AcwrZone.CAUTION);
        assertThat(properties.classify(Math.nextDown(1.5))).isEqualTo(AcwrZone.CAUTION);
        assertThat(properties.classify(Math.nextUp(1.5))).isEqualTo(AcwrZone.DANGER);
    }

    @Test
    @DisplayName("Should use the configured thresholds rather than fixed values")
    void shouldUseConfiguredThresholds() {
        WorkloadProperties custom = new WorkloadProperties(7, 28, 1.8, 1.4, 0.9);

        assertThat(custom.classify(0.89)).isEqualTo(AcwrZone.UNDERTRAINED);
        assertThat(custom.classify(0.9)).isEqualTo(AcwrZone.SWEET_SPOT);
        assertThat(custom.classify(1.4)).isEqualTo(AcwrZone.SWEET_SPOT);
        assertThat(custom.classify(1.41)).isEqualTo(AcwrZone.CAUTION);
        assertThat(custom.classify(1.8)).isEqualTo(AcwrZone.DANGER);
    }

    @Test
    @DisplayName("Should reject a negative ACWR")
    void shouldRejectNegativeRatio() {
        assertThatThrownBy(() -> properties.classify(-0.1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("acuteChronicWorkloadRatio");
    }

    @Test
    @DisplayName("Should reject a NaN ACWR")
    void shouldRejectNaNRatio() {
        assertThatThrownBy(() -> properties.classify(Double.NaN))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("acuteChronicWorkloadRatio");
    }
}
