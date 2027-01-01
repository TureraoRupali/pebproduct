package com.harborline.carelink.patient;

import com.harborline.carelink.common.ApiExceptionHandler;
import com.harborline.carelink.common.ApiResponse;
import com.harborline.carelink.common.PageMeta;
import com.harborline.carelink.security.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = PatientController.class)
@AutoConfigureMockMvc
@Import({ApiExceptionHandler.class, SecurityConfig.class})
class PatientControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PatientApplicationService service;

    @MockitoBean
    private org.springframework.security.oauth2.jwt.JwtDecoder jwtDecoder;

    @Test
    void unauthenticatedRequestIsRejected() throws Exception {
        mockMvc.perform(get("/api/patients"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void corsPreflightAllowsLocalFrontend() throws Exception {
        mockMvc.perform(options("/api/patients")
                        .header("Origin", "http://localhost:4200")
                        .header("Access-Control-Request-Method", "GET")
                        .header("Access-Control-Request-Headers", "Authorization"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:4200"))
                .andExpect(header().string("Access-Control-Allow-Credentials", "true"));
    }

    @Test
    @WithMockUser(roles = "AUDITOR")
    void auditorCannotCreatePatient() throws Exception {
        mockMvc.perform(post("/api/patients")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"mrn":"HL-1","familyName":"Okonkwo","givenName":"James","birthDate":"1958-04-02","gender":"male"}
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "REGISTRAR")
    void createReturnsEnvelope() throws Exception {
        when(service.create(any())).thenReturn(new PatientDto(
                "pat-1", "1", "HL-1", "Okonkwo", "James", "1958-04-02", "male", null, null, null));
        mockMvc.perform(post("/api/patients")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"mrn":"HL-1","familyName":"Okonkwo","givenName":"James","birthDate":"1958-04-02","gender":"male"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.id").value("pat-1"));
    }

    @Test
    @WithMockUser(roles = "CARE_COORDINATOR")
    void searchReturnsPageEnvelope() throws Exception {
        when(service.search(any(), any(), any(), any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(ApiResponse.page(List.of(), new PageMeta(0, 20, 0, 0, List.of())));
        mockMvc.perform(get("/api/patients").param("family", "Okonkwo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.meta.size").value(20));
    }

    @Test
    @WithMockUser(roles = "REGISTRAR")
    void missingRequiredFieldReturns400() throws Exception {
        mockMvc.perform(post("/api/patients")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"familyName":"Okonkwo"}
                                """))
                .andExpect(status().isBadRequest());
    }
}
