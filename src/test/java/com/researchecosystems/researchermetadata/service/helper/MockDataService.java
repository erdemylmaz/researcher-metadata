package com.researchecosystems.researchermetadata.service.helper;

import com.researchecosystems.researchermetadata.entity.*;
import com.researchecosystems.researchermetadata.model.enums.FileType;
import com.researchecosystems.researchermetadata.model.enums.UserRole;
import com.researchecosystems.researchermetadata.model.enums.job_application.EducationLevel;
import com.researchecosystems.researchermetadata.model.enums.job_application.JobApplicationStateName;
import com.researchecosystems.researchermetadata.model.enums.job_application.ReviewStatus;
import com.researchecosystems.researchermetadata.repository.*;
import com.researchecosystems.researchermetadata.service.mapper.FileMapper;
import lombok.AllArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;

@Service
@AllArgsConstructor
public class MockDataService {
    private final PasswordEncoder passwordEncoder;
    private final JobApplicationFormRepository jobApplicationFormRepository;
    private final FileMapper fileMapper;
    private final FileRepository fileRepository;
    private final FileAssociationRepository fileAssociationRepository;
    private final JobApplicationFileInfoRepository jobApplicationFileInfoRepository;
    private final UserRepository userRepository;
    private final JobApplicationFormReviewRepository jobApplicationFormReviewRepository;
    private final JobApplicationFileReviewRepository jobApplicationFileReviewRepository;
    private final UserJobApplicationInfoRepository userJobApplicationInfoRepository;

    @PostConstruct
    public void init() {
//        generateMockData();
    }

    public void generateMockData() {
        try {
            System.out.println("### Generating Mock Data ###");
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            System.out.println("Sleeping interrupted");
        }
        for (JobApplicationStateName stateName : JobApplicationStateName.values()) {
            User jobApplicantUser = generateJobApplicantUser(stateName);
        }
    }

    public User generateJobApplicantUser(JobApplicationStateName stateName) {
        User user = new User();
        user.setRole(UserRole.JOB_APPLICANT);
        user.setEmail(
                String.format(
                        "job_applicant_%s@researcher.com",
                        stateName.toString().toLowerCase()
                )
        );
        String password = String.format(
                "job_applicant_%s_password",
                stateName.toString().toLowerCase()
        );
        String passwordEncoded = passwordEncoder.encode(password);

        user.setPasswordEncoded(passwordEncoded);
        user = userRepository.save(user);
        System.out.println(userToSQL(user));

        UserJobApplicationInfo userJobApplicationInfo = new UserJobApplicationInfo();
        userJobApplicationInfo.setUser(user);
        userJobApplicationInfo.setJobApplicationStateName(stateName);
        userJobApplicationInfo = userJobApplicationInfoRepository.save(userJobApplicationInfo);
        System.out.println(userJobApplicationInfoToSQL(userJobApplicationInfo));

        JobApplicationForm mockForm;
        JobApplicationFileInfo mockFileInfo;

        switch (stateName) {
            case READY_SEND_FORM:
                break;
            case WAIT_FORM_ACCEPTANCE:
                mockForm = generateJobApplicantForm(user, ReviewStatus.WAITING_FOR_ACCEPTANCE);
                break;
            case LONG_TERM_REJECTION_COOLDOWN:
                // Mock Data Scenario: Passed form part but rejected on cv part.
                mockForm = generateJobApplicantForm(user, ReviewStatus.APPROVED);
                mockFileInfo = generateJobApplicationFileInfo(user, ReviewStatus.REJECTED);
                mockFileInfo = generateJobApplicationFileInfo(user, ReviewStatus.REJECTED);
                break;
            case READY_SEND_CV:
                mockForm = generateJobApplicantForm(user, ReviewStatus.APPROVED);
                break;
            case WAIT_CV_ACCEPTANCE:
                mockForm = generateJobApplicantForm(user, ReviewStatus.APPROVED);
                mockFileInfo = generateJobApplicationFileInfo(user, ReviewStatus.WAITING_FOR_ACCEPTANCE);
                break;
            case CV_REJECTION_COOLDOWN:
                mockForm = generateJobApplicantForm(user, ReviewStatus.APPROVED);
                mockFileInfo = generateJobApplicationFileInfo(user, ReviewStatus.REJECTED);
                break;
            case READY_SEND_CV_AFTER_FIRST_REJECTION:
                mockForm = generateJobApplicantForm(user, ReviewStatus.APPROVED);
                mockFileInfo = generateJobApplicationFileInfo(user, ReviewStatus.REJECTED);
                break;
            case WAIT_CV_ACCEPTANCE_AFTER_FIRST_REJECTION:
                mockForm = generateJobApplicantForm(user, ReviewStatus.APPROVED);
                mockFileInfo = generateJobApplicationFileInfo(user, ReviewStatus.REJECTED);
                mockFileInfo = generateJobApplicationFileInfo(user, ReviewStatus.WAITING_FOR_ACCEPTANCE);
                break;
            case COMPLETED:
                mockForm = generateJobApplicantForm(user, ReviewStatus.APPROVED);
                mockFileInfo = generateJobApplicationFileInfo(user, ReviewStatus.APPROVED);
                break;
        }

        return user;
    }

