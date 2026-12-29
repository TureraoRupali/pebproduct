package com.harborline.carelink.allergyintolerance;

import com.harborline.carelink.common.CodingDto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AllergyIntoleranceDto(
        String id,
        String versionId,
        @NotBlank String patientId,
        @NotBlank String clinicalStatus,
        @NotNull CodingDto code,
        String reaction) {
}
