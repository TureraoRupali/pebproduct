package com.harborline.carelink.allergyintolerance;

import com.harborline.carelink.fhir.FhirMappingSupport;
import org.hl7.fhir.r4.model.AllergyIntolerance;
import org.hl7.fhir.r4.model.CodeableConcept;
import org.hl7.fhir.r4.model.Coding;
import org.springframework.stereotype.Component;

@Component
public class AllergyIntoleranceMapper {

    public AllergyIntolerance toFhir(AllergyIntoleranceDto dto) {
        AllergyIntolerance allergy = new AllergyIntolerance();
        allergy.getMeta().addProfile("http://hl7.org/fhir/us/core/StructureDefinition/us-core-allergyintolerance");
        allergy.setClinicalStatus(new CodeableConcept().addCoding(
                new Coding("http://terminology.hl7.org/CodeSystem/allergyintolerance-clinical", dto.clinicalStatus(), dto.clinicalStatus())));
        allergy.setVerificationStatus(new CodeableConcept().addCoding(
                new Coding("http://terminology.hl7.org/CodeSystem/allergyintolerance-verification", "confirmed", "Confirmed")));
        allergy.setCode(FhirMappingSupport.concept(dto.code()));
        allergy.setPatient(FhirMappingSupport.ref("Patient", dto.patientId()));
        if (dto.reaction() != null) {
            allergy.addReaction().addManifestation(new CodeableConcept().setText(dto.reaction()));
        }
        return allergy;
    }

    public AllergyIntoleranceDto toDto(AllergyIntolerance allergy) {
        String reaction = allergy.getReaction().isEmpty() || allergy.getReactionFirstRep().getManifestation().isEmpty()
                ? null : allergy.getReactionFirstRep().getManifestationFirstRep().getText();
        return new AllergyIntoleranceDto(
                allergy.getIdElement().getIdPart(),
                allergy.getMeta() == null ? null : allergy.getMeta().getVersionId(),
                FhirMappingSupport.idOf(allergy.getPatient()),
                allergy.getClinicalStatus() == null ? null : allergy.getClinicalStatus().getCodingFirstRep().getCode(),
                FhirMappingSupport.coding(allergy.getCode()),
                reaction);
    }
}
