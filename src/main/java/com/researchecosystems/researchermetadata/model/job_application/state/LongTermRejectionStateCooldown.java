package com.researchecosystems.researchermetadata.model.job_application.state;

import com.researchecosystems.researchermetadata.config.JobApplicationConfig;
import com.researchecosystems.researchermetadata.entity.*;
import com.researchecosystems.researchermetadata.exception.BusinessExceptions;
import com.researchecosystems.researchermetadata.model.enums.FileType;
import com.researchecosystems.researchermetadata.model.enums.job_application.JobApplicationCVStatus;
import com.researchecosystems.researchermetadata.model.enums.job_application.JobApplicationFormStatus;
import com.researchecosystems.researchermetadata.model.job_application.JobApplicationFormRequest;
import com.researchecosystems.researchermetadata.model.response.FileResponse;
import com.researchecosystems.researchermetadata.model.response.job_application.JobApplicationFormResponse;
import com.researchecosystems.researchermetadata.repository.*;
import com.researchecosystems.researchermetadata.service.helper.JobApplicationFormMapper;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public class LongTermRejectionState extends JobApplicationState {
    private final JobApplicationConfig jobApplicationConfig;
    private final JobApplicationFormMapper jobApplicationFormMapper;
    private final JobApplicationFormRepository jobApplicationFormRepository;
    private final UserRepository userRepository;
    private final JobApplicationFormLogRepository jobApplicationFormLogRepository;
    private final FileRepository fileRepository;
    private final FileAssociationRepository fileAssociationRepository;
    private final JobApplicationCVLogRepository jobApplicationCVLogRepository;

    public LongTermRejectionState(User user,
                                  JobApplicationConfig jobApplicationConfig,
                                  JobApplicationFormMapper jobApplicationFormMapper,
                                  JobApplicationFormRepository jobApplicationFormRepository,
                                  UserRepository userRepository,
                                  JobApplicationFormLogRepository jobApplicationFormLogRepository,
                                  FileRepository fileRepository,
                                  FileAssociationRepository fileAssociationRepository,
                                  JobApplicationCVLogRepository jobApplicationCVLogRepository) {
        super(user);
        this.jobApplicationConfig = jobApplicationConfig;
        this.jobApplicationFormMapper = jobApplicationFormMapper;
        this.jobApplicationFormRepository = jobApplicationFormRepository;
        this.userRepository = userRepository;
        this.jobApplicationFormLogRepository = jobApplicationFormLogRepository;
        this.fileRepository = fileRepository;
        this.fileAssociationRepository = fileAssociationRepository;
        this.jobApplicationCVLogRepository = jobApplicationCVLogRepository;
    }

    public JobApplicationFormResponse handleSendForm(JobApplicationFormRequest request) {
        long latestRejectionTime = -1;

        List<JobApplicationForm> userForms = jobApplicationFormRepository
                .findAllByOwnerIdOrderByCreatedDateDesc(
                        getUser().getId()
                );

        if (userForms != null) {
            for (JobApplicationForm form : userForms) {
                JobApplicationFormLog log = jobApplicationFormLogRepository
                        .findByJobApplicationFormId(form.getId());
                if (log.getStatus().equals(JobApplicationFormStatus.REJECTED)) {
                    latestRejectionTime = Math.max(latestRejectionTime, log.getStatusChangeEpoch());
                }
            }
        }

        List<FileInfo> userFiles = fileRepository.findAllByOwnerIdOrderByCreatedAtDesc(getUser().getId());

        if (userFiles != null) {
            for (FileInfo fileInfo : userFiles) {
                FileAssociation fileAssociation = fileAssociationRepository
                        .findByFileId(fileInfo.getId());
                if (fileAssociation.getType().equals(FileType.CV)) {
                    JobApplicationCVLog cvLog = jobApplicationCVLogRepository.findByFileId(fileInfo.getId());
                    if (cvLog.getStatus().equals(JobApplicationCVStatus.REJECTED)) {
                        latestRejectionTime = Math.max(latestRejectionTime, cvLog.getStatusChangeEpoch());
                    }
                }
            }
        }

        if (latestRejectionTime == 0) {
            throw BusinessExceptions.INVALID_STATE_FOR_FORM_SEND;
        }

        long currentTime = System.currentTimeMillis();
        long elapsedTimeSinceRejection = currentTime - latestRejectionTime;

        if (elapsedTimeSinceRejection >= jobApplicationConfig.getSecondRejectionWaitTimeMs()) {
            ReadySendFormState readySendFormState = new ReadySendFormState(
                    getUser(),
                    jobApplicationFormMapper,
                    jobApplicationFormRepository,
                    userRepository,
                    jobApplicationFormLogRepository
            );
            return readySendFormState.handleSendForm(request);
        }

        throw BusinessExceptions.INVALID_STATE_FOR_FORM_SEND;
    }

    public FileResponse handleSendCV(MultipartFile file) {
        throw BusinessExceptions.INVALID_STATE_FOR_CV_SEND;
    }

}
