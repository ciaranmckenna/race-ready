package com.ciaranmckenna.raceready.service;

import com.ciaranmckenna.raceready.config.WorkloadProperties;
import com.ciaranmckenna.raceready.entity.AcwrZone;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

/**
 * Unit tests for {@link WorkloadCalculator}. Pure unit tests with no Spring
 * context. Definitions come from {@code docs/GLOSSARY.md}.
 */
class WorkloadCalculatorTest {

    private static final LocalDate AS_OF = LocalDate.of(2026, 3, 29);

    private final WorkloadProperties properties =
            new WorkloadProperties(7, 28, 1.5, 1.3, 0.8);

    private final WorkloadCalculator calculator = new WorkloadCalculator(properties);

    private static List<SessionLoad> dailySessions(int days, double load) {
        List<SessionLoad> sessions = new ArrayList<>();
        for (int offset = 0; offset < days; offset++) {
            sessions.add(new SessionLoad(AS_OF.minusDays(offset), load));
        }
        return sessions;
    }

    /** Loads giving an ACWR of {@code 4 * acute / (acute + earlier)}. */
    private static List<SessionLoad> loads(double acute, double earlier) {
        return List.of(
                new SessionLoad(AS_OF, acute),
                new SessionLoad(AS_OF.minusDays(10), earlier),
                new SessionLoad(AS_OF.minusDays(28), 0.0));
    }

    @ParameterizedTest(name = "acute {0}, earlier {1} gives {2}, {3}")
    @CsvSource({
            "11.7, 24.3, 1.3,  SWEET_SPOT",
            "0.3,  1.2,  0.8,  SWEET_SPOT",
            "32.6, 67.4, 1.3,  SWEET_SPOT",
            "26.1, 53.9, 1.31, CAUTION"
    })
    @DisplayName("Should round ACWR half up to 2 decimal places before it is classified")
    void shouldRoundAcwrBeforeClassification(double acute, double earlier,
                                             double expectedRatio, AcwrZone expectedZone) {
        double ratio = calculator.calculate(loads(acute, earlier), AS_OF)
                .acuteChronicWorkloadRatio().orElseThrow();

        assertThat(ratio).isEqualTo(expectedRatio);
        assertThat(properties.classify(ratio)).isEqualTo(expectedZone);
    }

    @Test
    @DisplayName("Should give an ACWR of 1.0 for a constant daily load")
    void shouldGiveAcwrOfOneForConstantDailyLoad() {
        WorkloadSnapshot snapshot = calculator.calculate(dailySessions(29, 50.0), AS_OF);

        assertThat(snapshot.dailyLoad()).isEqualTo(50.0);
        assertThat(snapshot.acuteLoad()).isEqualTo(350.0);
        assertThat(snapshot.chronicLoad()).isEqualTo(350.0);
        assertThat(snapshot.acuteChronicWorkloadRatio()).hasValue(1.0);
    }

    @Test
    @DisplayName("Should count rest days as 0 in both windows")
    void shouldCountRestDaysAsZero() {
        List<SessionLoad> sessions = new ArrayList<>();
        for (int offset = 0; offset <= 28; offset += 2) {
            sessions.add(new SessionLoad(AS_OF.minusDays(offset), 100.0));
        }

        WorkloadSnapshot snapshot = calculator.calculate(sessions, AS_OF);

        // Acute window is offsets 0 to 6, so sessions at 0, 2, 4, 6.
        assertThat(snapshot.acuteLoad()).isEqualTo(400.0);
        // Chronic window is offsets 0 to 27: 14 sessions, 1400 over 4 weeks.
        assertThat(snapshot.chronicLoad()).isEqualTo(350.0);
        assertThat(snapshot.acuteChronicWorkloadRatio().orElseThrow())
                .isEqualTo(1.14);
    }

    @Test
    @DisplayName("Should sum several sessions on the same date into one Daily Load")
    void shouldSumSessionsOnSameDate() {
        List<SessionLoad> sessions = dailySessions(29, 50.0);
        sessions.add(new SessionLoad(AS_OF, 30.0));

        assertThat(calculator.calculate(sessions, AS_OF).dailyLoad()).isEqualTo(80.0);
    }

    @Test
    @DisplayName("Should leave ACWR undefined until 28 days have passed since the first session")
    void shouldLeaveAcwrUndefinedWithShortHistory() {
        WorkloadSnapshot snapshot = calculator.calculate(dailySessions(28, 50.0), AS_OF);

        assertThat(snapshot.acuteChronicWorkloadRatio()).isEmpty();
    }

    @Test
    @DisplayName("Should define ACWR once 28 days have passed since the first session")
    void shouldDefineAcwrAtExactly28DaysSinceFirstSession() {
        WorkloadSnapshot snapshot = calculator.calculate(dailySessions(29, 50.0), AS_OF);

        assertThat(snapshot.acuteChronicWorkloadRatio()).isPresent();
    }

