package com.researchecosystems.researchermetadata.model.response;

import com.researchecosystems.researchermetadata.model.enums.UserRole;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserResponse {
    private String id;
    private String email;
    private UserRole role;
}
