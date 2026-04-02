package com.example.HospitalManagementSystem.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(collection = "appointments")
public class MedicalRecord {

    @Id
    private String id;
    private String patientId;
    private String doctorId;
    private String appointmentId;       // contains appointmentId- so that tracking of previous appointments, billings, etc. gets easier
    private String diagnosis;
    private String prescription;
    private String treatmentPlan;
    private String notes;
    private LocalDate recordDate;

    @CreatedDate
    private LocalDateTime createdAt;
    @LastModifiedDate
    private LocalDateTime updatedAt;
}