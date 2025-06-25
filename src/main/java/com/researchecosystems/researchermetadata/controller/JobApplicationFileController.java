package com.researchecosystems.researchermetadata.controller;

import com.researchecosystems.researchermetadata.model.request.ReviewRequest;
import com.researchecosystems.researchermetadata.model.response.job_application.JobApplicationFileInfoResponse;
import com.researchecosystems.researchermetadata.service.JobApplicationFileService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/cv")
@AllArgsConstructor
public class JobApplicationFileController {
    private JobApplicationFileService jobApplicationFileService;

    @GetMapping
    public Page<JobApplicationFileInfoResponse> getAll(
            @RequestParam(defaultValue = "${pagination.default-page-number}") int page,
            @RequestParam(defaultValue = "${pagination.default-page-size}") int size,
            @RequestParam(defaultValue = "${pagination.default-sort-by}") String sortBy,
            @RequestParam(defaultValue = "${pagination.default-sort-direction}") String sortDir
    ) {
        Sort.Direction direction = sortDir.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));

        return jobApplicationFileService.getAll(pageable);
    }

    @GetMapping("/{jobApplicationFileId}")
    public JobApplicationFileInfoResponse getByFileId(@PathVariable String jobApplicationFileId) {
        return jobApplicationFileService.getByFileId(jobApplicationFileId);
    }

    @PostMapping("/{jobApplicationFileId}/review")
    public JobApplicationFileInfoResponse reviewByFileId(@PathVariable String jobApplicationFileId,
                                                         @RequestBody ReviewRequest body) {
        return jobApplicationFileService.reviewJobApplicationFileById(jobApplicationFileId, body);
    }
}
