package com.example.HospitalManagementSystem.controller;

import com.example.HospitalManagementSystem.entity.Patient;
import com.example.HospitalManagementSystem.serviceInterfaces.PatientService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")                      // sets the path for all APIs
@RequiredArgsConstructor
@SecurityRequirement(name = "basicAuth")        // it tells Swagger (OpenAPI) that to test these APIs, it will need "Basic Auth" (Username/Password)
public class PatientController {

    private final PatientService patientService;

    @PostMapping("/patient")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST', 'PATIENT')")
    public ResponseEntity<Patient> createPatient(@RequestBody Patient patient) {
        return new ResponseEntity<>(patientService.createPatient(patient), HttpStatus.CREATED);     // returns 201 HTTP response code
    }

    @GetMapping("/patient")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'RECEPTIONIST')")
    public ResponseEntity<Page<Patient>> getAllPatients(        // Pagination & Sorting
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {
        return ResponseEntity.ok(patientService.getAllPatients(page, size, sortBy, sortDir));
    }

    @GetMapping("/patient/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'RECEPTIONIST') or @securityService.isPatientSelf(#id)")
    public ResponseEntity<Patient> getPatientById(@PathVariable String id) {
        return ResponseEntity.ok(patientService.getPatientById(id));        // returns 200
    }

    @PutMapping("/patient/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST') or @securityService.isPatientSelf(#id)")
    public ResponseEntity<Patient> updatePatient(@PathVariable String id, @RequestBody Patient patientDetails) {
        return ResponseEntity.ok(patientService.updatePatient(id, patientDetails));
    }

    @DeleteMapping("/patient/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deletePatient(@PathVariable String id) {        // deletes and returns Void in the Response Body of API
        patientService.deletePatient(id);
        return ResponseEntity.noContent().build();      // returns 204
    }
}

/*
1. Excellent Security Rules: Your @PreAuthorize annotations are very well thought out.

 - Restricting DELETE strictly to ADMIN.
 - Letting ADMIN, DOCTOR, and RECEPTIONIST view patient profiles.
 - Allowing a patient to view or update their own profile using that custom @securityService.isPatientSelf(#id) logic.

2. Pagination & Sorting: Including page, size, sortBy, and sortDir parameters in getAllPatients is a huge plus.
Returning a Page<Patient> instead of a massive List<Patient> proves you are thinking about database performance and scale.

3. Deletion:
.noContent().build() (HTTP 204)
Jab hum .noContent() call karte hain, toh Spring Boot browser ya mobile app ko 204 status code bhejta hai.

204 Status: "Bhai, tera kaam (Request) successfully ho gaya hai, lekin mere paas tujhe dikhane ke liye ab kuch bacha nahi hai."

Yeh 200 OK se behtar hai kyunki yeh frontend developer ko clear signal deta hai ki "Object is gone, don't expect it in the body."
 */

/*
1. The DTO Pattern (Data Transfer Objects)
Right now, we are passing the actual Patient database entity directly into our @PostMapping and returning it to the user.

The Risk: A malicious user could potentially send { "id": "admin-123", "firstName": "John", "role": "ADMIN" }
in their POST request. If our entity maps those fields, we might accidentally overwrite an existing ID or grant them admin privileges.

The Fix: Create a PatientRequestDTO (which only contains safe fields like firstName, lastName, age) and
a PatientResponseDTO (which hides sensitive database fields like passwords or internal creation timestamps).
 */