package com.researchecosystems.researchermetadata.controller;

import com.researchecosystems.researchermetadata.model.request.AddMetadataValueRequest;
import com.researchecosystems.researchermetadata.model.response.MetadataValueResponse;
import com.researchecosystems.researchermetadata.service.MetadataValueService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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
    public Page<MetadataValueResponse> getResearcherMetadata(
            @PathVariable String researcherId,
            @RequestParam(defaultValue = "${pagination.default-page-number}") int page,
            @RequestParam(defaultValue = "${pagination.default-page-size}") int size,
            @RequestParam(defaultValue = "${pagination.default-sort-by}") String sortBy,
            @RequestParam(defaultValue = "${pagination.default-sort-direction}") String sortDir
    ) {
        Sort.Direction direction = sortDir.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));

        return metadataValueService.getResearcherMetadata(researcherId, pageable);
    }

    @GetMapping("/filter/registry/{registryId}")
    public Page<MetadataValueResponse> getResearcherMetadataFilteredByRegistryId(
            @PathVariable String registryId,
            @RequestParam(defaultValue = "${pagination.default-page-number}") int page,
            @RequestParam(defaultValue = "${pagination.default-page-size}") int size,
            @RequestParam(defaultValue = "${pagination.default-sort-by}") String sortBy,
            @RequestParam(defaultValue = "${pagination.default-sort-direction}") String sortDir
    ) {
        Sort.Direction direction = sortDir.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));

        return metadataValueService.getResearcherMetadataFilteredByRegistryId(registryId, pageable);
    }
}
