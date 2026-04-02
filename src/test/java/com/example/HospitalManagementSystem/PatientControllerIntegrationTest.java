package com.example.HospitalManagementSystem;

import com.example.HospitalManagementSystem.config.SecurityConfig;
import com.example.HospitalManagementSystem.controller.PatientController;
import com.example.HospitalManagementSystem.entity.Patient;
import com.example.HospitalManagementSystem.enums.Gender;
import com.example.HospitalManagementSystem.security.SecurityService;
import com.example.HospitalManagementSystem.serviceInterfaces.PatientService;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PatientController.class)
@Import(SecurityConfig.class) // Imports our custom security rules
class PatientControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private PatientService patientService;

    // We must mock the custom security service used in our @PreAuthorize tags
    @MockitoBean(name = "securityService")
    private SecurityService securityService;

    private Patient samplePatient;

    @BeforeEach
    void setUp() {
        samplePatient = Patient.builder()
                .id("pat-123")
                .firstName("John")
                .lastName("Doe")
                .age(30)
                .gender(Gender.MALE)
                .build();
    }

    @Test
    @DisplayName("POST /api/v1/patient - Success (Authorized as ADMIN)")
    @WithMockUser(roles = "ADMIN") // Simulates a logged-in user with the ADMIN role
    void createPatient_AsAdmin_ShouldReturn201() throws Exception {
        when(patientService.createPatient(any(Patient.class))).thenReturn(samplePatient);

        mockMvc.perform(post("/api/v1/patient")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(samplePatient)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("pat-123"))
                .andExpect(jsonPath("$.firstName").value("John"));
    }

    @Test
    @DisplayName("POST /api/v1/patient - Forbidden (Authorized as DOCTOR)")
    @WithMockUser(roles = "DOCTOR") // Doctors are NOT allowed to create patients in our config
    void createPatient_AsDoctor_ShouldReturn403() throws Exception {
        mockMvc.perform(post("/api/v1/patient")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(samplePatient)))
                .andExpect(status().isForbidden()); // 403 Forbidden
    }

    @Test
    @DisplayName("POST /api/v1/patient - Unauthorized (No credentials)")
    void createPatient_NoAuth_ShouldReturn401() throws Exception {
        mockMvc.perform(post("/api/v1/patient")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(samplePatient)))
                .andExpect(status().isUnauthorized()); // 401 Unauthorized
    }

    @Test
    @DisplayName("GET /api/v1/patient/{id} - Success for Self (Authorized as PATIENT)")
    @WithMockUser(roles = "PATIENT")
    void getPatientById_AsSelf_ShouldReturn200() throws Exception {
        when(patientService.getPatientById("pat-123")).thenReturn(samplePatient);
        // Mock the custom @securityService.isPatientSelf(#id) to return true
        when(securityService.isPatientSelf("pat-123")).thenReturn(true);

        mockMvc.perform(get("/api/v1/patient/pat-123")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("John"));
    }

    @Test
    @DisplayName("GET /api/v1/patient/{id} - Forbidden for Other Patient (Authorized as PATIENT)")
    @WithMockUser(roles = "PATIENT")
    void getPatientById_AsOtherPatient_ShouldReturn403() throws Exception {
        // Mock the custom @securityService.isPatientSelf(#id) to return FALSE
        when(securityService.isPatientSelf("pat-999")).thenReturn(false);

        mockMvc.perform(get("/api/v1/patient/pat-999")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());
    }
}