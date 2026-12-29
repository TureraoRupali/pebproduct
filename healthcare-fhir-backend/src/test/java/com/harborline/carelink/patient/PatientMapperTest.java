package com.harborline.carelink.patient;

import com.harborline.carelink.common.AddressDto;
import com.harborline.carelink.config.HarborlineProperties;
import org.hl7.fhir.r4.model.Patient;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PatientMapperTest {

    @Test
    void mapsRegistrationDtoToUsCorePatient() {
        PatientMapper mapper = new PatientMapper(new HarborlineProperties());
        PatientDto dto = new PatientDto(
                null, null, "HL-100245", "Okonkwo", "James", "1958-04-02", "male",
                "617-555-0148", "james.okonkwo@example.com",
                new AddressDto(List.of("18 Harbor Street"), "Boston", "MA", "02115", "US"));

        Patient patient = mapper.toFhir(dto);

        assertEquals("HL-100245", patient.getIdentifierFirstRep().getValue());
        assertEquals("https://fhir.harborline.example/identifier/mrn", patient.getIdentifierFirstRep().getSystem());
        assertEquals("Okonkwo", patient.getNameFirstRep().getFamily());
        assertEquals("James", patient.getNameFirstRep().getGivenAsSingleString());
        assertEquals("1958-04-02", patient.getBirthDateElement().asStringValue());
        assertEquals("male", patient.getGender().toCode());
        assertTrue(patient.getMeta().getProfile().stream()
                .anyMatch(profile -> profile.getValue().contains("us-core-patient")));
    }
}
