package com.alpergayretoglu.spring_boot_template.service.helper;

import com.alpergayretoglu.spring_boot_template.entity.User;
import com.alpergayretoglu.spring_boot_template.model.response.LoginResponse;
import com.alpergayretoglu.spring_boot_template.security.JwtService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class LoginMapper {
    private final JwtService jwtService;

    public LoginResponse toResponse(User user) {
        return new LoginResponse(
                user.getId(),
                jwtService.createToken(user.getId())
        );
    }
}
