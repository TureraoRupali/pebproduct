package com.harborline.carelink.procedure;

import com.harborline.carelink.fhir.FhirMappingSupport;
import org.hl7.fhir.r4.model.Procedure;
import org.springframework.stereotype.Component;

@Component
public class ProcedureMapper {

    public Procedure toFhir(ProcedureDto dto) {
        Procedure procedure = new Procedure();
        procedure.getMeta().addProfile("http://hl7.org/fhir/us/core/StructureDefinition/us-core-procedure");
        procedure.setStatus(Procedure.ProcedureStatus.fromCode(dto.status()));
        procedure.setCode(FhirMappingSupport.concept(dto.code()));
        procedure.setSubject(FhirMappingSupport.ref("Patient", dto.patientId()));
        if (dto.encounterId() != null) {
            procedure.setEncounter(FhirMappingSupport.ref("Encounter", dto.encounterId()));
        }
        if (dto.performedDateTime() != null) {
            procedure.setPerformed(new org.hl7.fhir.r4.model.DateTimeType(dto.performedDateTime()));
        }
        return procedure;
    }

    public ProcedureDto toDto(Procedure procedure) {
        return new ProcedureDto(
                procedure.getIdElement().getIdPart(),
                procedure.getMeta() == null ? null : procedure.getMeta().getVersionId(),
                FhirMappingSupport.idOf(procedure.getSubject()),
                FhirMappingSupport.idOf(procedure.getEncounter()),
                procedure.getStatus() == null ? null : procedure.getStatus().toCode(),
                FhirMappingSupport.coding(procedure.getCode()),
                procedure.getPerformedDateTimeType() == null ? null : procedure.getPerformedDateTimeType().asStringValue());
    }
}
