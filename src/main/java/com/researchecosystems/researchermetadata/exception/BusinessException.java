package com.researchecosystems.researchermetadata.exception;

import lombok.Setter;

@Setter
public class BusinessException extends RuntimeException {
    private ErrorCode errorCode;
    private String message;

    public BusinessException(ErrorCode errorCode, String message) {
        this.errorCode = errorCode;
        this.message = message;
    }

    public int getStatusCode() {
        return errorCode.getHttpCode();
    }

    @Override
    public String getMessage() {
        return message;
    }
}
