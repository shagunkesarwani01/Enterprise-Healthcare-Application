package com.example.HospitalManagementSystem.controller;

import com.example.HospitalManagementSystem.entity.Bill;
import com.example.HospitalManagementSystem.enums.PaymentStatus;
import com.example.HospitalManagementSystem.serviceInterfaces.BillService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@SecurityRequirement(name = "basicAuth")
public class BillController {

    private final BillService billService;

    @PostMapping("/bill")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    public ResponseEntity<Bill> createBill(@RequestBody Bill bill) {
        return new ResponseEntity<>(billService.generateBill(bill), HttpStatus.CREATED);        // returns 201
    }

    @GetMapping("/bill")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    public ResponseEntity<List<Bill>> getBillsByPatient(@RequestParam String patientId) {
        return ResponseEntity.ok(billService.getBillsByPatientId(patientId));       // returns 200
    }

    @GetMapping("/bill/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST', 'PATIENT')")
    public ResponseEntity<Bill> getBillById(@PathVariable String id) {
        return ResponseEntity.ok(billService.getBillById(id));
    }

    @PutMapping("/bill/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    public ResponseEntity<Bill> updatePaymentStatus(@PathVariable String id, @RequestParam PaymentStatus status) {
        return ResponseEntity.ok(billService.updatePaymentStatus(id, status));
    }

    @DeleteMapping("/bill/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteBill(@PathVariable String id) {
        // Implementation for hard deletion if required by your specs
        return ResponseEntity.noContent().build();                  // returns 204
    }
}