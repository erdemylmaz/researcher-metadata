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
    public List<MetadataRegistryResponse> getAll() {
        return metadataRegistryService.getAll();
    }

    @PostMapping
    public MetadataRegistryResponse add(
            @RequestBody AddMetadataRegistryRequest addMetadataRegistryRequest
    ) {
        return metadataRegistryService.add(addMetadataRegistryRequest);
    }

    @PutMapping("/{registryId}")
    public MetadataRegistryResponse update(
            @PathVariable String registryId,
            @RequestParam("name") String name
    ) {
        return metadataRegistryService.update(registryId, name);
    }

    @DeleteMapping("/{registryId}")
    public MetadataRegistryResponse delete(@PathVariable String registryId) {
        return metadataRegistryService.delete(registryId);
    }
}
