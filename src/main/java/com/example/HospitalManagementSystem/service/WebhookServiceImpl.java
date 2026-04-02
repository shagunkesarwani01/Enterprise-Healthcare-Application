package com.example.HospitalManagementSystem.service;

import com.example.HospitalManagementSystem.entity.WebhookEntity;
import com.example.HospitalManagementSystem.repository.WebhookRepository;
import com.example.HospitalManagementSystem.serviceInterfaces.WebhookService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;

// Connects the application to the external services (SMS gateway, Email service, ya Insurance portal)
// For immediate updates and notifications

@Service
@RequiredArgsConstructor
@Slf4j
public class WebhookServiceImpl implements WebhookService {

    private final WebhookRepository webhookRepository;
    private final RestTemplate restTemplate;

    @Override
    public void triggerWebhook(String event, Object payload) {
        log.info("Checking for active webhooks for event: {}", event);
        List<WebhookEntity> entities = webhookRepository.findByEventAndIsActiveTrue(event);     // A. Database Lookup

        for (WebhookEntity entity : entities) {
            try {
                log.info("Sending webhook payload to URL: {}", entity.getTargetUrl());
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);     // B. Security Header (X-Webhook-Secret)
                headers.set("X-Webhook-Secret", entity.getSecretKey()); // For secure inter-service auth

                HttpEntity<Object> request = new HttpEntity<>(payload, headers);

                // Synchronous call to target URL
                restTemplate.postForEntity(entity.getTargetUrl(), request, String.class);       // C. The Payload Transfer
                log.info("Successfully delivered webhook to {}", entity.getTargetUrl());

            } catch (Exception e) {             // D. Error Handling (Non-Blocking)
                // Logging the error so it doesn't crash the main transaction
                log.error("Failed to deliver webhook to URL: {}. Error: {}", entity.getTargetUrl(), e.getMessage());
            }
        }
    }
}

/*
1. Webhook Mechanism (The Concept)
- We have used Observer Pattern here. The Observer pattern is a behavioral design pattern that creates a subscription mechanism
to notify multiple "observer" objects about state changes in a central "subject" object.

- It defines a one-to-many dependency, ensuring that when the subject changes,
all dependents are automatically updated, promoting loose coupling.

Hamare system ko ye nahi pata ki bahar kaunsi service hai.

Wo bas database (webhookRepository) se check karta hai ki: "Kya is 'event' ke liye koi URL registered hai?"
Agar hai, toh wo wahan data bhej deta hai.

2. Logic Breakdown
A. Database Lookup: List<WebhookEntity> entities = webhookRepository.findByEventAndIsActiveTrue(event);
Yeh line ensure karti hai ki hum sirf unhi services ko data bhejein jo:

 - Us specific event (e.g., BILL_PAID) ke liye subscribed hain.
 - Jinka status isActive true hai.

B. Security Header (X-Webhook-Secret): headers.set("X-Webhook-Secret", entity.getSecretKey());
Jab aap kisi third-party URL par data bhejte hain, toh saamne wali service ko kaise pata chalega ki ye data aap hi ne bheja hai?
Aap ek secret key bhej rahe hain, jise wo service verify karegi. Isse "Man-in-the-middle" attacks se bacha ja sakta hai.

C. The Payload Transfer: restTemplate.postForEntity(config.getTargetUrl(), request, String.class);

We have sent a HTTP POST request using RestTemplate. payload (Appointment/Bill details) is sent in the JSON format.

D. Error Handling (Non-Blocking)

Humne poore loop ko try-catch mein rakha hai.

- Kyun? Agar 3 webhooks mein se pehla wala fail ho jaye (URL down ho), toh baaki 2 ko rukna nahi chahiye.

- Humne sirf log.error kiya hai, jisse aapka main application flow (jaise Appointment save hona) crash nahi hoga.
 */

/*
Component	    Responsibility
------------    --------------------------------------------------
RestTemplate	External API call (POST request) karne ke liye.
SecretKey	    Authentication ke liye taaki receiver ko trust ho.
Payload	        Woh data (Object) jo hum bahar bhej rahe hain.
Log.error	    Fault tolerance (ek failure se pura system na ruke).
 */