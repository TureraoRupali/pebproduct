package com.harborline.carelink.fhir;

import ca.uhn.fhir.jpa.api.dao.DaoRegistry;
import ca.uhn.fhir.jpa.api.dao.IFhirResourceDao;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

@Component
public class DaoRegistryWarmup {

    @Autowired
    private DaoRegistry daoRegistry;

    @Autowired
    private ApplicationContext applicationContext;

    @PostConstruct
    public void start() {
        daoRegistry.setSupportedResourceTypes(
                "Patient",
                "Practitioner",
                "Organization",
                "PractitionerRole",
                "Encounter",
                "Observation",
                "Condition",
                "MedicationRequest",
                "AllergyIntolerance",
                "DiagnosticReport",
                "Procedure",
                "Appointment",
                "Coverage",
                "CoverageEligibilityRequest",
                "CoverageEligibilityResponse",
                "Claim",
                "ClaimResponse",
                "Provenance",
                "SearchParameter",
                "Bundle",
                "Task");
        if (applicationContext.getBeansOfType(IFhirResourceDao.class).isEmpty()) {
            throw new IllegalStateException("No FHIR resource DAOs were registered");
        }
    }
}
