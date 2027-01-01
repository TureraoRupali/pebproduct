package com.harborline.carelink.dashboard;

import com.harborline.carelink.appointment.AppointmentDto;
import com.harborline.carelink.eligibility.EligibilityResultDto;
import com.harborline.carelink.priorauth.PriorAuthDto;
import com.harborline.carelink.smart.SmartDtos;

import java.util.List;

public record DashboardOverviewDto(
        Long patientsTotal,
        Long appointmentsTotal,
        Long eligibilityTotal,
        Long priorAuthTotal,
        List<AppointmentDto> todaysAppointments,
        List<EligibilityResultDto> eligibility,
        List<PriorAuthDto> priorAuth,
        List<SmartDtos.ConnectionResponse> connections) {
}
