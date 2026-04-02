package com.example.HospitalManagementSystem.exception;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}

/*
Yeh aapki custom exception class hai, aur yeh wahi aakhri "puzzle piece" thi jiski zaroorat aapke
GlobalExceptionHandler aur Service layer ko thi!

Is chote se, par bahut zaroori code block ke peeche ka logic samajhte hain:

1. RuntimeException Kyun Extend Kiya?
Java mein do tarah ki exceptions hoti hain: Checked aur Unchecked.

Aapne ise RuntimeException (Unchecked) banaya hai. Yeh ek Best Practice hai.

Fayda: Agar aap ise sirf Exception (Checked) banate, toh aapko apne har controller aur service method ke aage
throws ResourceNotFoundException likhna padta, jisse poora code ganda (cluttered) ho jata.
RuntimeException extend karne se Spring isko silently throw aur catch kar leta hai bina aapke method signatures ko chere.

2. super(message) Ka Kaam
Jab aap likhte hain super(message), toh yeh message aapki parent class (RuntimeException) ke andar chala jata hai.

Iska fayda yeh hai ki jab aapka GlobalExceptionHandler ex.getMessage() call karega,
toh usko exactly wahi text milega jo aapne pass kiya tha (jaise "Patient not found with ID 123").

3. The Complete Loop (Kaise Jude Hue Hain?)
Ab aapka flow completely jud gaya hai. Dekhiye yeh backend mein kaise kaam karega:

Service Layer: patientRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Patient not found"));

This Class: Yeh object create hoga aur memory mein error throw karega.

GlobalExceptionHandler: Yeh turant is exception ko hawa mein catch kar lega.

ErrorResponse: Exception ka message nikal kar use aapke banaye hue standard JSON block mein fit karega.

Frontend: User ko ek clean 404 Not Found message mil jayega bina server crash hue.
 */