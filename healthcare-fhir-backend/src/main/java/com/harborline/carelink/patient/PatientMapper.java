package com.harborline.carelink.patient;

import com.harborline.carelink.config.HarborlineProperties;
import com.harborline.carelink.fhir.FhirMappingSupport;
import org.hl7.fhir.r4.model.ContactPoint;
import org.hl7.fhir.r4.model.Enumerations;
import org.hl7.fhir.r4.model.HumanName;
import org.hl7.fhir.r4.model.Patient;
import org.springframework.stereotype.Component;

@Component
public class PatientMapper {

    private final HarborlineProperties properties;

    public PatientMapper(HarborlineProperties properties) {
        this.properties = properties;
    }

    public Patient toFhir(PatientDto dto) {
        Patient patient = new Patient();
        patient.getMeta().addProfile("http://hl7.org/fhir/us/core/StructureDefinition/us-core-patient");
        patient.addIdentifier().setSystem(properties.getMrnSystem()).setValue(dto.mrn());
        patient.addName().setUse(HumanName.NameUse.OFFICIAL).setFamily(dto.familyName()).addGiven(dto.givenName());
        patient.setBirthDateElement(new org.hl7.fhir.r4.model.DateType(dto.birthDate()));
        patient.setGender(Enumerations.AdministrativeGender.fromCode(dto.gender()));
        if (dto.phone() != null) {
            patient.addTelecom().setSystem(ContactPoint.ContactPointSystem.PHONE).setValue(dto.phone()).setUse(ContactPoint.ContactPointUse.HOME);
        }
        if (dto.email() != null) {
            patient.addTelecom().setSystem(ContactPoint.ContactPointSystem.EMAIL).setValue(dto.email());
        }
        if (dto.address() != null) {
            patient.addAddress(FhirMappingSupport.address(dto.address()));
        }
        return patient;
    }

    public PatientDto toDto(Patient patient) {
        String mrn = patient.getIdentifier().stream()
                .filter(identifier -> properties.getMrnSystem().equals(identifier.getSystem()))
                .map(identifier -> identifier.getValue())
                .findFirst()
                .orElse(patient.getIdentifier().isEmpty() ? null : patient.getIdentifierFirstRep().getValue());
        String family = patient.getName().isEmpty() ? null : patient.getNameFirstRep().getFamily();
        String given = patient.getName().isEmpty() || patient.getNameFirstRep().getGiven().isEmpty()
                ? null : patient.getNameFirstRep().getGivenAsSingleString();
        String phone = patient.getTelecom().stream()
                .filter(point -> point.getSystem() == ContactPoint.ContactPointSystem.PHONE)
                .map(ContactPoint::getValue)
                .findFirst().orElse(null);
        String email = patient.getTelecom().stream()
                .filter(point -> point.getSystem() == ContactPoint.ContactPointSystem.EMAIL)
                .map(ContactPoint::getValue)
                .findFirst().orElse(null);
        return new PatientDto(
                patient.getIdElement().getIdPart(),
                patient.getMeta() == null ? null : patient.getMeta().getVersionId(),
                mrn,
                family,
                given,
                patient.getBirthDateElement() == null ? null : patient.getBirthDateElement().asStringValue(),
                patient.getGender() == null ? null : patient.getGender().toCode(),
                phone,
                email,
                patient.getAddress().isEmpty() ? null : FhirMappingSupport.addressDto(patient.getAddressFirstRep()));
    }
}
