package com.harborline.carelink.fhir;

import ca.uhn.fhir.interceptor.api.Hook;
import ca.uhn.fhir.interceptor.api.Interceptor;
import ca.uhn.fhir.interceptor.api.Pointcut;
import ca.uhn.fhir.rest.api.RestOperationTypeEnum;
import ca.uhn.fhir.rest.api.server.RequestDetails;
import ca.uhn.fhir.rest.server.exceptions.ForbiddenOperationException;
import ca.uhn.fhir.rest.server.exceptions.UnprocessableEntityException;
import com.harborline.carelink.audit.AuditService;
import com.harborline.carelink.realtime.FhirChangeEvent;
import com.harborline.carelink.security.SmartAuthorizationService;
import org.springframework.context.ApplicationEventPublisher;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hl7.fhir.r4.model.Bundle;
import org.hl7.fhir.r4.model.OperationOutcome;
import org.springframework.stereotype.Component;

@Interceptor
@Component
public class HarborlineFhirInterceptor {

    private final UsCoreValidator validator;
    private final SmartAuthorizationService authorizationService;
    private final AuditService auditService;
    private final ApplicationEventPublisher events;

    public HarborlineFhirInterceptor(
            UsCoreValidator validator,
            SmartAuthorizationService authorizationService,
            AuditService auditService,
            ApplicationEventPublisher events) {
        this.validator = validator;
        this.authorizationService = authorizationService;
        this.auditService = auditService;
        this.events = events;
    }

    @Hook(Pointcut.SERVER_INCOMING_REQUEST_POST_PROCESSED)
    public boolean authorize(RequestDetails requestDetails) {
        if (requestDetails.getRestOperationType() == RestOperationTypeEnum.METADATA) {
            return true;
        }
        authorizationService.authorizeFhir(requestDetails);
        return true;
    }

    @Hook(Pointcut.SERVER_INCOMING_REQUEST_PRE_HANDLED)
    public void validateWrite(RequestDetails requestDetails, IBaseResource resource) {
        RestOperationTypeEnum operation = requestDetails.getRestOperationType();
        if (operation == RestOperationTypeEnum.DELETE) {
            String type = requestDetails.getResourceName();
            if (!"Patient".equals(type) || !authorizationService.isAdmin()) {
                throw new ForbiddenOperationException("DELETE is allowed only for Patient by ADMIN");
            }
        }
        if (resource != null && (operation == RestOperationTypeEnum.CREATE
                || operation == RestOperationTypeEnum.UPDATE
                || operation == RestOperationTypeEnum.TRANSACTION
                || operation == RestOperationTypeEnum.BATCH)) {
            if (resource instanceof Bundle bundle) {
                for (Bundle.BundleEntryComponent entry : bundle.getEntry()) {
                    if (entry.getResource() != null) {
                        failIfInvalid(entry.getResource());
                    }
                }
            } else {
                failIfInvalid(resource);
            }
        }
    }

    @Hook(Pointcut.SERVER_PROCESSING_COMPLETED)
    public void audit(RequestDetails requestDetails) {
        RestOperationTypeEnum operation = requestDetails.getRestOperationType();
        if (operation == null || operation == RestOperationTypeEnum.METADATA) {
            return;
        }
        String action = switch (operation) {
            case CREATE, UPDATE, PATCH -> "WRITE";
            case DELETE -> "DELETE";
            case TRANSACTION, BATCH -> "WRITE";
            default -> "READ";
        };
        String type = requestDetails.getResourceName() == null ? "Bundle" : requestDetails.getResourceName();
        String id = requestDetails.getId() == null ? null : requestDetails.getId().getIdPart();
        auditService.record(action, type, id, "SUCCESS");
        if (!"READ".equals(action)) {
            events.publishEvent(new FhirChangeEvent(action, type, id, java.time.Instant.now()));
        }
    }

    private void failIfInvalid(IBaseResource resource) {
        var result = validator.validate(resource);
        if (!result.isSuccessful()) {
            boolean hasError = result.getMessages().stream().anyMatch(message ->
                    message.getSeverity() == ca.uhn.fhir.validation.ResultSeverityEnum.ERROR
                            || message.getSeverity() == ca.uhn.fhir.validation.ResultSeverityEnum.FATAL);
            if (hasError) {
                OperationOutcome outcome = new OperationOutcome();
                result.getMessages().stream()
                        .filter(message -> message.getSeverity() == ca.uhn.fhir.validation.ResultSeverityEnum.ERROR
                                || message.getSeverity() == ca.uhn.fhir.validation.ResultSeverityEnum.FATAL)
                        .forEach(message -> outcome.addIssue()
                                .setSeverity(OperationOutcome.IssueSeverity.ERROR)
                                .setCode(OperationOutcome.IssueType.PROCESSING)
                                .setDiagnostics(message.getMessage()));
                throw new UnprocessableEntityException("FHIR validation failed", outcome);
            }
        }
    }
}
