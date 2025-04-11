package com.researchecosystems.researchermetadata.model.enums;

public enum MetadataRegistryType {
    STRING,
    POSITIVE_INTEGER;

    public boolean isValidValue(Object obj) {
        switch (this) {
            case STRING:
                return obj instanceof String;
            case POSITIVE_INTEGER:
                return obj instanceof Integer
                        && (Integer) obj > 0;
            default:
                return false;
        }
    }
}
