package com.researchecosystems.researchermetadata.model.enums.job_application;

public enum JobApplicationStateName {
    COMPLETED,
    READY_SEND_FORM,
    WAIT_FORM_ACCEPTANCE,
    READY_SEND_CV,
    WAIT_CV_ACCEPTANCE,
    CV_REJECTION_COOLDOWN,
    READY_SEND_CV_AFTER_FIRST_REJECTION,
    WAIT_CV_ACCEPTANCE_AFTER_FIRST_REJECTION,
    LONG_TERM_REJECTION_COOLDOWN;
}
