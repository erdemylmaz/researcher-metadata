package com.researchecosystems.researchermetadata.controller;

import com.researchecosystems.researchermetadata.model.request.AddMetadataRegistryRequest;
import com.researchecosystems.researchermetadata.model.response.MetadataRegistryResponse;
import com.researchecosystems.researchermetadata.service.MetadataRegistryService;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/metadata-registry")
@AllArgsConstructor
public class MetadataRegistryController {

    private final MetadataRegistryService metadataRegistryService;

    @PostMapping("/")
    public MetadataRegistryResponse addMetadataRegistry(
            @RequestBody AddMetadataRegistryRequest body
    ) {
        return metadataRegistryService.addMetadataRegistry(body);
    }
}
