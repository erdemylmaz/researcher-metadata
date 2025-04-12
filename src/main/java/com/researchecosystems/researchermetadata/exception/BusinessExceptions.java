package com.researchecosystems.researchermetadata.exception;

public class BusinessExceptions {
    public static BusinessException USER_NOT_FOUND = new BusinessException(ErrorCode.not_found, "User not found");

    public static BusinessException ACCOUNT_MISSING = new BusinessException(ErrorCode.account_missing, "Account missing");

    public static BusinessException INVALID_CREDENTIALS = new BusinessException(ErrorCode.validation, "Invalid credentials");
    public static BusinessException EMAIL_ALREADY_EXISTS = new BusinessException(ErrorCode.validation, "Email already exists");

    public static BusinessException UNAUTHORIZED = new BusinessException(ErrorCode.unauthorized, "Unauthorized");

    public static BusinessException UPLOAD_ERROR = new BusinessException(ErrorCode.internal_error, "Error while uploading file.");
    public static BusinessException DOWNLOAD_ERROR = new BusinessException(ErrorCode.internal_error, "Error while downloading file.");
    public static BusinessException FILE_NOT_FOUND_ERROR = new BusinessException(ErrorCode.not_found, "File not found!");

    public static BusinessException METADATA_REGISTRY_NOT_FOUND_ERROR = new BusinessException(ErrorCode.not_found, "Metadata registry not found!");
    public static BusinessException METADATA_REGISTRY_ALREADY_EXIST_ERROR = new BusinessException(ErrorCode.unprocessable_entity, "Metadata registry already exists!");
    public static BusinessException METADATA_VALUE_NOT_FOUND_ERROR = new BusinessException(ErrorCode.not_found, "Metadata value not found!");
    public static BusinessException METADATA_VALUE_ALREADY_EXIST_ERROR = new BusinessException(ErrorCode.unprocessable_entity, "Metadata value already exists!");
    public static BusinessException INVALID_METADATA_VALUE_FOR_REGISTRY_ERROR = new BusinessException(ErrorCode.unprocessable_entity, "Invalid metadata value for given metadata registry!");
}
