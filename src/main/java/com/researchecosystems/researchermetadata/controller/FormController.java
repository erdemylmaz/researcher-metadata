package com.researchecosystems.researchermetadata.controller;

import com.researchecosystems.researchermetadata.model.job_application.JobApplicationFormRequest;
import com.researchecosystems.researchermetadata.model.request.ReviewRequest;
import com.researchecosystems.researchermetadata.model.response.job_application.JobApplicationFormResponse;
import com.researchecosystems.researchermetadata.service.FormService;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/form")
@AllArgsConstructor
public class FormController {
    private final FormService formService;

    @PostMapping
    public JobApplicationFormResponse submitForm(@RequestBody JobApplicationFormRequest formRequest) {
        return formService.submitForm(formRequest);
    }

    @GetMapping
    public List<JobApplicationFormResponse> getAll() {
        return formService.getAll();
    }

    @GetMapping("/{formId}")
    public JobApplicationFormResponse getFormById(@PathVariable String formId) {
        return formService.getFormById(formId);
    }

    @PostMapping("/{formId}/review")
    public JobApplicationFormResponse reviewFormById(@PathVariable String formId,
                                                     @RequestBody ReviewRequest body) {
        return formService.reviewForm(formId, body);
    }
}
