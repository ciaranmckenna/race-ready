package com.ciaranmckenna.raceready.controller;

import com.ciaranmckenna.raceready.dto.WorkloadResponse;
import com.ciaranmckenna.raceready.service.WorkloadService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

/**
 * Serves the daily workload. The caller chooses the date, so the server never
 * guesses the athlete's time zone.
 */
@RestController
@RequestMapping("/api/workload")
public class WorkloadController {

    private final WorkloadService service;

    public WorkloadController(WorkloadService service) {
        this.service = service;
    }

    @GetMapping("/{date}")
    public WorkloadResponse workload(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return service.workloadOn(date);
    }
}
