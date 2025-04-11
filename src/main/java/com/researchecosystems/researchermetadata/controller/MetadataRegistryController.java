package com.researchecosystems.researchermetadata.controller;

import com.researchecosystems.researchermetadata.model.request.AddMetadataRegistryRequest;
import com.researchecosystems.researchermetadata.model.response.MetadataRegistryResponse;
import com.researchecosystems.researchermetadata.service.MetadataRegistryService;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/metadata-registry")
@AllArgsConstructor
public class MetadataRegistryController {

    private final MetadataRegistryService metadataRegistryService;

    @GetMapping
    public List<MetadataRegistryResponse> getAllMetadataRegistry() {
        return metadataRegistryService.getAll();
    }

    @PostMapping("/")
    public MetadataRegistryResponse addMetadataRegistry(
            @RequestBody AddMetadataRegistryRequest body
    ) {
        return metadataRegistryService.addMetadataRegistry(body);
    }

    @PutMapping("/{registryId}")
    public MetadataRegistryResponse updateMetadataRegistry(
            @PathVariable String registryId,
            @RequestParam("name") String name
    ) {
        return metadataRegistryService.updateMetadataRegistry(registryId, name);
    }

    @DeleteMapping("/{registryId}")
    public MetadataRegistryResponse deleteMetadataRegistry(@PathVariable String registryId) {
        return metadataRegistryService.deleteMetadataRegistry(registryId);
    }
}
