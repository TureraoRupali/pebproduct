package com.harborline.carelink.appointment;

import jakarta.validation.constraints.NotBlank;

public record AppointmentDto(
        String id,
        String versionId,
        @NotBlank String status,
        @NotBlank String start,
        @NotBlank String end,
        @NotBlank String patientId,
        @NotBlank String practitionerId,
        String description) {
}
