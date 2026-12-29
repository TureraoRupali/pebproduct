package com.harborline.carelink.eligibility;

import java.util.List;

public record EligibilityResultDto(
        String requestId,
        String responseId,
        String patientId,
        String coverageId,
        String outcome,
        boolean inforce,
        String payerName,
        String memberId,
        String planName,
        List<BenefitDto> benefits,
        String disposition) {

    public record BenefitDto(String category, String network, String benefit, String value) {
    }
}
