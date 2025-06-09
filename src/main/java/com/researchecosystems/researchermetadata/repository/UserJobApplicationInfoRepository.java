package com.researchecosystems.researchermetadata.repository;

import com.researchecosystems.researchermetadata.entity.UserJobApplicationInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserJobApplicationInfoRepository extends JpaRepository<UserJobApplicationInfo, String> {
    UserJobApplicationInfo findByUserId(String userId);
}
