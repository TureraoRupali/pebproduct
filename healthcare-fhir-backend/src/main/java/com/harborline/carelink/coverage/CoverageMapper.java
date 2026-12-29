package com.harborline.carelink.coverage;

import com.harborline.carelink.fhir.FhirMappingSupport;
import org.hl7.fhir.r4.model.Coverage;
import org.hl7.fhir.r4.model.Period;
import org.hl7.fhir.r4.model.Reference;
import org.springframework.stereotype.Component;

@Component
public class CoverageMapper {

    public Coverage toFhir(CoverageDto dto) {
        Coverage coverage = new Coverage();
        coverage.getMeta().addProfile("http://hl7.org/fhir/us/core/StructureDefinition/us-core-coverage");
        coverage.setStatus(Coverage.CoverageStatus.fromCode(dto.status()));
        coverage.setType(new org.hl7.fhir.r4.model.CodeableConcept().addCoding(
                new org.hl7.fhir.r4.model.Coding("http://terminology.hl7.org/CodeSystem/v3-ActCode", "HIP", "health insurance plan policy")));
        coverage.setSubscriber(FhirMappingSupport.ref("Patient", dto.patientId()));
        coverage.setBeneficiary(FhirMappingSupport.ref("Patient", dto.patientId()));
        coverage.setRelationship(new org.hl7.fhir.r4.model.CodeableConcept().addCoding(
                new org.hl7.fhir.r4.model.Coding("http://terminology.hl7.org/CodeSystem/subscriber-relationship", "self", "Self")));
        coverage.setSubscriberId(dto.memberId());
        coverage.addIdentifier().setSystem("https://fhir.harborline.example/identifier/member").setValue(dto.memberId());
        if (dto.organizationId() != null && !dto.organizationId().isBlank()) {
            coverage.addPayor(FhirMappingSupport.ref("Organization", dto.organizationId()));
        } else {
            coverage.addPayor(new Reference().setDisplay(dto.payerName()));
        }
        if (dto.planName() != null) {
            coverage.addClass_()
                    .setType(new org.hl7.fhir.r4.model.CodeableConcept().addCoding(
                            new org.hl7.fhir.r4.model.Coding("http://terminology.hl7.org/CodeSystem/coverage-class", "plan", "Plan")))
                    .setValue(dto.planName())
                    .setName(dto.planName());
        }
        Period period = new Period();
        if (dto.periodStart() != null) {
            period.setStartElement(new org.hl7.fhir.r4.model.DateTimeType(dto.periodStart()));
        }
        if (dto.periodEnd() != null) {
            period.setEndElement(new org.hl7.fhir.r4.model.DateTimeType(dto.periodEnd()));
        }
        coverage.setPeriod(period);
        return coverage;
    }

    public CoverageDto toDto(Coverage coverage) {
        String payer = coverage.getPayor().isEmpty() ? null
                : coverage.getPayorFirstRep().getDisplay() != null
                ? coverage.getPayorFirstRep().getDisplay()
                : FhirMappingSupport.idOf(coverage.getPayorFirstRep());
        String plan = coverage.getClass_().isEmpty() ? null : coverage.getClass_FirstRep().getName();
        return new CoverageDto(
                coverage.getIdElement().getIdPart(),
                coverage.getMeta() == null ? null : coverage.getMeta().getVersionId(),
                FhirMappingSupport.idOf(coverage.getBeneficiary()),
                coverage.getStatus() == null ? null : coverage.getStatus().toCode(),
                payer,
                coverage.getPayor().isEmpty() ? null : FhirMappingSupport.idOf(coverage.getPayorFirstRep()),
                coverage.getSubscriberId(),
                plan,
                coverage.getPeriod() == null || coverage.getPeriod().getStartElement() == null ? null : coverage.getPeriod().getStartElement().asStringValue(),
                coverage.getPeriod() == null || coverage.getPeriod().getEndElement() == null ? null : coverage.getPeriod().getEndElement().asStringValue());
    }
}
