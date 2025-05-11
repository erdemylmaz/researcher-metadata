package com.researchecosystems.researchermetadata.model.request;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ReviewRequest {
    private boolean isAccepted;
    private String message;
}
