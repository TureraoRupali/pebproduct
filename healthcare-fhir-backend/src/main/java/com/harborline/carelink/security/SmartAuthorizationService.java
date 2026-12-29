package com.harborline.carelink.security;

import ca.uhn.fhir.rest.api.RestOperationTypeEnum;
import ca.uhn.fhir.rest.api.server.RequestDetails;
import ca.uhn.fhir.rest.server.exceptions.ForbiddenOperationException;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hl7.fhir.r4.model.AllergyIntolerance;
import org.hl7.fhir.r4.model.Appointment;
import org.hl7.fhir.r4.model.Condition;
import org.hl7.fhir.r4.model.DiagnosticReport;
import org.hl7.fhir.r4.model.Encounter;
import org.hl7.fhir.r4.model.MedicationRequest;
import org.hl7.fhir.r4.model.Observation;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.Procedure;
import org.hl7.fhir.r4.model.Reference;
import org.hl7.fhir.r4.model.Resource;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Locale;
import java.util.Set;

@Service
public class SmartAuthorizationService {

    private final CurrentUser currentUser;

    public SmartAuthorizationService(CurrentUser currentUser) {
        this.currentUser = currentUser;
    }

    public boolean isAdmin() {
        return currentUser.hasRole("ADMIN");
    }

    public void authorizeFhir(RequestDetails requestDetails) {
        String type = requestDetails.getResourceName();
        RestOperationTypeEnum operation = requestDetails.getRestOperationType();
        boolean write = operation == RestOperationTypeEnum.CREATE
                || operation == RestOperationTypeEnum.UPDATE
                || operation == RestOperationTypeEnum.PATCH
                || operation == RestOperationTypeEnum.DELETE
                || operation == RestOperationTypeEnum.TRANSACTION
                || operation == RestOperationTypeEnum.BATCH;
        if (hasSmartScopes()) {
            if (type != null && !scopeAllows(type, write)) {
                throw new ForbiddenOperationException("SMART scope does not allow this operation");
            }
            if (write && currentUser.hasRole("REGISTRAR") && type != null
                    && !Set.of("Patient", "Organization", "Appointment", "Practitioner").contains(type)) {
                throw new ForbiddenOperationException("Registrar cannot write this resource");
            }
            return;
        }
        if (write) {
            authorizeRoleWrite(type);
        } else if (currentUser.roles().isEmpty()) {
            throw new ForbiddenOperationException("Authenticated role is required");
        }
        if (currentUser.hasRole("AUDITOR") && write) {
            throw new ForbiddenOperationException("Auditor cannot write clinical resources");
        }
    }

    public void assertPatientCompartment(Resource resource) {
        String patient = currentUser.patientClaim();
        if (patient == null || patient.isBlank() || !hasPatientScope()) {
            return;
        }
        String resourcePatient = patientIdOf(resource);
        if (resource instanceof Patient) {
            resourcePatient = resource.getIdElement().getIdPart();
        }
        if (resourcePatient != null && !patient.equals(resourcePatient)) {
            throw new ForbiddenOperationException("Patient compartment does not include this resource");
        }
    }

    public boolean canReadType(String resourceType) {
        if (!hasSmartScopes()) {
            return !currentUser.roles().isEmpty();
        }
        return scopeAllows(resourceType, false);
    }

    public boolean canWriteType(String resourceType) {
        if (!hasSmartScopes()) {
            try {
                authorizeRoleWrite(resourceType);
                return true;
            } catch (ForbiddenOperationException ex) {
                return false;
            }
        }
        return scopeAllows(resourceType, true);
    }

    public boolean hasSmartScopes() {
        String scope = currentUser.scope();
        return scope.contains("patient/") || scope.contains("user/") || scope.contains("system/");
    }

    public boolean hasPatientScope() {
        return Arrays.stream(currentUser.scope().split(" "))
                .anyMatch(value -> value.startsWith("patient/"));
    }

    public boolean scopeAllows(String resourceType, boolean write) {
        String scope = currentUser.scope();
        if (scope.isBlank()) {
            return false;
        }
        for (String value : scope.split(" ")) {
            ParsedScope parsed = ParsedScope.parse(value);
            if (parsed == null) {
                continue;
            }
            if (!parsed.resource.equals("*") && !parsed.resource.equalsIgnoreCase(resourceType)) {
                continue;
            }
            if (write && parsed.write) {
                return true;
            }
            if (!write && parsed.read) {
                return true;
            }
        }
        return false;
    }

    private void authorizeRoleWrite(String type) {
        Set<String> roles = currentUser.roles();
        if (roles.contains("ADMIN") || roles.contains("CLINICIAN") || roles.contains("CARE_COORDINATOR")) {
            if (roles.contains("CARE_COORDINATOR") && "Patient".equals(type)) {
                return;
            }
            return;
        }
        if (roles.contains("REGISTRAR") && type != null
                && Set.of("Patient", "Organization", "Appointment", "Practitioner", "PractitionerRole").contains(type)) {
            return;
        }
        throw new ForbiddenOperationException("Role does not allow this write");
    }

    public String patientIdOf(Resource resource) {
        Reference reference = switch (resource) {
            case Observation observation -> observation.getSubject();
            case Encounter encounter -> encounter.getSubject();
            case Condition condition -> condition.getSubject();
            case MedicationRequest request -> request.getSubject();
            case AllergyIntolerance allergy -> allergy.getPatient();
            case DiagnosticReport report -> report.getSubject();
            case Procedure procedure -> procedure.getSubject();
            case Appointment appointment -> appointment.getParticipant().stream()
                    .map(Appointment.AppointmentParticipantComponent::getActor)
                    .filter(actor -> actor.getReference() != null && actor.getReference().startsWith("Patient/"))
                    .findFirst()
                    .orElse(null);
            case Patient patient -> new Reference("Patient/" + patient.getIdElement().getIdPart());
            default -> null;
        };
        if (reference == null || reference.getReference() == null) {
            return resource instanceof Patient ? resource.getIdElement().getIdPart() : null;
        }
        String value = reference.getReference();
        int slash = value.lastIndexOf('/');
        return slash >= 0 ? value.substring(slash + 1) : value;
    }

    private record ParsedScope(String resource, boolean read, boolean write) {
        static ParsedScope parse(String raw) {
            String value = raw.toLowerCase(Locale.ROOT);
            int slash = value.indexOf('/');
            int dot = value.indexOf('.');
            if (slash < 0 || dot < 0 || dot < slash) {
                return null;
            }
            String resource = raw.substring(slash + 1, raw.indexOf('.'));
            String rights = value.substring(dot + 1);
            boolean read = rights.contains("r") || rights.contains("s") || rights.equals("*") || rights.contains("c")
                    || rights.contains("u") || rights.contains("d");
            boolean write = rights.contains("c") || rights.contains("u") || rights.contains("d") || rights.equals("*")
                    || rights.contains("cruds");
            if (rights.equals("rs") || rights.equals("r") || rights.equals("s")) {
                write = false;
                read = true;
            }
            if (rights.contains("cruds") || rights.equals("*")) {
                read = true;
                write = true;
            }
            return new ParsedScope(resource, read, write);
        }
    }
}
