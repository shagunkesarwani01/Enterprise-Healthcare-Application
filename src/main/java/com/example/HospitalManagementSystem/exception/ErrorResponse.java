package com.example.HospitalManagementSystem.exception;

import java.time.LocalDateTime;

public record ErrorResponse(
        int status,
        String error,
        String message,
        String path,
        LocalDateTime timestamp
) {}

/*
This is "Standard Error Messenger" of our application.

Enterprise APIs mein sabse badi problem yeh hoti hai ki jab koi error aati hai,
toh Spring Boot apna ek lamba-chauda default HTML ya JSON error phek deta hai,
jo frontend developers ke liye parse karna mushkil hota hai.

Is ErrorResponse record ke zariye aapne ek Contract (Standard Format) tay kar diya hai ki
"Meri application jab bhi fail hogi, woh hamesha isi format mein error detail bhejegi."

By creating the ErrorResponse record, we defined a strict, professional template.
Now, whenever an error occurs, our frontend will receive a clean, predictable JSON response
containing exactly what it needs to know: the HTTP status, a clear message,
the endpoint that failed, and the exact timestamp.
 */