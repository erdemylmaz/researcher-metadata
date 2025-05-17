package com.researchecosystems.researchermetadata.exception;

import lombok.Getter;
import lombok.Setter;

@Setter
public class BusinessException extends RuntimeException {
    private ErrorCode errorCode;
    private String message;
    @Getter
    private long cooldownDuration;

    public BusinessException(ErrorCode errorCode, String message) {
        this.errorCode = errorCode;
        this.message = message;
        this.cooldownDuration = -1;
    }

    public BusinessException(ErrorCode errorCode, String message, long cooldownDuration) {
        this.cooldownDuration = cooldownDuration;
    }

    public int getStatusCode() {
        return errorCode.getHttpCode();
    }

    @Override
    public String getMessage() {
        return message;
    }
}
