package com.harborline.carelink.condition;

import com.harborline.carelink.common.CodingDto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ConditionDto(
        String id,
        String versionId,
        @NotBlank String patientId,
        String encounterId,
        @NotBlank String clinicalStatus,
        @NotNull CodingDto code,
        String onsetDateTime) {
}
