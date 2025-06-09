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
    public static BusinessException FILE_NOT_ASSOCIATED = new BusinessException(ErrorCode.unprocessable_entity, "File not associated!");

    public static BusinessException METADATA_REGISTRY_NOT_FOUND_ERROR = new BusinessException(ErrorCode.not_found, "Metadata registry not found!");
    public static BusinessException METADATA_REGISTRY_ALREADY_EXIST_ERROR = new BusinessException(ErrorCode.unprocessable_entity, "Metadata registry already exists!");
    public static BusinessException METADATA_VALUE_NOT_FOUND_ERROR = new BusinessException(ErrorCode.not_found, "Metadata value not found!");
    public static BusinessException METADATA_VALUE_ALREADY_EXIST_ERROR = new BusinessException(ErrorCode.unprocessable_entity, "Metadata value already exists!");
    public static BusinessException INVALID_METADATA_VALUE_FOR_REGISTRY_ERROR = new BusinessException(ErrorCode.unprocessable_entity, "Invalid metadata value for given metadata registry!");

    public static BusinessException FORM_COOLDOWN_EXCEPTION = new BusinessException(ErrorCode.unprocessable_entity, "You can't send form now. You have cooldown!");
    public static BusinessException CV_COOLDOWN_EXCEPTION = new BusinessException(ErrorCode.unprocessable_entity, "You can't send cv now. You have cooldown!");

    public static BusinessException UNEXPECTED_USER_STATE = new BusinessException(ErrorCode.unprocessable_entity, "Unexpected user state!");
    public static BusinessException INVALID_REVIEW_BODY = new BusinessException(ErrorCode.unprocessable_entity, "Invalid CV Review body!");

    public static BusinessException INCOMPATIBLE_USER_ROLE = new BusinessException(ErrorCode.unprocessable_entity, "Incompatible user role!");

    public static BusinessException CV_ALREADY_REVIEWED = new BusinessException(ErrorCode.unprocessable_entity, "CV already reviewed!");
    public static BusinessException JOB_APPLICATION_FORM_ALREADY_REVIEWED = new BusinessException(ErrorCode.unprocessable_entity, "Job application form already reviewed!");
    public static BusinessException JOB_APPLICATION_FORM_NOT_FOUND = new BusinessException(ErrorCode.not_found, "Job Application Form not found!");
    public static BusinessException JOB_APPLICATION_FORM_REVIEW_NOT_FOUND = new BusinessException(ErrorCode.not_found, "No review found for form!");

    public static BusinessException INVALID_STATE_FOR_CV_SEND = new BusinessException(ErrorCode.unprocessable_entity, "Invalid state for CV sending.");
    public static BusinessException INVALID_STATE_FOR_CV_SEND_COMPLETED_PROCESS = new BusinessException(ErrorCode.unprocessable_entity, "You can't send cv because you are already completed job application process.");
    public static BusinessException INVALID_STATE_FOR_CV_SEND_INCOMPLETE_FORM_STAGE = new BusinessException(ErrorCode.unprocessable_entity, "You have to complete FORM stage to send CV.");
    public static BusinessException INVALID_STATE_FOR_CV_SEND_ALREADY_HAS_UNREVIEWED = new BusinessException(ErrorCode.unprocessable_entity, "You can't send CV now. You have already unreviewed cv.");

    public static BusinessException INVALID_STATE_FOR_FORM_SEND = new BusinessException(ErrorCode.unprocessable_entity, "Invalid state for form sending. You have already sent and waiting form.");
    public static BusinessException INVALID_STATE_FOR_FORM_SEND_COMPLETED_PROCESS = new BusinessException(ErrorCode.unprocessable_entity, "You can't send form because you are already completed job application process.");
    public static BusinessException INVALID_STATE_FOR_FORM_SEND_COMPLETED_FORM_STAGE = new BusinessException(ErrorCode.unprocessable_entity, "You can't send form now. Because you already completed FORM stage.");
    public static BusinessException INVALID_STATE_FOR_FORM_SEND_ALREADY_HAS_UNREVIEWED = new BusinessException(ErrorCode.unprocessable_entity, "You can't send FORM now. You already have unreviewed FORM.");
    public static BusinessException INVALID_JOB_APPLICATION_FORM_DATA = new BusinessException(ErrorCode.unprocessable_entity, "Invalid form data.");
}
