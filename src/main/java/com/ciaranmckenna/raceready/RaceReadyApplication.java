package com.ciaranmckenna.raceready;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the Race Ready application.
 *
 * <p>Training Load and Readiness Coach for endurance athletes.
 * Ingests wearable data (Polar, Garmin), computes acute:chronic
 * workload ratio, training monotony, strain, and a daily readiness
 * score, then flags injury-risk spikes.</p>
 */
@SpringBootApplication
public class RaceReadyApplication {

    public static void main(String[] args) {
        SpringApplication.run(RaceReadyApplication.class, args);
    }
}