    public JobApplicationForm generateJobApplicantForm(User user, ReviewStatus reviewStatus) {
        JobApplicationForm form = new JobApplicationForm();
        form.setName(user.getEmail());

        int randomEducationLevelIndex = (int) Math.floor(Math.random() * EducationLevel.values().length);
        form.setEducationLevel(
                EducationLevel.values()[randomEducationLevelIndex]
        );
        form.setExternalApiId(user.getEmail());
        form.setAssociatedSchoolName("RANDOM_SCHOOL_NAME");
        form.setOwner(user);
        form = jobApplicationFormRepository.save(form);
        System.out.println(formToSQL(form));

        JobApplicationFormReview review = new JobApplicationFormReview();
        if (reviewStatus.equals(ReviewStatus.REJECTED)) {
            review.setMessage("Sorry, rejected!");
        }
        review.setStatus(reviewStatus);
        review.setJobApplicationForm(form);
        review.setStatusChangeEpoch(System.currentTimeMillis());
        review = jobApplicationFormReviewRepository.save(review);
        System.out.println(formReviewToSQL(review));

        return form;
    }

    public JobApplicationFileInfo generateJobApplicationFileInfo(User user, ReviewStatus reviewStatus) {
        FileInfo fileInfo = new FileInfo();
        String fileName = String.format(
                "MOCK_DATA_%s.txt",
                user.getEmail().split("@")[0]
        );
        fileInfo.setName(fileName);
        fileInfo.setPath(
                fileMapper
                        .getFilePath(fileName)
        );
        fileInfo.setTitle(
                fileName.split("\\.")[0]
        );
        fileInfo.setSize(0);
        fileInfo = fileRepository.save(fileInfo);
        System.out.println(fileInfoToSQL(fileInfo));

        FileAssociation association = new FileAssociation();
        association.setFileInfo(fileInfo);
        association.setType(FileType.CV);
        association.setOwner(user);
        association = fileAssociationRepository.save(association);
        System.out.println(fileAssociationToSQL(association));

        JobApplicationFileInfo jobApplicationFileInfo = new JobApplicationFileInfo();
        jobApplicationFileInfo.setFileInfo(fileInfo);
        jobApplicationFileInfo.setFileAssociation(association);
        jobApplicationFileInfo = jobApplicationFileInfoRepository.save(jobApplicationFileInfo);
        System.out.println(jobApplicationFileInfoToSQL(jobApplicationFileInfo));

        JobApplicationFileReview review = new JobApplicationFileReview();
        review.setJobApplicationFileInfo(jobApplicationFileInfo);
        review.setStatus(reviewStatus);
        if (reviewStatus.equals(ReviewStatus.REJECTED)) {
            review.setMessage("Sorry, rejected!");
        }
        review.setStatusChangeEpoch(System.currentTimeMillis());
        review = jobApplicationFileReviewRepository.save(review);
        System.out.println(fileReviewToSQL(review));

        return jobApplicationFileInfo;
    }

