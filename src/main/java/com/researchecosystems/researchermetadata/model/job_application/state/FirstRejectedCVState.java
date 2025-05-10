package com.researchecosystems.researchermetadata.model.job_application.state;

import com.researchecosystems.researchermetadata.config.JobApplicationConfig;
import com.researchecosystems.researchermetadata.entity.FileAssociation;
import com.researchecosystems.researchermetadata.entity.FileInfo;
import com.researchecosystems.researchermetadata.entity.JobApplicationCVLog;
import com.researchecosystems.researchermetadata.entity.User;
import com.researchecosystems.researchermetadata.exception.BusinessExceptions;
import com.researchecosystems.researchermetadata.model.enums.FileType;
import com.researchecosystems.researchermetadata.model.enums.job_application.JobApplicationCVStatus;
import com.researchecosystems.researchermetadata.model.job_application.JobApplicationFormRequest;
import com.researchecosystems.researchermetadata.model.response.FileResponse;
import com.researchecosystems.researchermetadata.model.response.job_application.JobApplicationFormResponse;
import com.researchecosystems.researchermetadata.repository.FileAssociationRepository;
import com.researchecosystems.researchermetadata.repository.FileRepository;
import com.researchecosystems.researchermetadata.repository.JobApplicationCVLogRepository;
import com.researchecosystems.researchermetadata.repository.UserRepository;
import com.researchecosystems.researchermetadata.service.helper.CVMapper;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public class FirstRejectedCVState extends JobApplicationState {
    private final CVMapper cvMapper;
    private final JobApplicationConfig jobApplicationConfig;
    private final JobApplicationCVLogRepository jobApplicationCVLogRepository;
    private final FileRepository fileRepository;
    private final FileAssociationRepository fileAssociationRepository;
    private final UserRepository userRepository;

    public FirstRejectedCVState(User user,
                                CVMapper cvMapper,
                                JobApplicationConfig jobApplicationConfig,
                                JobApplicationCVLogRepository jobApplicationCVLogRepository,
                                FileRepository fileRepository,
                                FileAssociationRepository fileAssociationRepository,
                                UserRepository userRepository) {
        super(user);
        this.cvMapper = cvMapper;
        this.jobApplicationConfig = jobApplicationConfig;
        this.jobApplicationCVLogRepository = jobApplicationCVLogRepository;
        this.fileRepository = fileRepository;
        this.fileAssociationRepository = fileAssociationRepository;
        this.userRepository = userRepository;
    }

    public JobApplicationFormResponse handleSendForm(JobApplicationFormRequest request) {
        throw BusinessExceptions.INVALID_STATE_FOR_FORM_SEND;
    }

    public FileResponse handleSendCV(MultipartFile file) {
        List<FileInfo> userFiles = fileRepository
                .findAllByOwnerIdOrderByCreatedAtDesc(
                        getUser().getId()
                );
        if (userFiles.isEmpty()) {
            throw BusinessExceptions.INVALID_STATE_FOR_CV_SEND;
        }

        FileInfo lastUploadedCVFile = null;
        for (FileInfo fileInfo : userFiles) {
            FileAssociation fileAssociation = fileAssociationRepository
                    .findByFileId(fileInfo.getId());
            if (fileAssociation.getType().equals(FileType.CV)) {
                lastUploadedCVFile = fileInfo;
                break;
            }
        }

        if (lastUploadedCVFile == null) {
            throw BusinessExceptions.INVALID_STATE_FOR_CV_SEND;
        }

        JobApplicationCVLog cvLog = jobApplicationCVLogRepository
                .findByFileId(lastUploadedCVFile.getId());
        if (cvLog.getStatus().equals(JobApplicationCVStatus.REJECTED)) {
            long rejectionTime = cvLog.getStatusChangeEpoch();
            long elapsedTimeSinceRejected = System.currentTimeMillis() - rejectionTime;

            if (elapsedTimeSinceRejected >= jobApplicationConfig.getFirstRejectionWaitTimeMs()) {
                ReadySendCVAfterFirstRejectionState readySendCVAfterFirstRejectionState = new ReadySendCVAfterFirstRejectionState(getUser(),
                        cvMapper,
                        fileRepository,
                        userRepository,
                        fileAssociationRepository,
                        jobApplicationCVLogRepository
                );
                return readySendCVAfterFirstRejectionState.handleSendCV(file);
            }

            throw BusinessExceptions.INVALID_STATE_FOR_CV_SEND;
        }

        throw BusinessExceptions.INVALID_STATE_FOR_CV_SEND;
    }
}
