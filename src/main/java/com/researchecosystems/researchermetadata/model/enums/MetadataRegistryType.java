package com.researchecosystems.researchermetadata.model.enums;

import com.researchecosystems.researchermetadata.model.enums.job_application.EducationLevel;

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
                for (EducationLevel educationLevel : EducationLevel.values()) {
                    if (educationLevel.toString().equalsIgnoreCase(value)) {
                        return true;
                    }
                }

                return false;
            default:
                return false;
        }
    }
}
