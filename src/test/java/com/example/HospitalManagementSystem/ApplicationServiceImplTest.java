package com.example.HospitalManagementSystem;

import com.example.HospitalManagementSystem.entity.Appointment;
import com.example.HospitalManagementSystem.enums.AppointmentStatus;
import com.example.HospitalManagementSystem.repository.AppointmentRepository;
import com.example.HospitalManagementSystem.service.AppointmentServiceImpl;
import com.example.HospitalManagementSystem.serviceInterfaces.WebhookService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceImplTest {

    @Mock
    private AppointmentRepository appointmentRepository;

    @Mock
    private WebhookService webhookService;

    // InjectMocks creates an instance of the implementation and injects the mocks into it
    @InjectMocks
    private AppointmentServiceImpl appointmentService;

    private Appointment sampleAppointment;

    @BeforeEach
    void setUp() {
        // This runs before every test to give us a fresh, predictable data object
        sampleAppointment = Appointment.builder()
                .id("appt-123")
                .patientId("patient-1")
                .doctorId("doctor-1")
                .appointmentDate(LocalDateTime.now().plusDays(2))
                .timeSlot("10:00-10:30")
                .status(AppointmentStatus.SCHEDULED)
                .build();
    }

    @Test
    @DisplayName("Should successfully create an appointment and trigger webhook")
    void createAppointment_Success() {
        // Arrange (Set up the mocked behavior)
        when(appointmentRepository.save(any(Appointment.class))).thenReturn(sampleAppointment);

        // Act (Call the method we are testing)
        Appointment created = appointmentService.createAppointment(sampleAppointment);

        // Assert (Verify the results)
        assertNotNull(created);
        assertEquals(AppointmentStatus.SCHEDULED, created.getStatus());

        // Verify that the repository save was called exactly once
        verify(appointmentRepository, times(1)).save(sampleAppointment);
        // Verify that the webhook was triggered exactly once with the right event
        verify(webhookService, times(1)).triggerWebhook(eq("APPOINTMENT_SCHEDULED"), any());
    }

    @Test
    @DisplayName("Should return appointment when valid ID is provided")
    void getAppointmentById_WhenExists_ShouldReturnAppointment() {
        // Arrange
        when(appointmentRepository.findById("appt-123")).thenReturn(Optional.of(sampleAppointment));

        // Act
        Appointment found = appointmentService.getAppointmentById("appt-123");

        // Assert
        assertNotNull(found);
        assertEquals("appt-123", found.getId());
    }

    @Test
    @DisplayName("Should throw exception when appointment ID does not exist")
    void getAppointmentById_WhenNotExists_ShouldThrowException() {
        // Arrange
        when(appointmentRepository.findById("invalid-id")).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            appointmentService.getAppointmentById("invalid-id");
        });

        assertTrue(exception.getMessage().contains("Appointment not found"));
    }

    @Test
    @DisplayName("Should update appointment status and trigger webhook")
    void updateAppointmentStatus_Success() {
        // Arrange
        when(appointmentRepository.findById("appt-123")).thenReturn(Optional.of(sampleAppointment));
        when(appointmentRepository.save(any(Appointment.class))).thenReturn(sampleAppointment);

        // Act
        Appointment updated = appointmentService.updateAppointmentStatus("appt-123", AppointmentStatus.CANCELLED);

        // Assert
        assertEquals(AppointmentStatus.CANCELLED, updated.getStatus());
        verify(webhookService, times(1)).triggerWebhook(eq("APPOINTMENT_STATUS_UPDATED"), any());
    }

    @Test
    @DisplayName("Should update date and timeslot when rescheduling")
    void rescheduleAppointment_Success() {
        // Arrange
        LocalDateTime newDate = LocalDateTime.now().plusDays(5);
        String newTimeSlot = "14:00-14:30";

        when(appointmentRepository.findById("appt-123")).thenReturn(Optional.of(sampleAppointment));
        when(appointmentRepository.save(any(Appointment.class))).thenReturn(sampleAppointment);

        // Act
        Appointment rescheduled = appointmentService.rescheduleAppointment("appt-123", newDate, newTimeSlot);

        // Assert
        assertEquals(newDate, rescheduled.getAppointmentDate());
        assertEquals(newTimeSlot, rescheduled.getTimeSlot());
        assertEquals(AppointmentStatus.RESCHEDULED, rescheduled.getStatus());
        verify(webhookService, times(1)).triggerWebhook(eq("APPOINTMENT_RESCHEDULED"), any());
    }

    @Test
    @DisplayName("Should return paginated appointments for a doctor")
    void getAppointmentsByDoctor_Success() {
        // Arrange
        Page<Appointment> page = new PageImpl<>(List.of(sampleAppointment));
        when(appointmentRepository.findByDoctorId(eq("doctor-1"), any(PageRequest.class))).thenReturn(page);

        // Act
        Page<Appointment> result = appointmentService.getAppointmentsByDoctor("doctor-1", 0, 10, "appointmentDate", "DESC");

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(appointmentRepository, times(1)).findByDoctorId(eq("doctor-1"), any(PageRequest.class));
    }
}