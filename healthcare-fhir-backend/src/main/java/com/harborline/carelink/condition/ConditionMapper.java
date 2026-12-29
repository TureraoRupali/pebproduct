package com.harborline.carelink.condition;

import com.harborline.carelink.fhir.FhirMappingSupport;
import org.hl7.fhir.r4.model.CodeableConcept;
import org.hl7.fhir.r4.model.Coding;
import org.hl7.fhir.r4.model.Condition;
import org.springframework.stereotype.Component;

@Component
public class ConditionMapper {

    public Condition toFhir(ConditionDto dto) {
        Condition condition = new Condition();
        condition.getMeta().addProfile("http://hl7.org/fhir/us/core/StructureDefinition/us-core-condition-problems-health-concerns");
        condition.setClinicalStatus(new CodeableConcept().addCoding(
                new Coding("http://terminology.hl7.org/CodeSystem/condition-clinical", dto.clinicalStatus(), dto.clinicalStatus())));
        condition.setVerificationStatus(new CodeableConcept().addCoding(
                new Coding("http://terminology.hl7.org/CodeSystem/condition-ver-status", "confirmed", "Confirmed")));
        condition.addCategory(new CodeableConcept().addCoding(
                new Coding("http://terminology.hl7.org/CodeSystem/condition-category", "problem-list-item", "Problem List Item")));
        condition.setCode(FhirMappingSupport.concept(dto.code()));
        condition.setSubject(FhirMappingSupport.ref("Patient", dto.patientId()));
        if (dto.encounterId() != null) {
            condition.setEncounter(FhirMappingSupport.ref("Encounter", dto.encounterId()));
        }
        if (dto.onsetDateTime() != null) {
            condition.setOnset(new org.hl7.fhir.r4.model.DateTimeType(dto.onsetDateTime()));
        }
        return condition;
    }

    public ConditionDto toDto(Condition condition) {
        return new ConditionDto(
                condition.getIdElement().getIdPart(),
                condition.getMeta() == null ? null : condition.getMeta().getVersionId(),
                FhirMappingSupport.idOf(condition.getSubject()),
                FhirMappingSupport.idOf(condition.getEncounter()),
                condition.getClinicalStatus() == null ? null : condition.getClinicalStatus().getCodingFirstRep().getCode(),
                FhirMappingSupport.coding(condition.getCode()),
                condition.getOnsetDateTimeType() == null ? null : condition.getOnsetDateTimeType().asStringValue());
    }
}
