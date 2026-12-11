package com.medisync;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Result recorded when a laboratory order is completed. */
public record LabResultRequest(
        @NotBlank @Size(max = 255) String result) {
}
