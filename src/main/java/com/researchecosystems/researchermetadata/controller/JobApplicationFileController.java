package com.researchecosystems.researchermetadata.controller;

import com.researchecosystems.researchermetadata.model.request.ReviewRequest;
import com.researchecosystems.researchermetadata.model.response.job_application.JobApplicationFileInfoResponse;
import com.researchecosystems.researchermetadata.service.CVService;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/cv")
@AllArgsConstructor
public class JobApplicationFileController {
    private CVService cvService;

    @GetMapping
    public List<JobApplicationFileInfoResponse> getAll() {
        return cvService.getAll();
    }

    @GetMapping("/{jobApplicationFileId}")
    public JobApplicationFileInfoResponse getByFileId(@PathVariable String jobApplicationFileId) {
        return cvService.getByFileId(jobApplicationFileId);
    }

    @PostMapping("/{jobApplicationFileId}/review")
    public JobApplicationFileInfoResponse reviewByFileId(@PathVariable String jobApplicationFileId,
                                                         @RequestBody ReviewRequest body) {
        return cvService.reviewCV(jobApplicationFileId, body);
    }
}
