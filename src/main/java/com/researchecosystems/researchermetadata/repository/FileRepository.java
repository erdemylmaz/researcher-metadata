package com.researchecosystems.researchermetadata.repository;

import com.researchecosystems.researchermetadata.entity.FileInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FileRepository extends JpaRepository<FileInfo, String> {
}
