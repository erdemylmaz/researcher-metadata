package com.researchecosystems.researchermetadata.exception;

import lombok.AllArgsConstructor;

@AllArgsConstructor
public class BusinessException extends RuntimeException {
    private final ErrorCode errorCode;
    private final String message;

    public int getStatusCode() {
        return errorCode.getHttpCode();
    }

    @Override
    public String getMessage() {
        return message;
    }
}
