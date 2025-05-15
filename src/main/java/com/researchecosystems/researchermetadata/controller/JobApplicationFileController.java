package com.researchecosystems.researchermetadata.controller;

import com.researchecosystems.researchermetadata.model.request.ReviewRequest;
import com.researchecosystems.researchermetadata.model.response.job_application.JobApplicationFileInfoResponse;
import com.researchecosystems.researchermetadata.service.JobApplicationFileService;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/cv")
@AllArgsConstructor
public class JobApplicationFileController {
    private JobApplicationFileService jobApplicationFileService;

    @GetMapping
    public List<JobApplicationFileInfoResponse> getAll() {
        return jobApplicationFileService.getAll();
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
