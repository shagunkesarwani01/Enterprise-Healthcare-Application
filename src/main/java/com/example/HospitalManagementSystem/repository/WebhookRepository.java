package com.example.HospitalManagementSystem.repository;

import com.example.HospitalManagementSystem.entity.WebhookEntity;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WebhookRepository extends MongoRepository<WebhookEntity, String> {
    List<WebhookEntity> findByEventAndIsActiveTrue(String event);
}

/*
WebhookEntity (System Integration)
findByEventAndIsActiveTrue(): Yeh bahut smart feature hai.

Jab bhi koi event ho (jaise APPOINTMENT_BOOKED), system check karega ki kaun-kaun se external URLs "Active" hain aur unhe data push kar dega.
 */