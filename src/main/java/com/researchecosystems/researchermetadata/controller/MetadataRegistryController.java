package com.researchecosystems.researchermetadata.controller;

import com.researchecosystems.researchermetadata.model.request.AddMetadataRegistryRequest;
import com.researchecosystems.researchermetadata.model.response.MetadataRegistryResponse;
import com.researchecosystems.researchermetadata.service.MetadataRegistryService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/metadata-registry")
@AllArgsConstructor
public class MetadataRegistryController {
    private final MetadataRegistryService metadataRegistryService;

    @GetMapping
    public Page<MetadataRegistryResponse> getAll(
            @RequestParam(defaultValue = "${pagination.default-page-number}") int page,
            @RequestParam(defaultValue = "${pagination.default-page-size}") int size,
            @RequestParam(defaultValue = "${pagination.default-sort-by}") String sortBy,
            @RequestParam(defaultValue = "${pagination.default-sort-direction}") String sortDir
    ) {
        Sort.Direction direction = sortDir.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));

        return metadataRegistryService.getAll(pageable);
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
