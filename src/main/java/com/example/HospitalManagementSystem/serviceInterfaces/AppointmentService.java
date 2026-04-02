package com.example.HospitalManagementSystem.serviceInterfaces;

import com.example.HospitalManagementSystem.entity.Appointment;
import com.example.HospitalManagementSystem.enums.AppointmentStatus;
import org.springframework.data.domain.Page;

import java.time.LocalDateTime;

public interface AppointmentService {
    Appointment createAppointment(Appointment appointment);
    Appointment getAppointmentById(String id);

    Page<Appointment> getAppointmentsByDoctor(String doctorId, int page, int size, String sortBy, String sortDir);
    Page<Appointment> getAppointmentsByPatient(String patientId, int page, int size, String sortBy, String sortDir);


    Appointment updateAppointmentStatus(String id, AppointmentStatus status);
    Appointment rescheduleAppointment(String id, LocalDateTime newDate, String newTimeSlot);
}

/*
 - Page<Appointment> getAppointments ByDoctor/Patient

Pagination ke saath taaki Doctor ko apna "Today's Schedule" dikhe
aur Patient ko apni "Booking History".

 - updateAppointmentStatus: Iska use Receptionist ya Doctor karenge (e.g., Status badal kar COMPLETED ya CANCELLED karna).

 - rescheduleAppointment: Enterprise apps mein rescheduling zaroori hai. Isme logic lagega ki kya naya timeSlot khali hai?
 */