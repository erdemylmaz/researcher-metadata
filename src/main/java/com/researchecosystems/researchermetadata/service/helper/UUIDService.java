package com.researchecosystems.researchermetadata.service.helper;

import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class UUIDService {
    public String generateUUID() {
        return UUID.randomUUID().toString();
    }

    public String generateUUID(String prefix) {
        if (prefix == null) {
            throw new IllegalArgumentException("Prefix cannot be null");
        }

        if (prefix.length() >= 36) {
            throw new IllegalArgumentException("Prefix length must be less than 36 characters");
        }

        String uuid = UUID.randomUUID().toString();
        String restOfUUID = uuid.substring(prefix.length() + 1);

        return prefix + "-" + restOfUUID;
    }
}
