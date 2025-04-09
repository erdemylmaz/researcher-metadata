package com.researchecosystems.researchermetadata.controller.file;

import com.researchecosystems.researchermetadata.BaseIntegrationTest;
import com.researchecosystems.researchermetadata.entity.User;
import com.researchecosystems.researchermetadata.exception.BusinessExceptions;
import com.researchecosystems.researchermetadata.exception.ErrorDto;
import com.researchecosystems.researchermetadata.model.enums.UserRole;
import com.researchecosystems.researchermetadata.model.response.FileResponse;
import com.researchecosystems.researchermetadata.repository.UserRepository;
import com.researchecosystems.researchermetadata.service.helper.TokenService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(SpringExtension.class)
public class UploadFileTest extends BaseIntegrationTest {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private RestTemplate restTemplate;
    @Autowired
    private TokenService tokenService;

    @Test
    public void given_HRSpecialist__JobApplicant__Token_when_UploadFile_then_StatusCodeIs200() {
        for (UserRole userRole : UserRole.values()) {
            switch (userRole) {
                case HR_SPECIALIST:
                case JOB_APPLICANT:
                    // Given
                    String email = String.format(
                            "%s001@researcher.com",
                            userRole.name().toLowerCase()
                    );
                    User user = userRepository
                            .findByEmail(email)
                            .orElseThrow(
                                    () -> new RuntimeException("Invalid Test Data Provided")
                            );

                    String userToken = tokenService.getTokenFor(user);

                    try {
                        Path filePath = Paths.get("uploads/files/test/resume.txt");
                        MultipartFile file = new MockMultipartFile(
                                "file",
                                "resume.txt",
                                "text/plain",
                                Files.readAllBytes(filePath)
                        );

                        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();

                        ByteArrayResource fileResource = new ByteArrayResource(file.getBytes()) {
                            @Override
                            public String getFilename() {
                                return file.getOriginalFilename();
                            }
                        };

                        body.add("file", fileResource);

                        // When
                        HttpHeaders requestHeaders = new HttpHeaders();
                        requestHeaders.add("Authorization", "Bearer " + userToken);
                        requestHeaders.setContentType(MediaType.MULTIPART_FORM_DATA);

                        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, requestHeaders);

                        final ResponseEntity<FileResponse> response = restTemplate.exchange(
                                baseUrl + "/file/upload",
                                HttpMethod.POST,
                                requestEntity,
                                new ParameterizedTypeReference<FileResponse>() {
                                }
                        );

                        // Then
                        assertEquals(HttpStatus.OK, response.getStatusCode());

                        FileResponse fileResponse = response.getBody();
                        assertNotNull(fileResponse);

                        assertEquals(file.getSize(), fileResponse.getSize());
                        assertEquals(file.getOriginalFilename(), fileResponse.getTitle());
                        assertEquals(user.getId(), fileResponse.getOwner().getId());
                    } catch (IOException e) {
                        throw new RuntimeException("Error while giving resume.txt");
                    }
            }
        }
    }

    @Test
    public void given_NON__HRSpecialist__JobApplicant__Token_when_UploadFile_then_StatusCodeIs401() {
        for (UserRole userRole : UserRole.values()) {
            switch (userRole) {
                case HR_SPECIALIST:
                case JOB_APPLICANT:
                    continue;
            }
            // Given
            String email = String.format(
                    "%s001@researcher.com",
                    userRole.name().toLowerCase()
            );
            User user = userRepository
                    .findByEmail(email)
                    .orElseThrow(
                            () -> new RuntimeException("Invalid Test Data Provided")
                    );

            String userToken = tokenService.getTokenFor(user);

            try {
                Path filePath = Paths.get("uploads/files/test/resume.txt");

                // When
                HttpHeaders requestHeaders = new HttpHeaders();
                requestHeaders.add("Authorization", "Bearer " + userToken);
                requestHeaders.setContentType(MediaType.MULTIPART_FORM_DATA);

                MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();

                body.add("file", new ByteArrayResource(Files.readAllBytes(filePath)) {
                    @Override
                    public String getFilename() {
                        return "resume.txt";
                    }
                });

                HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, requestHeaders);

                try {
                    final ResponseEntity<ErrorDto> response = restTemplate.exchange(
                            baseUrl + "/file/upload",
                            HttpMethod.POST,
                            requestEntity,
                            new ParameterizedTypeReference<>() {
                            }
                    );


                    // Then
                    assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());


                    ErrorDto errorDto = response.getBody();
                    assertNotNull(errorDto);

                    assertEquals(
                            BusinessExceptions.UNAUTHORIZED.getMessage(),
                            errorDto.getMessage()
                    );
                    assertEquals(
                            BusinessExceptions.UNAUTHORIZED.getStatusCode(),
                            response.getStatusCode().value()
                    );
                } catch (RestClientException e) {
                    fail("Low level HTTP Access Control catched, and skipping");
                }
            } catch (IOException e) {
                throw new RuntimeException("Error while giving resume.txt");
            }
        }
    }

    @Test
    public void given_NoToken_when_UploadFile_then_StatusCodeIs403() {
        // Given

        try {
            Path filePath = Paths.get("uploads/files/test/resume.txt");

            // When
            HttpHeaders requestHeaders = new HttpHeaders();
            requestHeaders.setContentType(MediaType.MULTIPART_FORM_DATA);

            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();

            body.add("file", new ByteArrayResource(Files.readAllBytes(filePath)) {
                @Override
                public String getFilename() {
                    return "resume.txt";
                }
            });

            HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, requestHeaders);

            final ResponseEntity<FileResponse> response = restTemplate.exchange(
                    baseUrl + "/file/upload",
                    HttpMethod.POST,
                    requestEntity,
                    new ParameterizedTypeReference<>() {
                    }
            );

            // Then
            assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        } catch (IOException e) {
            throw new RuntimeException("Error while giving resume.txt: " + e);
        }
    }
}
