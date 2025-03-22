package com.alpergayretoglu.spring_boot_template.service;

import com.alpergayretoglu.spring_boot_template.entity.User;
import com.alpergayretoglu.spring_boot_template.exception.BusinessExceptions;
import com.alpergayretoglu.spring_boot_template.model.response.UserResponse;
import com.alpergayretoglu.spring_boot_template.repository.UserRepository;
import com.alpergayretoglu.spring_boot_template.service.helper.UserMapper;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class UserService {
    private final AuthenticationService authenticationService;
    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public UserResponse getUser(String userId) {
        User user = userRepository
                .findById(userId)
                .orElseThrow(
                        () -> BusinessExceptions.USER_NOT_FOUND
                );

        return userMapper
                .toResponse(user);
    }

    public UserResponse getCurrentUser() {
        User currentUser = authenticationService
                .getAuthenticatedUser()
                .orElseThrow(
                        () -> BusinessExceptions.ACCOUNT_MISSING
                );

        return userMapper
                .toResponse(currentUser);
    }
}
