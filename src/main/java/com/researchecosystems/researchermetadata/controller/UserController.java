package com.researchecosystems.researchermetadata.controller;

import com.researchecosystems.researchermetadata.model.response.JobApplicantUserResponse;
import com.researchecosystems.researchermetadata.model.response.UserResponse;
import com.researchecosystems.researchermetadata.service.UserService;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/user")
@AllArgsConstructor
public class UserController {
    private final UserService userService;

    @GetMapping("/{userId}")
    public UserResponse getUser(@PathVariable String userId) {
        return userService.getUser(userId);
    }

    @GetMapping("/me")
    public UserResponse getCurrentUser() {
        return userService.getCurrentUser();
    }

    @GetMapping("/state")
    public JobApplicantUserResponse getJobApplicantStateInfo() {
        return userService.getJobApplicantStateInfo();
    }
}
