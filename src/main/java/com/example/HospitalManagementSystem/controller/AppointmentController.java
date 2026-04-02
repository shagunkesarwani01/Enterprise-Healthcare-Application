package com.example.HospitalManagementSystem.controller;

import com.example.HospitalManagementSystem.entity.Appointment;
import com.example.HospitalManagementSystem.serviceInterfaces.AppointmentService;
import com.example.HospitalManagementSystem.enums.AppointmentStatus;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@SecurityRequirement(name = "basicAuth")
public class AppointmentController {

    private final AppointmentService appointmentService;

    @PostMapping("/appointment")
    @PreAuthorize("hasAnyRole('PATIENT', 'ADMIN', 'RECEPTIONIST', 'DOCTOR')")
    public ResponseEntity<Appointment> createAppointment(@RequestBody Appointment appointment) {
        return new ResponseEntity<>(appointmentService.createAppointment(appointment), HttpStatus.CREATED);
    }

    @GetMapping("/appointment")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    public ResponseEntity<Page<Appointment>> getAllAppointments(        // Dynamic Filtering Logic
            @RequestParam(required = false) String doctorId,
            @RequestParam(required = false) String patientId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "appointmentDate") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {

        if (doctorId != null) {     // Both doctor and patient appointments can be viewed from a single end-point ("/appointment")
            return ResponseEntity.ok(appointmentService.getAppointmentsByDoctor(doctorId, page, size, sortBy, sortDir));
        } else if (patientId != null) {
            return ResponseEntity.ok(appointmentService.getAppointmentsByPatient(patientId, page, size, sortBy, sortDir));
        }
        return ResponseEntity.badRequest().build();
    }

    @GetMapping("/appointment/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'RECEPTIONIST', 'PATIENT')")
    public ResponseEntity<Appointment> getAppointmentById(@PathVariable String id) {
        return ResponseEntity.ok(appointmentService.getAppointmentById(id));
    }

    // Used for Cancelling or marking as Completed
    @PutMapping("/appointment/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST', 'PATIENT', 'DOCTOR')")
    public ResponseEntity<Appointment> updateAppointmentStatus(
            @PathVariable String id,
            @RequestParam AppointmentStatus status) {
        return ResponseEntity.ok(appointmentService.updateAppointmentStatus(id, status));
    }

    // NEW: Dedicated endpoint for rescheduling
    @PutMapping("/appointment/{id}/reschedule")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST', 'PATIENT', 'DOCTOR')")
    public ResponseEntity<Appointment> rescheduleAppointment(       // status, date, time are updated
            @PathVariable String id,
            @RequestParam LocalDateTime newDate,
            @RequestParam String newTimeSlot) {
        return ResponseEntity.ok(appointmentService.rescheduleAppointment(id, newDate, newTimeSlot));
    }

    // NOTE: @DeleteMapping has been intentionally removed to preserve the audit trail.
    // Appointments should be cancelled via the /status endpoint instead.
}


/*
Ek Choti si Advice (Potential Bug):
Aapne ("/appointment") endpoint mein ek condition likhi hai: return ResponseEntity.badRequest().build();

Agar koi user bina doctorId aur bina patientId ke /api/v1/appointment call karega, toh use 400 Bad Request milega.

Suggestion: Agar aap chahte hain ki Admin ko "Sare Appointments" (Pure hospital ke) dikhen,
toh aapko ek aur condition add karni chahiye jo appointmentRepository.findAll(pageable) call kare
agar dono parameters null hon.
 */