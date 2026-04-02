package com.example.HospitalManagementSystem.controller;

import com.example.HospitalManagementSystem.entity.MedicalRecord;
import com.example.HospitalManagementSystem.serviceInterfaces.MedicalRecordService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/medical-records")
@RequiredArgsConstructor
@SecurityRequirement(name = "basicAuth")
public class MedicalRecordController {

    private final MedicalRecordService medicalRecordService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<MedicalRecord> createMedicalRecord(@RequestBody MedicalRecord record) {
        return new ResponseEntity<>(medicalRecordService.createMedicalRecord(record), HttpStatus.CREATED);
    }

    @GetMapping("/patient/{patientId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR') or @securityService.isPatientSelf(#patientId)")
    public ResponseEntity<List<MedicalRecord>> getRecordsByPatientId(@PathVariable String patientId) {
        return ResponseEntity.ok(medicalRecordService.getRecordsByPatientId(patientId));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<MedicalRecord> getRecordById(@PathVariable String id) {
        return ResponseEntity.ok(medicalRecordService.getRecordById(id));
    }
}
