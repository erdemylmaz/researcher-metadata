package com.researchecosystems.researchermetadata.controller;

import com.researchecosystems.researchermetadata.model.job_application.JobApplicationFormRequest;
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

    @PutMapping("/{formId}/deny")
    public JobApplicationFormResponse denyFormById(@PathVariable String formId) {
        return formService.denyFormById(formId);
    }

    @PutMapping("/{formId}/approve")
    public JobApplicationFormResponse approveFormById(@PathVariable String formId) {
        return formService.approveFormById(formId);
    }
}
