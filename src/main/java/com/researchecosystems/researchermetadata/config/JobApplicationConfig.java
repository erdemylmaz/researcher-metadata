package com.researchecosystems.researchermetadata.config;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
@Getter
public class JobApplicationConfig {
    @Value("${job-application.first-rejection-wait-time-ms}")
    private long firstRejectionWaitTimeMs;

    @Value("${job-application.second-rejection-wait-time-ms}")
    private long secondRejectionWaitTimeMs;
}
