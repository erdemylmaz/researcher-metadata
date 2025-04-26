package com.researchecosystems.researchermetadata.repository;

import com.researchecosystems.researchermetadata.entity.User;
import com.researchecosystems.researchermetadata.model.enums.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, String> {
    Optional<User> findByEmail(String email);

    List<User> findAllByRole(UserRole role);
}
