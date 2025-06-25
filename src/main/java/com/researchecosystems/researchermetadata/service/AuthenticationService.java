package com.researchecosystems.researchermetadata.service;


import com.researchecosystems.researchermetadata.entity.User;
import com.researchecosystems.researchermetadata.entity.UserJobApplicationInfo;
import com.researchecosystems.researchermetadata.exception.BusinessExceptions;
import com.researchecosystems.researchermetadata.model.enums.UserRole;
import com.researchecosystems.researchermetadata.model.enums.job_application.JobApplicationStateName;
import com.researchecosystems.researchermetadata.model.request.LoginRequest;
import com.researchecosystems.researchermetadata.model.request.RegisterRequest;
import com.researchecosystems.researchermetadata.model.response.LoginResponse;
import com.researchecosystems.researchermetadata.model.response.RegisterResponse;
import com.researchecosystems.researchermetadata.repository.UserJobApplicationInfoRepository;
import com.researchecosystems.researchermetadata.repository.UserRepository;
import com.researchecosystems.researchermetadata.service.mapper.LoginMapper;
import com.researchecosystems.researchermetadata.service.mapper.RegisterMapper;
import lombok.AllArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@AllArgsConstructor
public class AuthenticationService {
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final RegisterMapper registerMapper;
    private final LoginMapper loginMapper;
    private final UserJobApplicationInfoRepository userJobApplicationInfoRepository;

    public RegisterResponse register(RegisterRequest registerRequest) {
        userRepository
                .findByEmail(registerRequest.getEmail())
                .ifPresent(user -> {
                    throw BusinessExceptions.EMAIL_ALREADY_EXISTS;
                });

        User user = new User(
                registerRequest.getEmail(),
                passwordEncoder.encode(registerRequest.getPassword()),
                UserRole.JOB_APPLICANT
        );
        User userEntity = userRepository.save(user);
        UserJobApplicationInfo userJobApplicationInfo = new UserJobApplicationInfo();
        userJobApplicationInfo.setUser(userEntity);
        userJobApplicationInfo.setJobApplicationStateName(JobApplicationStateName.READY_SEND_FORM);
        userJobApplicationInfoRepository.save(userJobApplicationInfo);

        return registerMapper
                .toResponse(userEntity);
    }

    public LoginResponse login(LoginRequest loginRequest) {
        User user = userRepository
                .findByEmail(loginRequest.getEmail())
                .orElseThrow(
                        () -> BusinessExceptions.INVALID_CREDENTIALS
                );

        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPasswordEncoded())) {
            throw BusinessExceptions.INVALID_CREDENTIALS;
        }

        return loginMapper
                .toResponse(user);
    }

    public Optional<User> getAuthenticatedUser() {
        String principal = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        if (principal.equals("anonymousUser")) {
            return Optional.empty();
        }

        return userRepository.findById(principal);
    }
}