    private String userToSQL(User user) {
        return String.format(
                "INSERT INTO users (id, created_date, modified_date, email, password_encoded, role) VALUES ('%s', now(), now(), '%s', '%s', '%s');",
                user.getId(),
                user.getEmail(),
                user.getPasswordEncoded(),
                user.getRole()
        );
    }

    private String userJobApplicationInfoToSQL(UserJobApplicationInfo userJobApplicationInfo) {
        return String.format(
                "INSERT INTO user_job_application_info (id, created_date, modified_date, user_id, job_application_state_name, last_rejection_time) VALUES ('%s', now(), now(), '%s', '%s', (EXTRACT(EPOCH FROM now()) * 1000)::BIGINT);",
                userJobApplicationInfo.getId(),
                userJobApplicationInfo.getUser().getId(),
                userJobApplicationInfo.getJobApplicationStateName()
        );
    }

    private String formToSQL(JobApplicationForm form) {
        return String.format(
                "INSERT INTO job_application_form (id, created_date, modified_date, name, associated_school_name, external_api_id, education_level, owner_id) VALUES ('%s', now(), now(), '%s', '%s', '%s', '%s', '%s');",
                form.getId(),
                form.getName(),
                form.getAssociatedSchoolName(),
                form.getEducationLevel(),
                form.getEducationLevel(),
                form.getOwner().getId()
        );
    }

    private String formReviewToSQL(JobApplicationFormReview review) {
        return String.format(
                "INSERT INTO job_application_form_review (id, created_date, modified_date, job_application_form_id, status, message, status_change_epoch) VALUES ('%s', now(), now(), '%s', '%s', '%s', (EXTRACT(EPOCH FROM now()) * 1000)::BIGINT);",
                review.getId(),
                review.getJobApplicationForm().getId(),
                review.getStatus(),
                review.getMessage()
        );
    }

    private String fileInfoToSQL(FileInfo fileInfo) {
        return String.format(
                "INSERT INTO file_info (id, created_date, modified_date, name, title, path, size) VALUES ('%s', now(), now(), '%s', '%s', '%s', %d);",
                fileInfo.getId(),
                fileInfo.getName(),
                fileInfo.getTitle(),
                fileInfo.getPath(),
                fileInfo.getSize()
        );
    }

    private String fileAssociationToSQL(FileAssociation fileAssociation) {
        return String.format(
                "INSERT INTO file_association (id, created_date, modified_date, file_info_id, type, owner_id) VALUES ('%s', now(), now(), '%s', '%s', '%s');",
                fileAssociation.getId(),
                fileAssociation.getFileInfo().getId(),
                fileAssociation.getType(),
                fileAssociation.getOwner().getId()
        );
    }

    private String jobApplicationFileInfoToSQL(JobApplicationFileInfo jobApplicationFileInfo) {
        return String.format(
                "INSERT INTO job_application_file_info (id, created_date, modified_date, file_id, file_association_id) VALUES ('%s', now(), now(), '%s', '%s');",
                jobApplicationFileInfo.getId(),
                jobApplicationFileInfo.getFileInfo().getId(),
                jobApplicationFileInfo.getFileAssociation().getId()
        );
    }

    private String fileReviewToSQL(JobApplicationFileReview review) {
        return String.format(
                "INSERT INTO job_application_file_review (id, created_date, modified_date, job_application_file_info_id, status, message, status_change_epoch) VALUES ('%s', now(), now(), '%s', '%s', '%s', (EXTRACT(EPOCH FROM now()) * 1000)::BIGINT);",
                review.getId(),
                review.getJobApplicationFileInfo().getId(),
                review.getStatus(),
                review.getMessage()
        );
    }
}
