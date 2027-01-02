package com.ciaranmckenna.raceready.controller;

import com.ciaranmckenna.raceready.entity.Sport;
import com.ciaranmckenna.raceready.entity.TrainingLoadSource;
import com.ciaranmckenna.raceready.entity.TrainingSession;
import com.ciaranmckenna.raceready.repository.TrainingSessionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Controller integration tests for the daily workload and Injury-Risk Flag.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class WorkloadControllerTest {

    private static final LocalDate AS_OF = LocalDate.of(2026, 3, 29);

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TrainingSessionRepository repository;

    @BeforeEach
    void clearSessions() {
        repository.deleteAll();
    }

    private void save(int daysAgo, double load) {
        repository.save(new TrainingSession(
                AS_OF.minusDays(daysAgo), Sport.RUNNING, 60, load, TrainingLoadSource.CARDIO_LOAD));
    }

    /**
     * One session in the acute window and one earlier in the chronic window,
     * giving an ACWR of {@code 4 * acute / (acute + earlier)}, plus one old
     * enough for ACWR to be defined.
     */
    private void history(double acute, double earlier) {
        save(0, acute);
        save(10, earlier);
        save(28, 50);
    }

    private ResultActions workload() throws Exception {
        return mockMvc.perform(get("/api/workload/{date}", AS_OF));
    }

    @ParameterizedTest(name = "acute {0}, earlier {1}: ACWR {2}, {3}, flag {4}")
    @CsvSource({
            "30, 50, 1.5,  DANGER,       true",
            "40, 40, 2.0,  DANGER,       true",
            "149, 251, 1.49, CAUTION,    false",
            "20, 60, 1.0,  SWEET_SPOT,   false",
            "10, 70, 0.5,  UNDERTRAINED, false"
    })
    @DisplayName("Should raise the Injury-Risk Flag only in the Danger Zone")
    void shouldRaiseFlagOnlyInDangerZone(double acute, double earlier, double acwr,
                                         String zone, boolean flag) throws Exception {
        history(acute, earlier);

        workload()
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.date").value("2026-03-29"))
                .andExpect(jsonPath("$.acwr").value(acwr))
                .andExpect(jsonPath("$.acwrZone").value(zone))
                .andExpect(jsonPath("$.injuryRiskFlag").value(flag));
    }

    @Test
    @DisplayName("Should report the loads, Training Monotony and Strain for the date")
    void shouldReportWorkloadFigures() throws Exception {
        history(20, 60);

        workload()
                .andExpect(jsonPath("$.dailyLoad").value(20.0))
                .andExpect(jsonPath("$.acuteLoad").value(20.0))
                .andExpect(jsonPath("$.chronicLoad").value(20.0))
                .andExpect(jsonPath("$.trainingMonotony").isNumber())
                .andExpect(jsonPath("$.strain").isNumber());
    }

    @Test
    @DisplayName("Should give a null flag, not false, while ACWR is undefined")
    void shouldGiveNullFlagWhileAcwrUndefined() throws Exception {
        save(0, 500);

        workload()
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.acwr").value(nullValue()))
                .andExpect(jsonPath("$.acwrZone").value(nullValue()))
                .andExpect(jsonPath("$.injuryRiskFlag").value(nullValue()));
    }

    @Test
    @DisplayName("Should not raise the flag for high Strain outside the Danger Zone")
    void shouldNotRaiseFlagForHighStrain() throws Exception {
        for (int daysAgo = 0; daysAgo <= 28; daysAgo++) {
            save(daysAgo, daysAgo % 7 == 0 ? 990 : 1000);
        }

        workload()
                .andExpect(jsonPath("$.strain").value(org.hamcrest.Matchers.greaterThan(100_000.0)))
                .andExpect(jsonPath("$.injuryRiskFlag").value(false));
    }

    @Test
    @DisplayName("Should ignore sessions after the requested date")
    void shouldIgnoreLaterSessions() throws Exception {
        history(20, 60);
        save(-1, 999);

        workload()
                .andExpect(jsonPath("$.acwr").value(1.0))
                .andExpect(jsonPath("$.injuryRiskFlag").value(false));
    }

    @Test
    @DisplayName("Should reject a malformed date with HTTP 400")
    void shouldRejectMalformedDate() throws Exception {
        mockMvc.perform(get("/api/workload/{date}", "29-03-2026"))
                .andExpect(status().isBadRequest());
    }
}
