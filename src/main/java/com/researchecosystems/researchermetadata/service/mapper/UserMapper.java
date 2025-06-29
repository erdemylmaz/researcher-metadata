package com.researchecosystems.researchermetadata.service.mapper;

import com.researchecosystems.researchermetadata.entity.User;
import com.researchecosystems.researchermetadata.entity.UserJobApplicationInfo;
import com.researchecosystems.researchermetadata.exception.BusinessExceptions;
import com.researchecosystems.researchermetadata.model.enums.UserRole;
import com.researchecosystems.researchermetadata.model.response.JobApplicantUserResponse;
import com.researchecosystems.researchermetadata.model.response.UserResponse;
import com.researchecosystems.researchermetadata.repository.UserJobApplicationInfoRepository;
import org.springframework.stereotype.Service;

@Service
public class UserMapper {
    private final UserJobApplicationInfoRepository userJobApplicationInfoRepository;

    public UserMapper(UserJobApplicationInfoRepository userJobApplicationInfoRepository) {
        this.userJobApplicationInfoRepository = userJobApplicationInfoRepository;
    }

    public UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getRole()
        );
    }

    public JobApplicantUserResponse toJobApplicantUserResponse(User user) {
        if (!user.getRole().equals(UserRole.JOB_APPLICANT)) {
            throw BusinessExceptions.INCOMPATIBLE_USER_ROLE;
        }

        UserJobApplicationInfo userJobApplicationInfo = userJobApplicationInfoRepository
                .findByUserId(
                        user.getId()
                );

        return new JobApplicantUserResponse(
                toResponse(user),
                userJobApplicationInfo.getJobApplicationStateName()
        );
    }
}
