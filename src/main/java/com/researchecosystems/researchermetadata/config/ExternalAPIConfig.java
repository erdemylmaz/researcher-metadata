package com.researchecosystems.researchermetadata.config;

import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
@NoArgsConstructor
@Getter
public class ExternalAPIConfig {
    @Value("${external-api.URL}")
    private String URL;

    @Value("${external-api.period}")
    private long period;

    private final String responseRegistryName = "citation_count";
}
