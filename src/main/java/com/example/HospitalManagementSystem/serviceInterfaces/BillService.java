package com.example.HospitalManagementSystem.serviceInterfaces;

import com.example.HospitalManagementSystem.entity.Bill;
import com.example.HospitalManagementSystem.enums.PaymentStatus;

import java.util.List;

public interface BillService {
    Bill generateBill(Bill bill);
    Bill getBillById(String id);
    List<Bill> getBillsByPatientId(String patientId);
    Bill updatePaymentStatus(String id, PaymentStatus status);
}
