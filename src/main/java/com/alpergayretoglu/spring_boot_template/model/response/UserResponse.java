package com.alpergayretoglu.spring_boot_template.model.response;

import com.alpergayretoglu.spring_boot_template.model.enums.UserRole;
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
