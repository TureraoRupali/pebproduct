package com.harborline.carelink.organization;

import com.harborline.carelink.config.HarborlineProperties;
import com.harborline.carelink.fhir.FhirMappingSupport;
import org.hl7.fhir.r4.model.ContactPoint;
import org.hl7.fhir.r4.model.Organization;
import org.springframework.stereotype.Component;

@Component
public class OrganizationMapper {

    private final HarborlineProperties properties;

    public OrganizationMapper(HarborlineProperties properties) {
        this.properties = properties;
    }

    public Organization toFhir(OrganizationDto dto) {
        Organization organization = new Organization();
        organization.getMeta().addProfile("http://hl7.org/fhir/us/core/StructureDefinition/us-core-organization");
        organization.setName(dto.name());
        organization.setActive(dto.active() == null || dto.active());
        if (dto.npi() != null) {
            organization.addIdentifier().setSystem(properties.getNpiSystem()).setValue(dto.npi());
        }
        if (dto.phone() != null) {
            organization.addTelecom().setSystem(ContactPoint.ContactPointSystem.PHONE).setValue(dto.phone());
        }
        if (dto.address() != null) {
            organization.addAddress(FhirMappingSupport.address(dto.address()));
        }
        return organization;
    }

    public OrganizationDto toDto(Organization organization) {
        String npi = organization.getIdentifier().stream()
                .filter(id -> properties.getNpiSystem().equals(id.getSystem()))
                .map(id -> id.getValue()).findFirst().orElse(null);
        return new OrganizationDto(
                organization.getIdElement().getIdPart(),
                organization.getMeta() == null ? null : organization.getMeta().getVersionId(),
                organization.getName(),
                npi,
                organization.getTelecom().isEmpty() ? null : organization.getTelecomFirstRep().getValue(),
                organization.getAddress().isEmpty() ? null : FhirMappingSupport.addressDto(organization.getAddressFirstRep()),
                organization.getActive());
    }
}
