package com.example.HospitalManagementSystem.service;

import com.example.HospitalManagementSystem.entity.Appointment;
import com.example.HospitalManagementSystem.enums.AppointmentStatus;
import com.example.HospitalManagementSystem.repository.AppointmentRepository;
import com.example.HospitalManagementSystem.serviceInterfaces.AppointmentService;
import com.example.HospitalManagementSystem.serviceInterfaces.WebhookService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class AppointmentServiceImpl implements AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final WebhookService webhookService;

    @Override
    public Appointment createAppointment(Appointment appointment) {
        log.info("Scheduling new appointment for patient ID: {} with doctor ID: {}", appointment.getPatientId(), appointment.getDoctorId());
        appointment.setStatus(AppointmentStatus.SCHEDULED);
        Appointment savedAppointment = appointmentRepository.save(appointment);

        // Trigger webhook for inter-service communication (e.g., Notification Service)
        webhookService.triggerWebhook("APPOINTMENT_SCHEDULED", savedAppointment);

        return savedAppointment;
    }

    @Override
    public Appointment getAppointmentById(String id) {
        log.info("Fetching appointment ID: {}", id);
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Appointment not found with id: " + id));
    }

    @Override
    public Page<Appointment> getAppointmentsByDoctor(String doctorId, int page, int size, String sortBy, String sortDir) {
        log.info("Fetching appointments for doctor ID: {}", doctorId);
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return appointmentRepository.findByDoctorId(doctorId, pageable);
    }

    @Override
    public Page<Appointment> getAppointmentsByPatient(String patientId, int page, int size, String sortBy, String sortDir) {
        log.info("Fetching appointments for patient ID: {}", patientId);
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return appointmentRepository.findByPatientId(patientId, pageable);
    }

    @Override
    public Appointment updateAppointmentStatus(String id, AppointmentStatus status) {
        log.info("Updating status for appointment ID: {} to {}", id, status);
        Appointment appointment = getAppointmentById(id);
        appointment.setStatus(status);
        Appointment updatedAppointment = appointmentRepository.save(appointment);

        webhookService.triggerWebhook("APPOINTMENT_STATUS_UPDATED", updatedAppointment);
        return updatedAppointment;
    }

    @Override
    public Appointment rescheduleAppointment(String id, LocalDateTime newDate, String newTimeSlot) {
        log.info("Rescheduling appointment ID: {} to {} at {}", id, newDate, newTimeSlot);
        Appointment appointment = getAppointmentById(id);

        // Update the necessary fields
        appointment.setAppointmentDate(newDate);
        appointment.setTimeSlot(newTimeSlot);
        appointment.setStatus(AppointmentStatus.RESCHEDULED);

        Appointment updatedAppointment = appointmentRepository.save(appointment);

        // Trigger webhook so notifications can be sent about the new time
        webhookService.triggerWebhook("APPOINTMENT_RESCHEDULED", updatedAppointment);

        return updatedAppointment;
    }
}

/*
1. Webhook Integration (The Enterprise Edge)
Humne har bade action ke baad webhookService.triggerWebhook() call kiya hai. Iska faayda yeh hai:

 - Jab appointment Schedule ho, toh Notification Service ko pata chal jaye (SMS/Email bhejne ke liye).
 - Jab status Update ho (e.g., Doctor is ready), toh Patient ki app par push notification chali jaye.
 - Jab Reschedule ho, toh calendar sync ho jaye.

2. Pagination & Filtering
Doctor aur Patient ke liye alag-alag Pageable methods hain.

 - Doctor View: Dr. Sharma apne aaj ke saare appointments dekh sakte hain.
 - Patient View: Rahul apne purane aur aane wale saare appointments check kar sakta hai.

 */