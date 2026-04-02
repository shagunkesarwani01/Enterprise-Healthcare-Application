package com.example.HospitalManagementSystem.service;

import com.example.HospitalManagementSystem.entity.Bill;
import com.example.HospitalManagementSystem.enums.PaymentStatus;
import com.example.HospitalManagementSystem.repository.BillRepository;
import com.example.HospitalManagementSystem.serviceInterfaces.BillService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class BillServiceImpl implements BillService {

    private final BillRepository billRepository;

    @Override
    public Bill generateBill(Bill bill) {
        log.info("Generating bill for patient ID: {}", bill.getPatientId());
        bill.setPaymentStatus(PaymentStatus.PENDING);
        bill.setBillingDate(LocalDateTime.now());
        bill.setInvoiceNumber("INV-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        return billRepository.save(bill);
    }

    @Override
    public Bill getBillById(String id) {        // Bill Id
        return billRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bill not found"));
    }

    @Override
    public List<Bill> getBillsByPatientId(String patientId) {
        return billRepository.findByPatientId(patientId);
    }

    @Override
    public Bill updatePaymentStatus(String id, PaymentStatus status) {      // after paying the bill, paymentStatus is updated to "PAID"
        log.info("Updating payment status for bill ID: {} to {}", id, status);
        Bill bill = getBillById(id);
        bill.setPaymentStatus(status);
        return billRepository.save(bill);
    }
}

/*
1. generateBill() method:
Yeh is service ka sabse "Smart" method hai.
Aapne yahan 3 cheezein automatically handle ki hain jo frontend ko karne ki zaroorat nahi:

1. Default Status: bill.setPaymentStatus(PaymentStatus.PENDING) —
Naya bill hamesha "Pending" hi hota hai jab tak paisa na mil jaye.

2. Auto-Timestamp: setBillingDate(LocalDateTime.now()) — Bill banne ka sahi waqt record ho raha hai.

3. Unique Invoice Number:
"INV-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase()

Yeh ek unique ID (jaise `INV-A1B2C3D4`) generate kar raha hai.

Traceability: @Slf4j se logging ho rahi hai, jo kisi bhi financial dispute
ke waqt kaam aati hai ki status kab change hua tha.
 */