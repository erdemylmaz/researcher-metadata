package com.researchecosystems.researchermetadata.controller;

import com.researchecosystems.researchermetadata.model.request.LoginRequest;
import com.researchecosystems.researchermetadata.model.request.RegisterRequest;
import com.researchecosystems.researchermetadata.model.response.LoginResponse;
import com.researchecosystems.researchermetadata.model.response.RegisterResponse;
import com.researchecosystems.researchermetadata.service.AuthenticationService;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@CrossOrigin(origins = {"*"}, maxAge = 3600)
@RestController
@RequestMapping("/auth")
@AllArgsConstructor
public class AuthenticationController {
    private final AuthenticationService authenticationService;

    @PostMapping("/register")
    public RegisterResponse register(@Valid @RequestBody RegisterRequest registerRequest) {
        return authenticationService.register(registerRequest);
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest loginRequest) {
        return authenticationService.login(loginRequest);
    }
}
