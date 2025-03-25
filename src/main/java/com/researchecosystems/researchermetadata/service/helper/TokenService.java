package com.researchecosystems.researchermetadata.service.helper;

import com.researchecosystems.researchermetadata.entity.User;
import com.researchecosystems.researchermetadata.security.JwtService;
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
