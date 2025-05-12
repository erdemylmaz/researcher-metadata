package com.researchecosystems.researchermetadata.model.enums;

import com.researchecosystems.researchermetadata.model.enums.job_application.EducationLevel;

import java.util.List;

public enum MetadataRegistryType {
    STRING,
    POSITIVE_INTEGER,
    INTEGER,
    EDUCATION_LEVEL;

    public boolean isValidValue(String value) {
        switch (this) {
            case STRING:
                return true;
            case INTEGER:
                try {
                    Integer.parseInt(value);
                    return true;
                } catch (NumberFormatException e) {
                    return false;
                }
            case POSITIVE_INTEGER:
                try {
                    return Integer.parseInt(value) > 0;
                } catch (NumberFormatException e) {
                    return false;
                }
            case EDUCATION_LEVEL:
                List<EducationLevel> possibleEducationValues = List.of(
                        EducationLevel.values()
                );

                return possibleEducationValues.contains(
                        EducationLevel.valueOf(value)
                );
            default:
                return false;
        }
    }
}
