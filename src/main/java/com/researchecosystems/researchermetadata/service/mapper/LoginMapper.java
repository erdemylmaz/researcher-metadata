package com.researchecosystems.researchermetadata.service.mapper;

import com.researchecosystems.researchermetadata.entity.User;
import com.researchecosystems.researchermetadata.model.response.LoginResponse;
import com.researchecosystems.researchermetadata.security.JwtService;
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
