package com.alpergayretoglu.spring_boot_template.service.helper;

import com.alpergayretoglu.spring_boot_template.entity.User;
import com.alpergayretoglu.spring_boot_template.security.JwtService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class TokenService {
    private final JwtService jwtService;

    public String getTokenFor(User user) {
        return jwtService.createToken(user.getId());
    }
}
