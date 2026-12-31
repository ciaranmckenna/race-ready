package com.ciaranmckenna.raceready.service;

import com.ciaranmckenna.raceready.config.WorkloadProperties;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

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

    private final WorkloadCalculator calculator =
            new WorkloadCalculator(new WorkloadProperties(7, 28, 1.5, 1.3, 0.8));

    private static List<SessionLoad> dailySessions(int days, double load) {
        List<SessionLoad> sessions = new ArrayList<>();
        for (int offset = 0; offset < days; offset++) {
            sessions.add(new SessionLoad(AS_OF.minusDays(offset), load));
        }
        return sessions;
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
                .isCloseTo(400.0 / 350.0, within(1e-12));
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
}
