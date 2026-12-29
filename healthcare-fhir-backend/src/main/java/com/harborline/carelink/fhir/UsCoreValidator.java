package com.harborline.carelink.fhir;

import ca.uhn.fhir.context.FhirContext;
import ca.uhn.fhir.context.support.DefaultProfileValidationSupport;
import ca.uhn.fhir.validation.FhirValidator;
import ca.uhn.fhir.validation.ValidationResult;
import com.harborline.carelink.common.ApiException;
import com.harborline.carelink.config.HarborlineProperties;
import jakarta.annotation.PostConstruct;
import org.hl7.fhir.common.hapi.validation.support.CommonCodeSystemsTerminologyService;
import org.hl7.fhir.common.hapi.validation.support.InMemoryTerminologyServerValidationSupport;
import org.hl7.fhir.common.hapi.validation.support.NpmPackageValidationSupport;
import org.hl7.fhir.common.hapi.validation.support.SnapshotGeneratingValidationSupport;
import org.hl7.fhir.common.hapi.validation.support.ValidationSupportChain;
import org.hl7.fhir.common.hapi.validation.validator.FhirInstanceValidator;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class UsCoreValidator {

    private static final Logger log = LoggerFactory.getLogger(UsCoreValidator.class);

    private final FhirContext fhirContext;
    private final HarborlineProperties properties;
    private final ResourceLoader resourceLoader;
    private FhirValidator validator;

    public UsCoreValidator(FhirContext fhirContext, HarborlineProperties properties, ResourceLoader resourceLoader) {
        this.fhirContext = fhirContext;
        this.properties = properties;
        this.resourceLoader = resourceLoader;
    }

    @PostConstruct
    public void start() {
        ValidationSupportChain chain;
        try {
            NpmPackageValidationSupport npm = new NpmPackageValidationSupport(fhirContext);
            Resource resource = resourceLoader.getResource(properties.getUsCorePackage());
            npm.loadPackageFromClasspath(properties.getUsCorePackage().replace("classpath:", "classpath:"));
            if (!resource.exists()) {
                throw new IllegalStateException("US Core package is missing");
            }
            chain = new ValidationSupportChain(
                    new DefaultProfileValidationSupport(fhirContext),
                    npm,
                    new CommonCodeSystemsTerminologyService(fhirContext),
                    new InMemoryTerminologyServerValidationSupport(fhirContext),
                    new SnapshotGeneratingValidationSupport(fhirContext));
            log.info("US Core validator loaded from {}", properties.getUsCorePackage());
        } catch (Exception ex) {
            log.warn("US Core package could not be loaded; falling back to FHIR R4 base validation");
            chain = new ValidationSupportChain(
                    new DefaultProfileValidationSupport(fhirContext),
                    new CommonCodeSystemsTerminologyService(fhirContext),
                    new InMemoryTerminologyServerValidationSupport(fhirContext),
                    new SnapshotGeneratingValidationSupport(fhirContext));
        }
        FhirInstanceValidator instanceValidator = new FhirInstanceValidator(chain);
        instanceValidator.setAnyExtensionsAllowed(true);
        instanceValidator.setErrorForUnknownProfiles(false);
        validator = fhirContext.newValidator();
        validator.registerValidatorModule(instanceValidator);
    }

    public void validateOrThrow(IBaseResource resource) {
        ValidationResult result = validator.validateWithResult(resource);
        if (result.isSuccessful()) {
            return;
        }
        List<ApiException.Issue> issues = result.getMessages().stream()
                .filter(message -> message.getSeverity() == ca.uhn.fhir.validation.ResultSeverityEnum.ERROR
                        || message.getSeverity() == ca.uhn.fhir.validation.ResultSeverityEnum.FATAL)
                .map(message -> new ApiException.Issue(
                        message.getSeverity().getCode(),
                        "processing",
                        message.getLocationString()))
                .toList();
        if (issues.isEmpty()) {
            return;
        }
        String detail = result.getMessages().stream()
                .filter(message -> message.getSeverity() == ca.uhn.fhir.validation.ResultSeverityEnum.ERROR
                        || message.getSeverity() == ca.uhn.fhir.validation.ResultSeverityEnum.FATAL)
                .map(ca.uhn.fhir.validation.SingleValidationMessage::getMessage)
                .findFirst()
                .orElse("FHIR validation failed");
        throw ApiException.validation(detail, issues);
    }

    public ValidationResult validate(IBaseResource resource) {
        return validator.validateWithResult(resource);
    }
}
