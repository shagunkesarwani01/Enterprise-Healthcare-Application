package com.example.HospitalManagementSystem.controller;

import com.example.HospitalManagementSystem.entity.Doctor;
import com.example.HospitalManagementSystem.serviceInterfaces.DoctorService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@SecurityRequirement(name = "basicAuth")
public class DoctorController {

    private final DoctorService doctorService;

    @PostMapping("/doctor")
    @PreAuthorize("hasRole('ADMIN')")       // only ADMIN can create register new doctors in the database
    public ResponseEntity<Doctor> createDoctor(@RequestBody Doctor doctor) {
        return new ResponseEntity<>(doctorService.createDoctor(doctor), HttpStatus.CREATED);        // returns 201
    }

    @GetMapping("/doctor")
    public ResponseEntity<Page<Doctor>> getAllDoctors(      // Pagination & Sorting for patients
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "specialization") String sortBy,
            @RequestParam(defaultValue = "ASC") String sortDir) {
        // Public or authenticated users can view the doctor list
        return ResponseEntity.ok(doctorService.getAllDoctors(page, size, sortBy, sortDir));
    }

    @GetMapping("/doctor/{id}")
    public ResponseEntity<Doctor> getDoctorById(@PathVariable String id) {
        return ResponseEntity.ok(doctorService.getDoctorById(id));
    }

    @PutMapping("/doctor/{id}")
    @PreAuthorize("hasRole('ADMIN') or @securityService.isDoctorSelf(#id)")
    public ResponseEntity<Doctor> updateDoctor(@PathVariable String id, @RequestBody Doctor doctorDetails) {
        return ResponseEntity.ok(doctorService.updateDoctor(id, doctorDetails));
    }

    @DeleteMapping("/doctor/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteDoctor(@PathVariable String id) {
        doctorService.deleteDoctor(id);
        return ResponseEntity.noContent().build();
    }
}

/*
1. Public vs Private Access Logic
We didn't put any @PreAuthorize annotation over getAllDoctors() and getDoctorById().
Logic: Since it is a hospital application, therefore Patients should have permission to view doctor's list and their specialization,
without any restriction (taaki woh sahi appointment book kar sakein).

Security: Lekin POST, PUT, aur DELETE par kadi security hai, taaki koi random banda doctor ki profile change na kar sake.

2. Update Doctor (PUT)
@PreAuthorize("hasRole('ADMIN') or @securityService.isDoctorSelf(#id)")

 - Admin: Fees ya specialization update kar sakta hai.

 - Doctor Self: Doctor apni khud ki details (contact number, availability schedule) update kar sakta hai.
 Isse doctor ko baar-baar admin ke paas nahi jana padega schedule change karne ke liye.
 */