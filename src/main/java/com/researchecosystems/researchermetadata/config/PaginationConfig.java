package com.researchecosystems.researchermetadata.config;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
@Getter
public class PaginationConfig {
    @Value("${pagination.default-page-size}")
    private int defaultPageSize;

    @Value("${pagination.default-page-number}")
    private int defaultPageNumber;

    @Value("${pagination.default-sort-by}")
    private String defaultSortBy;

    @Value("${pagination.default-sort-direction}")
    private String defaultSortDirection;
}
