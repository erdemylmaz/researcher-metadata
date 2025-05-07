package com.researchecosystems.researchermetadata.service.external_api;

import com.researchecosystems.researchermetadata.config.ExternalAPIConfig;
import com.researchecosystems.researchermetadata.config.RestTemplateConfig;
import com.researchecosystems.researchermetadata.entity.MetadataValue;
import com.researchecosystems.researchermetadata.entity.User;
import com.researchecosystems.researchermetadata.model.enums.UserRole;
import com.researchecosystems.researchermetadata.model.request.ExternalAPIRequest;
import com.researchecosystems.researchermetadata.model.response.ExternalAPIMetadataResponse;
import com.researchecosystems.researchermetadata.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.List;

@Service
@AllArgsConstructor
public class ExternalAPIPeriodicRequestService {
    private final static String RESPONSE_REGISTRY_NAME = "citation_count";

    private final ExternalAPIConfig externalAPIConfig;
    private final UserRepository userRepository;
    private final ExternalAPIMapper externalAPIMapper;
    private final ExternalAPIParserService externalAPIParserService;
    private final ExternalAPIDBService externalAPIDBService;
    private final RestTemplateConfig restTemplateConfig;

    @Scheduled(fixedDelayString = "${external-api.period}")
    public void executePeriodicRequest() {
        RestTemplate restTemplate = restTemplateConfig.restTemplate();
        List<User> researchers = userRepository
                .findAllByRole(UserRole.RESEARCHER);

        for (User researcher : researchers) {
            ExternalAPIRequest body = externalAPIMapper.toRequest(researcher);

            final HttpEntity<ExternalAPIRequest> request = new HttpEntity<>(body);
            final ResponseEntity<ExternalAPIMetadataResponse> response = restTemplate.exchange(
                    externalAPIConfig.getURL(),
                    HttpMethod.POST,
                    request,
                    new ParameterizedTypeReference<>() {
                    }
            );

            ExternalAPIMetadataResponse externalAPIMetadataResponse = response.getBody();
            if (externalAPIMetadataResponse == null) {
                continue;
            }

            if (externalAPIMetadataResponse.isPresent()) {
                MetadataValue metadataValue = externalAPIParserService
                        .parseExternalAPIResponse(externalAPIMetadataResponse);
                metadataValue.setOwner(researcher);

                externalAPIDBService.saveMetadataValue(metadataValue);
            } else {
                System.out.printf(
                        "[%s] [LOG] Researcher %s does not have record for '%s' registry on external api!%n",
                        LocalDateTime.now(),
                        body.getResearcherName(),
                        RESPONSE_REGISTRY_NAME
                );
            }
        }
    }
}
