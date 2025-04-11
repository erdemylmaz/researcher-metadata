package com.researchecosystems.researchermetadata.model.enums;

import java.util.List;

public enum MetadataRegistryType {
    STRING,
    POSITIVE_INTEGER,
    EDUCATION;

    public boolean isValidValue(Object obj) {
        switch (this) {
            case STRING:
                return obj instanceof String;
            case POSITIVE_INTEGER:
                return obj instanceof Integer
                        && (Integer) obj > 0;
            case EDUCATION:
                List<String> possibleEducationValues = List.of(
                        "Bachelor",
                        "Master",
                        "PhD"
                );

                return obj instanceof String && possibleEducationValues.contains(obj);
            default:
                return false;
        }
    }
}
