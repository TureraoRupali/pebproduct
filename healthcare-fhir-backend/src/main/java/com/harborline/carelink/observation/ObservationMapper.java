package com.harborline.carelink.observation;

import com.harborline.carelink.common.CodingDto;
import com.harborline.carelink.fhir.FhirMappingSupport;
import org.hl7.fhir.r4.model.CodeableConcept;
import org.hl7.fhir.r4.model.Coding;
import org.hl7.fhir.r4.model.Observation;
import org.hl7.fhir.r4.model.Quantity;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ObservationMapper {

    public Observation toFhir(ObservationDto dto) {
        Observation observation = new Observation();
        boolean bloodPressure = dto.code() != null && "85354-9".equals(dto.code().code());
        observation.getMeta().addProfile(bloodPressure
                ? "http://hl7.org/fhir/us/core/StructureDefinition/us-core-blood-pressure"
                : "http://hl7.org/fhir/us/core/StructureDefinition/us-core-observation-lab");
        observation.setStatus(Observation.ObservationStatus.fromCode(dto.status()));
        if (dto.category() != null) {
            observation.addCategory(new CodeableConcept().addCoding(
                    new Coding("http://terminology.hl7.org/CodeSystem/observation-category", dto.category(), dto.category())));
        }
        observation.setCode(FhirMappingSupport.concept(dto.code()));
        observation.setSubject(FhirMappingSupport.ref("Patient", dto.patientId()));
        if (dto.encounterId() != null) {
            observation.setEncounter(FhirMappingSupport.ref("Encounter", dto.encounterId()));
        }
        if (dto.effectiveDateTime() != null) {
            observation.setEffective(new org.hl7.fhir.r4.model.DateTimeType(dto.effectiveDateTime()));
        }
        if (dto.value() != null) {
            observation.setValue(quantity(dto.value(), dto.unit()));
        }
        if (dto.components() != null) {
            for (ObservationDto.ComponentDto component : dto.components()) {
                Observation.ObservationComponentComponent fhirComponent = observation.addComponent();
                fhirComponent.setCode(FhirMappingSupport.concept(component.code()));
                if (component.value() != null) {
                    fhirComponent.setValue(quantity(component.value(), component.unit()));
                }
            }
        }
        return observation;
    }

    public ObservationDto toDto(Observation observation) {
        List<ObservationDto.ComponentDto> components = observation.getComponent().stream()
                .map(component -> new ObservationDto.ComponentDto(
                        FhirMappingSupport.coding(component.getCode()),
                        component.getValueQuantity() == null ? null : component.getValueQuantity().getValue(),
                        component.getValueQuantity() == null ? null : component.getValueQuantity().getUnit()))
                .toList();
        return new ObservationDto(
                observation.getIdElement().getIdPart(),
                observation.getMeta() == null ? null : observation.getMeta().getVersionId(),
                FhirMappingSupport.idOf(observation.getSubject()),
                FhirMappingSupport.idOf(observation.getEncounter()),
                observation.getStatus() == null ? null : observation.getStatus().toCode(),
                observation.getCategory().isEmpty() ? null : observation.getCategoryFirstRep().getCodingFirstRep().getCode(),
                FhirMappingSupport.coding(observation.getCode()),
                observation.getEffectiveDateTimeType() == null ? null : observation.getEffectiveDateTimeType().asStringValue(),
                observation.getValueQuantity() == null ? null : observation.getValueQuantity().getValue(),
                observation.getValueQuantity() == null ? null : observation.getValueQuantity().getUnit(),
                components);
    }

    private Quantity quantity(java.math.BigDecimal value, String unit) {
        Quantity quantity = new Quantity().setValue(value).setUnit(unit).setSystem("http://unitsofmeasure.org");
        if ("mmHg".equals(unit)) {
            quantity.setCode("mm[Hg]");
        }
        return quantity;
    }
}
