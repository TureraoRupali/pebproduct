package com.harborline.carelink.eligibility;

import com.harborline.carelink.coverage.CoverageDto;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class LocalPayerAdjudicator {

    public EligibilityResultDto.BenefitDto[] benefits(boolean inforce) {
        if (!inforce) {
            return new EligibilityResultDto.BenefitDto[0];
        }
        return new EligibilityResultDto.BenefitDto[] {
                new EligibilityResultDto.BenefitDto("medical", "in", "deductible", "1500 USD remaining"),
                new EligibilityResultDto.BenefitDto("medical", "in", "copay", "40 USD office visit"),
                new EligibilityResultDto.BenefitDto("medical", "in", "coinsurance", "20 percent after deductible"),
                new EligibilityResultDto.BenefitDto("prior-authorization", "in", "required", "MRI, surgery, specialty drugs")
        };
    }

    public boolean priorAuthRequired(String serviceCode) {
        if (serviceCode == null) {
            return false;
        }
        return serviceCode.startsWith("7") || serviceCode.startsWith("2") || "J1745".equalsIgnoreCase(serviceCode);
    }

    public String priorAuthDecision(boolean coverageActive, String serviceCode) {
        if (!coverageActive) {
            return "denied";
        }
        if (!priorAuthRequired(serviceCode)) {
            return "approved";
        }
        return "approved";
    }

    public String planName(CoverageDto coverage) {
        return coverage.planName() == null ? "Harborline Local PPO" : coverage.planName();
    }
}
