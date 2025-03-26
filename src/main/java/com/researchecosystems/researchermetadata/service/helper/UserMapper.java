package com.researchecosystems.researchermetadata.service.helper;

import com.researchecosystems.researchermetadata.entity.User;
import com.researchecosystems.researchermetadata.model.response.UserResponse;
import org.springframework.stereotype.Service;

@Service
public class UserMapper {
    public UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getRole()
        );
    }
}
