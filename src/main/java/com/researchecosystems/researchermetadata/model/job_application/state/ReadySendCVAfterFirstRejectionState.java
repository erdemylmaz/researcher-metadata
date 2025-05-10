package com.researchecosystems.researchermetadata.model.job_application.state;

import com.researchecosystems.researchermetadata.entity.FileAssociation;
import com.researchecosystems.researchermetadata.entity.FileInfo;
import com.researchecosystems.researchermetadata.entity.JobApplicationCVLog;
import com.researchecosystems.researchermetadata.entity.User;
import com.researchecosystems.researchermetadata.exception.BusinessExceptions;
import com.researchecosystems.researchermetadata.model.enums.FileType;
import com.researchecosystems.researchermetadata.model.enums.job_application.JobApplicationCVStatus;
import com.researchecosystems.researchermetadata.model.enums.job_application.JobApplicationStateName;
import com.researchecosystems.researchermetadata.model.job_application.JobApplicationFormRequest;
import com.researchecosystems.researchermetadata.model.permission.Permission;
import com.researchecosystems.researchermetadata.model.permission.enums.PermissionAction;
import com.researchecosystems.researchermetadata.model.permission.enums.PermissionResource;
import com.researchecosystems.researchermetadata.model.permission.enums.PermissionScope;
import com.researchecosystems.researchermetadata.model.response.FileResponse;
import com.researchecosystems.researchermetadata.model.response.job_application.JobApplicationFormResponse;
import com.researchecosystems.researchermetadata.repository.FileAssociationRepository;
import com.researchecosystems.researchermetadata.repository.FileRepository;
import com.researchecosystems.researchermetadata.repository.JobApplicationCVLogRepository;
import com.researchecosystems.researchermetadata.repository.UserRepository;
import com.researchecosystems.researchermetadata.service.helper.CVMapper;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class ReadySendCVAfterFirstRejectionState extends JobApplicationState {
    private final CVMapper cvMapper;
    private final FileRepository fileRepository;
    private final UserRepository userRepository;
    private final FileAssociationRepository fileAssociationRepository;
    private final JobApplicationCVLogRepository jobApplicationCVLogRepository;

    public ReadySendCVAfterFirstRejectionState(User user,
                                               CVMapper cvMapper,
                                               FileRepository fileRepository,
                                               UserRepository userRepository,
                                               FileAssociationRepository fileAssociationRepository,
                                               JobApplicationCVLogRepository jobApplicationCVLogRepository) {
        super(user);
        this.cvMapper = cvMapper;
        this.fileRepository = fileRepository;
        this.userRepository = userRepository;
        this.fileAssociationRepository = fileAssociationRepository;
        this.jobApplicationCVLogRepository = jobApplicationCVLogRepository;
    }

    public JobApplicationFormResponse handleSendForm(JobApplicationFormRequest request) {
        throw BusinessExceptions.INVALID_STATE_FOR_FORM_SEND;
    }

    public FileResponse handleSendCV(MultipartFile file) {
        FileInfo fileInfo = cvMapper
                .toEntity(file);
        FileAssociation fileAssociation = new FileAssociation();
        fileAssociation.setFileId(fileInfo.getId());
        fileAssociation.setType(FileType.CV);
        fileAssociation.setOwner(getUser());
        fileAssociationRepository.save(fileAssociation);

        Permission permission = Permission.of(
                PermissionAction.CREATE,
                PermissionResource.CV,
                PermissionScope.SELF
        );

        if (!getUser().getRole().hasPermission(permission)) {
            throw BusinessExceptions.UNAUTHORIZED;
        }

        try {
            Path destination = Paths.get(fileInfo.getPath());
            Files.createDirectories(destination.getParent());

            Files.copy(
                    file.getInputStream(),
                    destination
            );
        } catch (IOException e) {
            throw BusinessExceptions.UPLOAD_ERROR;
        }

        fileRepository.save(fileInfo);

        getUser().setJobApplicationStateName(
                JobApplicationStateName.WAIT_CV_ACCEPTANCE_AFTER_FIRST_REJECTION
        );
        userRepository.save(getUser());

        JobApplicationCVLog jobApplicationCVLog = new JobApplicationCVLog();
        jobApplicationCVLog.setFile(fileInfo);
        jobApplicationCVLog.setStatus(JobApplicationCVStatus.WAITING_FOR_ACCEPTANCE);
        jobApplicationCVLogRepository.save(jobApplicationCVLog);

        return cvMapper
                .toResponse(fileInfo);
    }
}
