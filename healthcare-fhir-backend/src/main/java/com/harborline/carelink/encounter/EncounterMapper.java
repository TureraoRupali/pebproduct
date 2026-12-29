package com.harborline.carelink.encounter;

import com.harborline.carelink.fhir.FhirMappingSupport;
import org.hl7.fhir.r4.model.Coding;
import org.hl7.fhir.r4.model.Encounter;
import org.hl7.fhir.r4.model.Period;
import org.springframework.stereotype.Component;

@Component
public class EncounterMapper {

    public Encounter toFhir(EncounterDto dto) {
        Encounter encounter = new Encounter();
        encounter.getMeta().addProfile("http://hl7.org/fhir/us/core/StructureDefinition/us-core-encounter");
        encounter.setStatus(Encounter.EncounterStatus.fromCode(dto.status()));
        encounter.setClass_(new Coding("http://terminology.hl7.org/CodeSystem/v3-ActCode", dto.classCode(), dto.classCode()));
        if (dto.type() != null) {
            encounter.addType(FhirMappingSupport.concept(dto.type()));
        }
        encounter.setSubject(FhirMappingSupport.ref("Patient", dto.patientId()));
        if (dto.practitionerId() != null) {
            encounter.addParticipant().setIndividual(FhirMappingSupport.ref("Practitioner", dto.practitionerId()));
        }
        if (dto.organizationId() != null) {
            encounter.setServiceProvider(FhirMappingSupport.ref("Organization", dto.organizationId()));
        }
        Period period = new Period();
        if (dto.periodStart() != null) {
            period.setStartElement(new org.hl7.fhir.r4.model.DateTimeType(dto.periodStart()));
        }
        if (dto.periodEnd() != null) {
            period.setEndElement(new org.hl7.fhir.r4.model.DateTimeType(dto.periodEnd()));
        }
        encounter.setPeriod(period);
        if (dto.reason() != null) {
            encounter.addReasonCode().setText(dto.reason());
        }
        return encounter;
    }

    public EncounterDto toDto(Encounter encounter) {
        return new EncounterDto(
                encounter.getIdElement().getIdPart(),
                encounter.getMeta() == null ? null : encounter.getMeta().getVersionId(),
                FhirMappingSupport.idOf(encounter.getSubject()),
                encounter.getStatus() == null ? null : encounter.getStatus().toCode(),
                encounter.getClass_() == null ? null : encounter.getClass_().getCode(),
                encounter.getType().isEmpty() ? null : FhirMappingSupport.coding(encounter.getTypeFirstRep()),
                encounter.getPeriod() == null || encounter.getPeriod().getStartElement() == null ? null : encounter.getPeriod().getStartElement().asStringValue(),
                encounter.getPeriod() == null || encounter.getPeriod().getEndElement() == null ? null : encounter.getPeriod().getEndElement().asStringValue(),
                encounter.getParticipant().isEmpty() ? null : FhirMappingSupport.idOf(encounter.getParticipantFirstRep().getIndividual()),
                FhirMappingSupport.idOf(encounter.getServiceProvider()),
                encounter.getReasonCode().isEmpty() ? null : encounter.getReasonCodeFirstRep().getText());
    }
}
