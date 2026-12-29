package com.harborline.carelink.fhir;

import com.harborline.carelink.common.AddressDto;
import com.harborline.carelink.common.CodingDto;
import org.hl7.fhir.r4.model.Address;
import org.hl7.fhir.r4.model.CodeableConcept;
import org.hl7.fhir.r4.model.Coding;
import org.hl7.fhir.r4.model.Reference;

public final class FhirMappingSupport {

    private FhirMappingSupport() {
    }

    public static CodeableConcept concept(CodingDto dto) {
        if (dto == null) {
            return null;
        }
        return new CodeableConcept().addCoding(new Coding(dto.system(), dto.code(), dto.display()));
    }

    public static CodingDto coding(CodeableConcept concept) {
        if (concept == null || concept.getCoding().isEmpty()) {
            return concept == null ? null : new CodingDto(null, null, concept.getText());
        }
        Coding coding = concept.getCodingFirstRep();
        return new CodingDto(coding.getSystem(), coding.getCode(), coding.getDisplay());
    }

    public static Address address(AddressDto dto) {
        if (dto == null) {
            return null;
        }
        Address address = new Address();
        if (dto.line() != null) {
            dto.line().forEach(address::addLine);
        }
        address.setCity(dto.city());
        address.setState(dto.state());
        address.setPostalCode(dto.postalCode());
        address.setCountry(dto.country());
        return address;
    }

    public static AddressDto addressDto(Address address) {
        if (address == null) {
            return null;
        }
        return new AddressDto(
                address.getLine().stream().map(line -> line.getValue()).toList(),
                address.getCity(),
                address.getState(),
                address.getPostalCode(),
                address.getCountry());
    }

    public static Reference ref(String type, String id) {
        if (id == null || id.isBlank()) {
            return null;
        }
        return new Reference(type + "/" + id);
    }

    public static String idOf(Reference reference) {
        if (reference == null || reference.getReference() == null) {
            return null;
        }
        String value = reference.getReference();
        int slash = value.lastIndexOf('/');
        return slash >= 0 ? value.substring(slash + 1) : value;
    }
}
