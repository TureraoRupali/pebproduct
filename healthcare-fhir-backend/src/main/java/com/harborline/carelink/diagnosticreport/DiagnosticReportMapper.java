package com.harborline.carelink.diagnosticreport;

import com.harborline.carelink.fhir.FhirMappingSupport;
import org.hl7.fhir.r4.model.CodeableConcept;
import org.hl7.fhir.r4.model.Coding;
import org.hl7.fhir.r4.model.DiagnosticReport;
import org.springframework.stereotype.Component;

@Component
public class DiagnosticReportMapper {

    public DiagnosticReport toFhir(DiagnosticReportDto dto) {
        DiagnosticReport report = new DiagnosticReport();
        report.getMeta().addProfile("http://hl7.org/fhir/us/core/StructureDefinition/us-core-diagnosticreport-lab");
        report.setStatus(DiagnosticReport.DiagnosticReportStatus.fromCode(dto.status()));
        report.addCategory(new CodeableConcept().addCoding(
                new Coding("http://terminology.hl7.org/CodeSystem/v2-0074",
                        dto.category() == null ? "LAB" : dto.category(),
                        dto.category() == null ? "Laboratory" : dto.category())));
        report.setCode(FhirMappingSupport.concept(dto.code()));
        report.setSubject(FhirMappingSupport.ref("Patient", dto.patientId()));
        if (dto.encounterId() != null) {
            report.setEncounter(FhirMappingSupport.ref("Encounter", dto.encounterId()));
        }
        report.setEffective(new org.hl7.fhir.r4.model.DateTimeType(dto.effectiveDateTime()));
        report.setIssuedElement(new org.hl7.fhir.r4.model.InstantType(dto.effectiveDateTime()));
        if (dto.resultObservationIds() != null) {
            dto.resultObservationIds().forEach(id -> report.addResult(FhirMappingSupport.ref("Observation", id)));
        }
        return report;
    }

    public DiagnosticReportDto toDto(DiagnosticReport report) {
        return new DiagnosticReportDto(
                report.getIdElement().getIdPart(),
                report.getMeta() == null ? null : report.getMeta().getVersionId(),
                FhirMappingSupport.idOf(report.getSubject()),
                FhirMappingSupport.idOf(report.getEncounter()),
                report.getStatus() == null ? null : report.getStatus().toCode(),
                report.getCategory().isEmpty() ? null : report.getCategoryFirstRep().getCodingFirstRep().getCode(),
                FhirMappingSupport.coding(report.getCode()),
                report.getEffectiveDateTimeType() == null ? null : report.getEffectiveDateTimeType().asStringValue(),
                report.getResult().stream().map(FhirMappingSupport::idOf).toList());
    }
}
