package com.harborline.carelink.dashboard;

import com.harborline.carelink.appointment.AppointmentApplicationService;
import com.harborline.carelink.appointment.AppointmentDto;
import com.harborline.carelink.common.ApiResponse;
import com.harborline.carelink.eligibility.EligibilityApplicationService;
import com.harborline.carelink.eligibility.EligibilityResultDto;
import com.harborline.carelink.patient.PatientApplicationService;
import com.harborline.carelink.patient.PatientDto;
import com.harborline.carelink.priorauth.PriorAuthApplicationService;
import com.harborline.carelink.priorauth.PriorAuthDto;
import com.harborline.carelink.security.CurrentUser;
import com.harborline.carelink.smart.SmartApplicationService;
import com.harborline.carelink.smart.SmartDtos;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

@Service
public class DashboardApplicationService {

    private final PatientApplicationService patients;
    private final AppointmentApplicationService appointments;
    private final EligibilityApplicationService eligibility;
    private final PriorAuthApplicationService priorAuth;
    private final SmartApplicationService smart;
    private final CurrentUser currentUser;
    private final Clock clock;

    public DashboardApplicationService(
            PatientApplicationService patients,
            AppointmentApplicationService appointments,
            EligibilityApplicationService eligibility,
            PriorAuthApplicationService priorAuth,
            SmartApplicationService smart,
            CurrentUser currentUser,
            Clock clock) {
        this.patients = patients;
        this.appointments = appointments;
        this.eligibility = eligibility;
        this.priorAuth = priorAuth;
        this.smart = smart;
        this.currentUser = currentUser;
        this.clock = clock;
    }

    public DashboardOverviewDto overview() {
        ApiResponse<List<PatientDto>> patientPage = safe(() -> patients.search(null, null, null, null, null, null, null, 0, 1, List.of()));
        String today = LocalDate.now(clock).toString();
        ApiResponse<List<AppointmentDto>> todayPage = safe(() -> appointments.search(null, null, null, today, 0, 8, List.of("date,asc")));
        ApiResponse<List<AppointmentDto>> appointmentPage = safe(() -> appointments.search(null, null, null, null, 0, 1, List.of()));
        ApiResponse<List<EligibilityResultDto>> eligibilityPage = safe(() -> eligibility.search(null, 0, 20));
        ApiResponse<List<PriorAuthDto>> priorAuthPage = safe(() -> priorAuth.search(null, 0, 20));
        return new DashboardOverviewDto(
                total(patientPage),
                total(appointmentPage),
                total(eligibilityPage),
                total(priorAuthPage),
                data(todayPage),
                data(eligibilityPage),
                data(priorAuthPage),
                connections());
    }

    private List<SmartDtos.ConnectionResponse> connections() {
        if (!currentUser.hasRole("CARE_COORDINATOR") && !currentUser.hasRole("CLINICIAN") && !currentUser.hasRole("ADMIN")) {
            return List.of();
        }
        try {
            return smart.listConnections();
        } catch (RuntimeException ex) {
            return List.of();
        }
    }

    private static <T> ApiResponse<List<T>> safe(SearchCall<T> call) {
        try {
            return call.get();
        } catch (RuntimeException ex) {
            return ApiResponse.page(List.of(), null);
        }
    }

    private static Long total(ApiResponse<?> page) {
        return page == null || page.meta() == null ? null : page.meta().totalElements();
    }

    private static <T> List<T> data(ApiResponse<List<T>> page) {
        return page == null || page.data() == null ? List.of() : page.data();
    }

    @FunctionalInterface
    private interface SearchCall<T> {
        ApiResponse<List<T>> get();
    }
}
