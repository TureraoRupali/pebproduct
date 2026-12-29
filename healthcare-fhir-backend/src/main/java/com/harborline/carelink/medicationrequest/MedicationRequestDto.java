package com.harborline.carelink.medicationrequest;

import com.harborline.carelink.common.CodingDto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record MedicationRequestDto(
        String id,
        String versionId,
        @NotBlank String patientId,
        @NotBlank String status,
        @NotBlank String intent,
        @NotNull CodingDto medication,
        @NotBlank String requesterId,
        String authoredOn,
        String dosageText) {
}
