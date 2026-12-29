package com.harborline.carelink.priorauth;

public record PriorAuthDto(
        String claimId,
        String claimResponseId,
        String patientId,
        String coverageId,
        String serviceCode,
        String serviceDisplay,
        boolean required,
        String outcome,
        String disposition) {
}
