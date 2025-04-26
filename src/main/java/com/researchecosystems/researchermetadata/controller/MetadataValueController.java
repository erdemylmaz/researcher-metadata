package com.researchecosystems.researchermetadata.controller;

import com.researchecosystems.researchermetadata.model.request.AddMetadataValueRequest;
import com.researchecosystems.researchermetadata.model.response.MetadataValueResponse;
import com.researchecosystems.researchermetadata.service.MetadataValueService;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/metadata-value")
@AllArgsConstructor
public class MetadataValueController {

    private final MetadataValueService metadataValueService;

    @PostMapping
    public MetadataValueResponse add(
            @RequestBody AddMetadataValueRequest addMetadataValueRequest
    ) {
        return metadataValueService.add(addMetadataValueRequest);
    }

    @PutMapping("/{valueId}")
    public MetadataValueResponse update(
            @PathVariable String valueId,
            @RequestParam("value") String newValue
    ) {
        return metadataValueService.update(valueId, newValue);
    }

    @DeleteMapping("/{valueId}")
    public MetadataValueResponse delete(@PathVariable String valueId) {
        return metadataValueService.delete(valueId);
    }

    @GetMapping("/{researcherId}")
    public List<MetadataValueResponse> getResearcherMetadata(@PathVariable String researcherId) {
        return metadataValueService.getResearcherMetadata(researcherId);
    }

    @GetMapping("/filter/registry/{registryId}")
    public List<MetadataValueResponse> getResearcherMetadataFilteredByRegistryId(@PathVariable String registryId) {
        return metadataValueService.getResearcherMetadataFilteredByRegistryId(registryId);
    }
}
