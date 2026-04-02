package com.example.HospitalManagementSystem.entity;

import com.example.HospitalManagementSystem.enums.PaymentStatus;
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
@Document(collection = "bills")
public class Bill {

    @Id
    private String id;              // Primary key - unique identifier in MongoDB
    private String patientId;       // reference - also finds out the payee
    private String appointmentId;   // reference - also prevents double billing for the same visit
    private Double totalAmount;
    private PaymentStatus paymentStatus;        // PENDING, PAID, OVERDUE
    private String paymentMethod;
    private LocalDateTime billingDate;
    private String invoiceNumber;

    @CreatedDate
    private LocalDateTime createdAt;
    @LastModifiedDate
    private LocalDateTime updatedAt;
}
