package com.harborline.carelink.practitioner;

import com.harborline.carelink.config.HarborlineProperties;
import org.hl7.fhir.r4.model.ContactPoint;
import org.hl7.fhir.r4.model.Practitioner;
import org.springframework.stereotype.Component;

@Component
public class PractitionerMapper {

    private final HarborlineProperties properties;

    public PractitionerMapper(HarborlineProperties properties) {
        this.properties = properties;
    }

    public Practitioner toFhir(PractitionerDto dto) {
        Practitioner practitioner = new Practitioner();
        practitioner.getMeta().addProfile("http://hl7.org/fhir/us/core/StructureDefinition/us-core-practitioner");
        practitioner.addIdentifier().setSystem(properties.getNpiSystem()).setValue(dto.npi());
        var name = practitioner.addName().setFamily(dto.familyName()).addGiven(dto.givenName());
        if (dto.prefix() != null) {
            name.addPrefix(dto.prefix());
        }
        if (dto.phone() != null) {
            practitioner.addTelecom().setSystem(ContactPoint.ContactPointSystem.PHONE).setValue(dto.phone());
        }
        return practitioner;
    }

    public PractitionerDto toDto(Practitioner practitioner) {
        String npi = practitioner.getIdentifier().stream()
                .filter(id -> properties.getNpiSystem().equals(id.getSystem()))
                .map(id -> id.getValue()).findFirst().orElse(null);
        String phone = practitioner.getTelecom().isEmpty() ? null : practitioner.getTelecomFirstRep().getValue();
        String prefix = practitioner.getName().isEmpty() || practitioner.getNameFirstRep().getPrefix().isEmpty()
                ? null : practitioner.getNameFirstRep().getPrefixAsSingleString();
        return new PractitionerDto(
                practitioner.getIdElement().getIdPart(),
                practitioner.getMeta() == null ? null : practitioner.getMeta().getVersionId(),
                practitioner.getName().isEmpty() ? null : practitioner.getNameFirstRep().getFamily(),
                practitioner.getName().isEmpty() ? null : practitioner.getNameFirstRep().getGivenAsSingleString(),
                npi,
                phone,
                prefix);
    }
}
