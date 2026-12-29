package com.harborline.carelink.eligibility;

import jakarta.validation.constraints.NotBlank;

public record EligibilityCheckRequest(
        @NotBlank String patientId,
        String coverageId,
        String serviceType) {
}
