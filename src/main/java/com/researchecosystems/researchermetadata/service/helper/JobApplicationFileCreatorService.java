package com.researchecosystems.researchermetadata.service.helper;

import com.researchecosystems.researchermetadata.entity.*;
import com.researchecosystems.researchermetadata.exception.BusinessExceptions;
import com.researchecosystems.researchermetadata.model.enums.FileType;
import com.researchecosystems.researchermetadata.model.enums.job_application.ReviewStatus;
import com.researchecosystems.researchermetadata.repository.FileAssociationRepository;
import com.researchecosystems.researchermetadata.repository.JobApplicationFileInfoRepository;
import com.researchecosystems.researchermetadata.repository.JobApplicationFileReviewRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
@AllArgsConstructor
public class JobApplicationFileCreatorService {
    private final FileAssociationRepository fileAssociationRepository;
    private final JobApplicationFileInfoRepository jobApplicationFileInfoRepository;
    private final JobApplicationFileReviewRepository jobApplicationFileReviewRepository;

    public JobApplicationFileInfo createJobApplicationFileInfo(User user, FileInfo fileInfo) {
        FileAssociation fileAssociation = new FileAssociation();
        fileAssociation.setFileInfo(fileInfo);
        fileAssociation.setType(FileType.CV);
        fileAssociation.setOwner(user);
        fileAssociationRepository.save(fileAssociation);

        JobApplicationFileInfo jobApplicationFileInfo = new JobApplicationFileInfo();
        jobApplicationFileInfo.setFileInfo(fileInfo);
        jobApplicationFileInfo.setFileAssociation(fileAssociation);
        jobApplicationFileInfoRepository.save(jobApplicationFileInfo);


        JobApplicationFileReview review = new JobApplicationFileReview();
        review.setJobApplicationFileInfo(jobApplicationFileInfo);
        review.setStatus(ReviewStatus.WAITING_FOR_ACCEPTANCE);
        jobApplicationFileReviewRepository.save(review);

        return jobApplicationFileInfo;
    }

    public void saveFileToSystem(MultipartFile file, String path) {
        try {
            Path destination = Paths.get(path);
            Files.createDirectories(destination.getParent());

            Files.copy(
                    file.getInputStream(),
                    destination
            );
        } catch (IOException e) {
            throw BusinessExceptions.UPLOAD_ERROR;
        }
    }
}
