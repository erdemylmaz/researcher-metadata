package com.researchecosystems.researchermetadata.model.enums;

import java.util.List;

public enum MetadataRegistryType {
    STRING,
    POSITIVE_INTEGER,
    INTEGER,
    EDUCATION;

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
            case EDUCATION:
                List<String> possibleEducationValues = List.of(
                        "Bachelor",
                        "Master",
                        "PhD"
                );

                return possibleEducationValues.contains(value);
            default:
                return false;
        }
    }
}
