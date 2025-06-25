package com.researchecosystems.researchermetadata.service.mapper;

import com.researchecosystems.researchermetadata.entity.User;
import com.researchecosystems.researchermetadata.model.response.RegisterResponse;
import com.researchecosystems.researchermetadata.security.JwtService;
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
