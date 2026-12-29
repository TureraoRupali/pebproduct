package com.harborline.carelink.procedure;

import com.harborline.carelink.common.CodingDto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ProcedureDto(
        String id,
        String versionId,
        @NotBlank String patientId,
        String encounterId,
        @NotBlank String status,
        @NotNull CodingDto code,
        String performedDateTime) {
}