    @Test
    @DisplayName("Should leave ACWR undefined when Chronic Load is 0")
    void shouldLeaveAcwrUndefinedWhenChronicLoadIsZero() {
        List<SessionLoad> sessions = List.of(new SessionLoad(AS_OF.minusDays(40), 100.0));

        WorkloadSnapshot snapshot = calculator.calculate(sessions, AS_OF);

        assertThat(snapshot.chronicLoad()).isZero();
        assertThat(snapshot.acuteChronicWorkloadRatio()).isEmpty();
    }

    @Test
    @DisplayName("Should leave ACWR undefined when there are no sessions")
    void shouldLeaveAcwrUndefinedWithNoSessions() {
        assertThat(calculator.calculate(List.of(), AS_OF).acuteChronicWorkloadRatio()).isEmpty();
    }

    @Test
    @DisplayName("Should take window sizes from WorkloadProperties")
    void shouldTakeWindowSizesFromProperties() {
        WorkloadCalculator custom =
                new WorkloadCalculator(new WorkloadProperties(14, 56, 1.5, 1.3, 0.8));

        WorkloadSnapshot shortHistory = custom.calculate(dailySessions(29, 50.0), AS_OF);
        WorkloadSnapshot fullHistory = custom.calculate(dailySessions(57, 50.0), AS_OF);

        assertThat(shortHistory.acuteChronicWorkloadRatio()).isEmpty();
        assertThat(fullHistory.acuteLoad()).isEqualTo(350.0);
        assertThat(fullHistory.chronicLoad()).isEqualTo(350.0);
        assertThat(fullHistory.acuteChronicWorkloadRatio()).hasValue(1.0);
    }

    @Test
    @DisplayName("Should ignore sessions after the as-of date")
    void shouldIgnoreFutureSessions() {
        List<SessionLoad> sessions = dailySessions(29, 50.0);
        sessions.add(new SessionLoad(AS_OF.plusDays(1), 999.0));

        assertThat(calculator.calculate(sessions, AS_OF).acuteLoad()).isEqualTo(350.0);
    }

    /** One session per day, the first load falling on {@code AS_OF}. */
    private static List<SessionLoad> week(double... loads) {
        List<SessionLoad> sessions = new ArrayList<>();
        for (int offset = 0; offset < loads.length; offset++) {
            sessions.add(new SessionLoad(AS_OF.minusDays(offset), loads[offset]));
        }
        return sessions;
    }

    @Test
    @DisplayName("Should give Training Monotony as mean Daily Load over its standard deviation")
    void shouldCalculateTrainingMonotonyAndStrain() {
        // Rest days count as 0: mean 400/7, population standard deviation 49.49.
        WorkloadSnapshot snapshot = calculator.calculate(week(100, 0, 100, 0, 100, 0, 100), AS_OF);

        double expectedMonotony = 2 / Math.sqrt(3);
        assertThat(snapshot.trainingMonotony().orElseThrow())
                .isCloseTo(expectedMonotony, within(1e-12));
        assertThat(snapshot.strain().orElseThrow())
                .isCloseTo(400 * expectedMonotony, within(1e-9));
    }

    @Test
    @DisplayName("Should give lower Training Monotony for varied loads than for similar loads")
    void shouldGiveLowerMonotonyForVariedLoads() {
        double varied = calculator.calculate(week(120, 0, 90, 20, 150, 0, 40), AS_OF)
                .trainingMonotony().orElseThrow();
        double similar = calculator.calculate(week(60, 61, 59, 60, 62, 58, 60), AS_OF)
                .trainingMonotony().orElseThrow();

        assertThat(varied).isLessThan(similar);
    }

    @Test
    @DisplayName("Should leave Monotony and Strain undefined for seven identical days")
    void shouldLeaveMonotonyUndefinedForIdenticalDays() {
        WorkloadSnapshot snapshot = calculator.calculate(week(50, 50, 50, 50, 50, 50, 50), AS_OF);

        assertThat(snapshot.trainingMonotony()).isEmpty();
        assertThat(snapshot.strain()).isEmpty();
    }

    @Test
    @DisplayName("Should treat days as identical despite binary floating-point error")
    void shouldIgnoreFloatingPointErrorBetweenIdenticalDays() {
        List<SessionLoad> sessions = week(0.3, 0.3, 0.3, 0.3, 0.3, 0.3);
        sessions.add(new SessionLoad(AS_OF.minusDays(6), 0.1));
        sessions.add(new SessionLoad(AS_OF.minusDays(6), 0.2));

        WorkloadSnapshot snapshot = calculator.calculate(sessions, AS_OF);

        assertThat(snapshot.trainingMonotony()).isEmpty();
        assertThat(snapshot.strain()).isEmpty();
    }

    @Test
    @DisplayName("Should leave Monotony and Strain undefined when there are no sessions")
    void shouldLeaveMonotonyUndefinedWithNoSessions() {
        WorkloadSnapshot snapshot = calculator.calculate(List.of(), AS_OF);

        assertThat(snapshot.trainingMonotony()).isEmpty();
        assertThat(snapshot.strain()).isEmpty();
    }
}
