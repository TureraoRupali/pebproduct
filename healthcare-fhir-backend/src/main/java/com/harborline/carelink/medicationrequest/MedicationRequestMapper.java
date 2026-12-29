package com.harborline.carelink.medicationrequest;

import com.harborline.carelink.fhir.FhirMappingSupport;
import org.hl7.fhir.r4.model.MedicationRequest;
import org.springframework.stereotype.Component;

@Component
public class MedicationRequestMapper {

    public MedicationRequest toFhir(MedicationRequestDto dto) {
        MedicationRequest request = new MedicationRequest();
        request.getMeta().addProfile("http://hl7.org/fhir/us/core/StructureDefinition/us-core-medicationrequest");
        request.setStatus(MedicationRequest.MedicationRequestStatus.fromCode(dto.status()));
        request.setIntent(MedicationRequest.MedicationRequestIntent.fromCode(dto.intent()));
        request.setMedication(FhirMappingSupport.concept(dto.medication()));
        request.setSubject(FhirMappingSupport.ref("Patient", dto.patientId()));
        request.setRequester(FhirMappingSupport.ref("Practitioner", dto.requesterId()));
        if (dto.authoredOn() != null) {
            request.setAuthoredOnElement(new org.hl7.fhir.r4.model.DateTimeType(dto.authoredOn()));
        }
        if (dto.dosageText() != null) {
            request.addDosageInstruction().setText(dto.dosageText());
        }
        return request;
    }

    public MedicationRequestDto toDto(MedicationRequest request) {
        return new MedicationRequestDto(
                request.getIdElement().getIdPart(),
                request.getMeta() == null ? null : request.getMeta().getVersionId(),
                FhirMappingSupport.idOf(request.getSubject()),
                request.getStatus() == null ? null : request.getStatus().toCode(),
                request.getIntent() == null ? null : request.getIntent().toCode(),
                FhirMappingSupport.coding(request.getMedicationCodeableConcept()),
                FhirMappingSupport.idOf(request.getRequester()),
                request.getAuthoredOnElement() == null ? null : request.getAuthoredOnElement().asStringValue(),
                request.getDosageInstruction().isEmpty() ? null : request.getDosageInstructionFirstRep().getText());
    }
}
