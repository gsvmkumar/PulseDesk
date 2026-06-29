package com.pulsedesk.dto.request;

import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateSLAPolicyRequest {

    @Min(1)
    private int firstResponseHours;

    @Min(1)
    private int resolutionHours;
}
