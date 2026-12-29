package com.harborline.carelink.patient;

import com.harborline.carelink.common.AddressDto;
import jakarta.validation.constraints.NotBlank;

public record PatientDto(
        String id,
        String versionId,
        @NotBlank String mrn,
        @NotBlank String familyName,
        @NotBlank String givenName,
        @NotBlank String birthDate,
        @NotBlank String gender,
        String phone,
        String email,
        AddressDto address) {
}
