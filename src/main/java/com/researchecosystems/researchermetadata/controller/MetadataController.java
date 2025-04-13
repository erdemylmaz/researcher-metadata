package com.researchecosystems.researchermetadata.controller;


import com.researchecosystems.researchermetadata.entity.Metadata;
import com.researchecosystems.researchermetadata.service.MetadataService;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/metadata")
@AllArgsConstructor
public class MetadataController {

    private final MetadataService metadataService;

    @GetMapping("/{researcherId}")
    public Metadata getResearcherMetadata(@PathVariable String researcherId) {
        return metadataService.getResearcherMetadata(researcherId);
    }

    @GetMapping("/filter/registry/{registryId}")
    public Metadata getResearcherMetadataFilteredByRegistryId(@PathVariable String registryId) {
        return metadataService.getResearcherMetadataFilteredByRegistryId(registryId);
    }
}
