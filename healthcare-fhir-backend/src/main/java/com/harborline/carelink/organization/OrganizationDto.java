package com.harborline.carelink.organization;

import com.harborline.carelink.common.AddressDto;
import jakarta.validation.constraints.NotBlank;

public record OrganizationDto(
        String id,
        String versionId,
        @NotBlank String name,
        String npi,
        String phone,
        AddressDto address,
        Boolean active) {
}
