package com.researchecosystems.researchermetadata.controller;

import com.researchecosystems.researchermetadata.model.response.job_application.JobApplicationFileInfoResponse;
import com.researchecosystems.researchermetadata.service.CVService;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/cv")
@AllArgsConstructor
public class CVController {
    private CVService cvService;

    @GetMapping
    public List<JobApplicationFileInfoResponse> getAll() {
        return cvService.getAll();
    }

    @GetMapping("/{fileId}")
    public JobApplicationFileInfoResponse getByFileId(@PathVariable String fileId) {
        return cvService.getByFileId(fileId);
    }

    @PutMapping("/{fileId}/deny")
    public JobApplicationFileInfoResponse denyByFileId(@PathVariable String fileId) {
        return cvService.denyByFileId(fileId);
    }

    @PutMapping("/{fileId}/approve")
    public JobApplicationFileInfoResponse approveByFileId(@PathVariable String fileId) {
        return cvService.approveByFileId(fileId);
    }
}
