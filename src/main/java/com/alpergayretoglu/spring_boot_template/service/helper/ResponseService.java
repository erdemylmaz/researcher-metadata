package com.alpergayretoglu.spring_boot_template.service.helper;

import com.alpergayretoglu.spring_boot_template.entity.User;
import com.alpergayretoglu.spring_boot_template.model.response.LoginResponse;
import com.alpergayretoglu.spring_boot_template.model.response.RegisterResponse;
import com.alpergayretoglu.spring_boot_template.model.response.UserResponse;
import com.alpergayretoglu.spring_boot_template.security.JwtService;
import org.springframework.stereotype.Service;

@Service
public class ResponseService {
    private final JwtService jwtService;

    public ResponseService(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    public UserResponse createUserResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getRole()
        );
    }

    public RegisterResponse createRegisterResponse(User user) {
        return new RegisterResponse(
                user.getId(),
                jwtService.createToken(user.getId())
        );
    }

    public LoginResponse createLoginResponse(User user) {
        return new LoginResponse(
                user.getId(),
                jwtService.createToken(user.getId())
        );
    }
}
