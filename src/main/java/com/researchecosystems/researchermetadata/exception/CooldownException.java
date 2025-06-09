package com.researchecosystems.researchermetadata.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class CooldownException extends RuntimeException{
    private final ErrorCode errorCode;
    private final String message;
    private final long cooldownDuration;

    public int getStatusCode() { return errorCode.getHttpCode(); }

    @Override
    public String getMessage() { return message; }
}
