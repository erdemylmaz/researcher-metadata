package com.researchecosystems.researchermetadata.controller;

import com.researchecosystems.researchermetadata.model.job_application.JobApplicationFormRequest;
import com.researchecosystems.researchermetadata.model.request.ReviewRequest;
import com.researchecosystems.researchermetadata.model.response.job_application.JobApplicationFormResponse;
import com.researchecosystems.researchermetadata.service.FormService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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
    public Page<JobApplicationFormResponse> getAll(
            @RequestParam(defaultValue = "${pagination.default-page-number}") int page,
            @RequestParam(defaultValue = "${pagination.default-page-size}") int size,
            @RequestParam(defaultValue = "${pagination.default-sort-by}") String sortBy,
            @RequestParam(defaultValue = "${pagination.default-sort-direction}") String sortDir
    ) {
        Sort.Direction direction = sortDir.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));

        return formService.getAll(pageable);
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
