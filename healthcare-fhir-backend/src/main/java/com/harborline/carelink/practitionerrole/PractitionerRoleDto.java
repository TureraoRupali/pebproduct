package com.harborline.carelink.practitionerrole;

import com.harborline.carelink.common.CodingDto;
import jakarta.validation.constraints.NotBlank;

public record PractitionerRoleDto(
        String id,
        String versionId,
        @NotBlank String practitionerId,
        @NotBlank String organizationId,
        CodingDto code,
        Boolean active) {
}
