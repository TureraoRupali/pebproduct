package com.harborline.carelink.priorauth;

import jakarta.validation.constraints.NotBlank;

public record PriorAuthRequest(
        @NotBlank String patientId,
        String coverageId,
        String encounterId,
        @NotBlank String serviceCode,
        @NotBlank String serviceDisplay,
        String practitionerId) {
}
