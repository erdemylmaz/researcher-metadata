package com.researchecosystems.researchermetadata;

import com.researchecosystems.researchermetadata.config.RestTemplateConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.web.server.LocalServerPort;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.web.client.RestTemplate;

@ExtendWith(SpringExtension.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class BaseIntegrationTest {
    @LocalServerPort
    protected int port;
    protected String baseUrl;
    @Autowired
    private RestTemplateConfig restTemplateConfig;

    @BeforeEach
    void setUpBaseUrl() {
        this.baseUrl = String.format("http://localhost:%s/api/v1", port);
    }

    public RestTemplate getRestTemplate() {
        return restTemplateConfig.restTemplate();
    }
}
