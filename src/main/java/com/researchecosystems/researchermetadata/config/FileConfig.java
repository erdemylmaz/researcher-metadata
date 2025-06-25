package com.researchecosystems.researchermetadata.config;

import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
@NoArgsConstructor
@Getter
public class FileConfig {
    @Value("${file.upload.root-path}")
    private String root;

    @Value("${file.test.root-path}")
    private String testRoot;
}
