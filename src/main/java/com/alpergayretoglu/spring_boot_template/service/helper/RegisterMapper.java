package com.alpergayretoglu.spring_boot_template.service.helper;

import com.alpergayretoglu.spring_boot_template.entity.User;
import com.alpergayretoglu.spring_boot_template.model.response.RegisterResponse;
import com.alpergayretoglu.spring_boot_template.security.JwtService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class RegisterMapper {
    private final JwtService jwtService;

    public RegisterResponse toResponse(User user) {
        return new RegisterResponse(
                user.getId(),
                jwtService.createToken(user.getId())
        );
    }
}
