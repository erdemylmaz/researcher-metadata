package com.alpergayretoglu.spring_boot_template.service;


import com.alpergayretoglu.spring_boot_template.entity.User;
import com.alpergayretoglu.spring_boot_template.exception.BusinessExceptions;
import com.alpergayretoglu.spring_boot_template.model.enums.UserRole;
import com.alpergayretoglu.spring_boot_template.model.request.LoginRequest;
import com.alpergayretoglu.spring_boot_template.model.request.RegisterRequest;
import com.alpergayretoglu.spring_boot_template.model.response.LoginResponse;
import com.alpergayretoglu.spring_boot_template.model.response.RegisterResponse;
import com.alpergayretoglu.spring_boot_template.repository.UserRepository;
import com.alpergayretoglu.spring_boot_template.service.helper.LoginMapper;
import com.alpergayretoglu.spring_boot_template.service.helper.RegisterMapper;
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
