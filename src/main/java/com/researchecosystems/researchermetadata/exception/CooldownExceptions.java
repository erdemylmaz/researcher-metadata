package com.researchecosystems.researchermetadata.exception;

import java.util.function.Function;

public class CooldownExceptions {

    public static final Function<Long, CooldownException> FORM_COOLDOWN_EXCEPTION =
            (cooldownDuration) -> {
                return new CooldownException(ErrorCode.unprocessable_entity, "You can't send FORM now. You have cooldown!", cooldownDuration);
            };

    public static final Function<Long, CooldownException> CV_COOLDOWN_EXCEPTION =
            (cooldownDuration) -> {
                return new CooldownException(ErrorCode.unprocessable_entity, "You can't send CV now. You have cooldown!", cooldownDuration);
            };
}
