package com.harborline.carelink.observation;

import com.harborline.carelink.common.CodingDto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

public record ObservationDto(
        String id,
        String versionId,
        @NotBlank String patientId,
        String encounterId,
        @NotBlank String status,
        String category,
        @NotNull CodingDto code,
        String effectiveDateTime,
        BigDecimal value,
        String unit,
        List<ComponentDto> components) {

    public record ComponentDto(CodingDto code, BigDecimal value, String unit) {
    }
}
