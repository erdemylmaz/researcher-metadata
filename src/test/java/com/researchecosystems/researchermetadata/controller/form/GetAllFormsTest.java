package com.researchecosystems.researchermetadata.controller.form;

import com.researchecosystems.researchermetadata.BaseIntegrationTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(SpringExtension.class)
public class GetAllFormsTest extends BaseIntegrationTest {

    @Test
    public void given_AuthorizedToken_when_GetAllFormsTest_then_StatusCodeIs200() {
    }

    @Test
    public void given_UnauthorizedToken_when_GetAllFormsTest_then_StatusCodeIs401() {
    }

}
