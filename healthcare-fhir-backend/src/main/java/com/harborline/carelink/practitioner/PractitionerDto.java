package com.harborline.carelink.practitioner;

import jakarta.validation.constraints.NotBlank;

public record PractitionerDto(
        String id,
        String versionId,
        @NotBlank String familyName,
        @NotBlank String givenName,
        @NotBlank String npi,
        String phone,
        String prefix) {
}
