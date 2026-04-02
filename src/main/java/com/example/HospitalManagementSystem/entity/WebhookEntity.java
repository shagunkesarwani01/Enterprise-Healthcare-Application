package com.example.HospitalManagementSystem.entity;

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
@Document(collection = "webhook_entities")
public class WebhookEntity {

    @Id
    private String id;
    private String event;
    private String targetUrl;
    private String secretKey;
    private boolean isActive;

    @CreatedDate
    private LocalDateTime createdAt;
    @LastModifiedDate
    private LocalDateTime updatedAt;
}

/*
WebhookEntity: Yeh "Enterprise" touch hai.
Iska matlab hai ki aapka system dusre systems (jaise 3rd party SMS services ya Insurance portals) ko notify kar sakta hai
jab koi event (jaise APPOINTMENT_BOOKED ya phir PAYMENT_RECEIVED) trigger ho.
 */