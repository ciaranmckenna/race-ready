package com.ciaranmckenna.raceready.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Controller integration tests for creating training sessions.
 */
@SpringBootTest
@AutoConfigureMockMvc
class TrainingSessionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("Should reject a new session with no Training Load source")
    void shouldRejectCreateWhenSourceMissing() throws Exception {
        String body = """
                {"sessionDate": "2025-01-15", "sport": "RUNNING",
                 "durationMinutes": 60, "trainingLoad": 120.0}
                """;

        mockMvc.perform(post("/api/training-sessions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should create a session and return its Training Load source")
    void shouldCreateSessionWithSource() throws Exception {
        String body = """
                {"sessionDate": "2025-01-15", "sport": "RUNNING",
                 "durationMinutes": 60, "trainingLoad": 120.0,
                 "trainingLoadSource": "CARDIO_LOAD"}
                """;

        mockMvc.perform(post("/api/training-sessions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.trainingLoadSource").value("CARDIO_LOAD"));
    }
}
