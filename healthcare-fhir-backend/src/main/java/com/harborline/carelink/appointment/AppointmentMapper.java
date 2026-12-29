package com.harborline.carelink.appointment;

import com.harborline.carelink.fhir.FhirMappingSupport;
import org.hl7.fhir.r4.model.Appointment;
import org.springframework.stereotype.Component;

@Component
public class AppointmentMapper {

    public Appointment toFhir(AppointmentDto dto) {
        Appointment appointment = new Appointment();
        appointment.setStatus(Appointment.AppointmentStatus.fromCode(dto.status()));
        appointment.setStartElement(new org.hl7.fhir.r4.model.InstantType(dto.start()));
        appointment.setEndElement(new org.hl7.fhir.r4.model.InstantType(dto.end()));
        appointment.setDescription(dto.description());
        appointment.addParticipant()
                .setActor(FhirMappingSupport.ref("Patient", dto.patientId()))
                .setStatus(Appointment.ParticipationStatus.ACCEPTED);
        appointment.addParticipant()
                .setActor(FhirMappingSupport.ref("Practitioner", dto.practitionerId()))
                .setStatus(Appointment.ParticipationStatus.ACCEPTED);
        return appointment;
    }

    public AppointmentDto toDto(Appointment appointment) {
        String patientId = appointment.getParticipant().stream()
                .map(participant -> FhirMappingSupport.idOf(participant.getActor()))
                .filter(id -> appointment.getParticipant().stream()
                        .anyMatch(p -> p.getActor() != null && p.getActor().getReference() != null
                                && p.getActor().getReference().contains("Patient/")))
                .findFirst().orElse(null);
        String practitionerId = appointment.getParticipant().stream()
                .filter(p -> p.getActor() != null && p.getActor().getReference() != null
                        && p.getActor().getReference().contains("Practitioner/"))
                .map(p -> FhirMappingSupport.idOf(p.getActor()))
                .findFirst().orElse(null);
        String resolvedPatient = appointment.getParticipant().stream()
                .filter(p -> p.getActor() != null && p.getActor().getReference() != null
                        && p.getActor().getReference().contains("Patient/"))
                .map(p -> FhirMappingSupport.idOf(p.getActor()))
                .findFirst().orElse(patientId);
        return new AppointmentDto(
                appointment.getIdElement().getIdPart(),
                appointment.getMeta() == null ? null : appointment.getMeta().getVersionId(),
                appointment.getStatus() == null ? null : appointment.getStatus().toCode(),
                appointment.getStartElement() == null ? null : appointment.getStartElement().asStringValue(),
                appointment.getEndElement() == null ? null : appointment.getEndElement().asStringValue(),
                resolvedPatient,
                practitionerId,
                appointment.getDescription());
    }
}
