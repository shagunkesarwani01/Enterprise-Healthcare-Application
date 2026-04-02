package com.example.HospitalManagementSystem.entity;

import com.example.HospitalManagementSystem.enums.AppointmentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(collection = "appointments")
public class Appointment {      // "Bridge" entity which links Patient and Doctor - stores status and timing

    @Id
    private String id;
    private String patientId;
    private String doctorId;
    private LocalDateTime appointmentDate;
    private String timeSlot;
    private AppointmentStatus status;
    private String reasonForVisit;

    @CreatedDate
    private LocalDateTime createdAt;
    @LastModifiedDate
    private LocalDateTime updatedAt;
}