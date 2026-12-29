package com.harborline.carelink.practitionerrole;

import com.harborline.carelink.fhir.FhirMappingSupport;
import org.hl7.fhir.r4.model.PractitionerRole;
import org.springframework.stereotype.Component;

@Component
public class PractitionerRoleMapper {

    public PractitionerRole toFhir(PractitionerRoleDto dto) {
        PractitionerRole role = new PractitionerRole();
        role.getMeta().addProfile("http://hl7.org/fhir/us/core/StructureDefinition/us-core-practitionerrole");
        role.setActive(dto.active() == null || dto.active());
        role.setPractitioner(FhirMappingSupport.ref("Practitioner", dto.practitionerId()));
        role.setOrganization(FhirMappingSupport.ref("Organization", dto.organizationId()));
        if (dto.code() != null) {
            role.addCode(FhirMappingSupport.concept(dto.code()));
        }
        return role;
    }

    public PractitionerRoleDto toDto(PractitionerRole role) {
        return new PractitionerRoleDto(
                role.getIdElement().getIdPart(),
                role.getMeta() == null ? null : role.getMeta().getVersionId(),
                FhirMappingSupport.idOf(role.getPractitioner()),
                FhirMappingSupport.idOf(role.getOrganization()),
                role.getCode().isEmpty() ? null : FhirMappingSupport.coding(role.getCodeFirstRep()),
                role.getActive());
    }
}
