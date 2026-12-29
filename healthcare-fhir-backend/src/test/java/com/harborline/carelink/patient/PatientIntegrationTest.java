package com.harborline.carelink.patient;

import com.harborline.carelink.CarelinkApplication;
import com.harborline.carelink.audit.AuditEventRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = CarelinkApplication.class)
@AutoConfigureMockMvc
@Testcontainers
@ActiveProfiles("test")
@Import(PatientIntegrationTest.JwtTestConfig.class)
class PatientIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16")
            .withDatabaseName("harborline")
            .withUsername("harborline")
            .withPassword("change-me-local");

    @DynamicPropertySource
    static void datasource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () -> postgres.getJdbcUrl() + "&options=-c TimeZone=UTC");
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AuditEventRepository auditEventRepository;

    @Test
    void createSearchAndAuditPatient() throws Exception {
        mockMvc.perform(post("/api/patients")
                        .header("Authorization", "Bearer test-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "mrn": "HL-100245",
                                  "familyName": "Okonkwo",
                                  "givenName": "James",
                                  "birthDate": "1958-04-02",
                                  "gender": "male",
                                  "phone": "617-555-0148",
                                  "email": "james.okonkwo@example.com",
                                  "address": {
                                    "line": ["18 Harbor Street"],
                                    "city": "Boston",
                                    "state": "MA",
                                    "postalCode": "02115",
                                    "country": "US"
                                  }
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.mrn").value("HL-100245"));

        mockMvc.perform(get("/api/patients")
                        .header("Authorization", "Bearer test-token")
                        .param("family", "Okonkwo")
                        .param("birthdate", "1958-04-02"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].familyName").value("Okonkwo"));

        assertFalse(auditEventRepository.findAll().isEmpty());
    }

    @TestConfiguration
    static class JwtTestConfig {
        @Bean
        @Primary
        JwtDecoder jwtDecoder() {
            return token -> Jwt.withTokenValue(token)
                    .header("alg", "none")
                    .subject("it-admin")
                    .claim("preferred_username", "admin")
                    .claim("realm_access", Map.of("roles", List.of("ADMIN", "CARE_COORDINATOR", "REGISTRAR")))
                    .issuedAt(Instant.now())
                    .expiresAt(Instant.now().plusSeconds(600))
                    .build();
        }
    }
}
