package com.example.HospitalManagementSystem.repository;

import com.example.HospitalManagementSystem.entity.Appointment;
import com.example.HospitalManagementSystem.enums.AppointmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AppointmentRepository extends MongoRepository<Appointment, String> {

    // For pagination and sorting by a specific doctor
    Page<Appointment> findByDoctorId(String doctorId, Pageable pageable);

    // For pagination and sorting by a specific patient
    Page<Appointment> findByPatientId(String patientId, Pageable pageable);

    // Below methods are for future use. Currently not in implementation
    // List<Appointment> findByDoctorIdAndAppointmentDateBetween(String doctorId, LocalDateTime start, LocalDateTime end);
    // List<Appointment> findByDoctorIdAndStatus(String doctorId, AppointmentStatus status);
}

/*
AppointmentRepository (The Core Logic)
Yahan real business logic start hota hai:

1. Pagination (Pageable): Doctor ya Patient apne saare purane appointments dekh sakte hain (Page 1, Page 2 format mein).

2. Date Range Search: findByDoctorIdAndAppointmentDateBetween
Yeh doctor ke Daily Schedule ke liye kaam aayega (e.g., "Aaj subah 9 se shaam 5 tak kitne patients hain?").

3. Status Filter: findByDoctorIdAndStatus (e.g., "Kitne appointments CANCELLED hain?").
 */