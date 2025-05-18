package com.researchecosystems.researchermetadata.exception;

import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class CooldownErrorDTO extends ErrorDTO{
    private long cooldownDuration;
}
