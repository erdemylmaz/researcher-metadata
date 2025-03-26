package com.researchecosystems.researchermetadata.config;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.web.client.DefaultResponseErrorHandler;
import org.springframework.web.client.RestTemplate;

@Configuration
@NoArgsConstructor
@Getter
@Setter
public class RestTemplateConfig {
    @Bean
    public RestTemplate restTemplate(Environment environment) {
        RestTemplate restTemplate = new RestTemplate();
        
        // Create a custom error handler that doesn't throw exceptions
        DefaultResponseErrorHandler errorHandler = new DefaultResponseErrorHandler() {
            @Override
            public boolean hasError(org.springframework.http.HttpStatus statusCode) {
                return false;
            }
        };
        
        restTemplate.setErrorHandler(errorHandler);
        return restTemplate;
    }
}
