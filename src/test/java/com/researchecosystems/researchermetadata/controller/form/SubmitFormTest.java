package com.researchecosystems.researchermetadata.controller.form;

import com.researchecosystems.researchermetadata.BaseIntegrationTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(SpringExtension.class)
public class SubmitFormTest extends BaseIntegrationTest {
    // TODO: add job_applicant users as job_applicant_ready_send_form_state@researcher.com etc.
    //      write a method that creates for all states dynamically.
    //      and for valid states, you must give that job applicants rejected/accepted forms/cvs.

    @Test
    public void given_AuthorizedToken_when_SubmitFormOnValidState_then_StatusCodeIs200(){}

    @Test
    public void given_AuthorizedToken_when_SubmitFormOnInvalidState_then_StatusCodeIs422(){}

    @Test
    public void given_NoToken_when_SubmitForm_then_StatusCodeIs403() {}
}
