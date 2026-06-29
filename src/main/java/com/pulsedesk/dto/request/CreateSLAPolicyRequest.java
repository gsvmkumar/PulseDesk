package com.pulsedesk.dto.request;

import com.pulsedesk.enums.Priority;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateSLAPolicyRequest {

    @NotNull
    private Priority priority;

    @Min(1)
    private int firstResponseHours;

    @Min(1)
    private int resolutionHours;
}
