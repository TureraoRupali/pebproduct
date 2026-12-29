package com.harborline.carelink.diagnosticreport;

import com.harborline.carelink.common.CodingDto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record DiagnosticReportDto(
        String id,
        String versionId,
        @NotBlank String patientId,
        String encounterId,
        @NotBlank String status,
        String category,
        @NotNull CodingDto code,
        @NotBlank String effectiveDateTime,
        List<String> resultObservationIds) {
}
