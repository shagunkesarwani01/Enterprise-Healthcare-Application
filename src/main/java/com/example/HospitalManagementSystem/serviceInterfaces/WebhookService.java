package com.example.HospitalManagementSystem.serviceInterfaces;

public interface WebhookService {
    // Triggers configured webhooks for a specific event
    void triggerWebhook(String event, Object payload);
}

/*
triggerWebhook: Jab bhi koi bada kaam ho (jaise APPOINTMENT_CONFIRMED),
yeh service automatically ek signal (Payload) bahar ki kisi service ko
bhej degi (jaise SMS API ya Email service).
 */