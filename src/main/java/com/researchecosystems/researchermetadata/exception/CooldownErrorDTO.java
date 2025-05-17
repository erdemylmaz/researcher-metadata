package com.researchecosystems.researchermetadata.exception;

import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class CooldownErrorDTO extends ErrorDTO{
    private long cooldownDuration;
}
