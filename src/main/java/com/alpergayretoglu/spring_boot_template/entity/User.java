package com.alpergayretoglu.spring_boot_template.entity;

import com.alpergayretoglu.spring_boot_template.model.enums.UserRole;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Table;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class User extends BaseEntity {
    private String email;
    private String passwordEncoded;

    @Enumerated(EnumType.STRING)
    private UserRole role;
}
