package com.ciaranmckenna.raceready.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Central configuration class that enables type-safe property binding.
 */
@Configuration
@EnableConfigurationProperties(WorkloadProperties.class)
public class RaceReadyConfig {
}
