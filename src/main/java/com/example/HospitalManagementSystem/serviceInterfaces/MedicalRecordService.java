package com.example.HospitalManagementSystem.serviceInterfaces;

import com.example.HospitalManagementSystem.entity.MedicalRecord;

import java.util.List;

public interface MedicalRecordService {
    MedicalRecord createMedicalRecord(MedicalRecord record);
    List<MedicalRecord> getRecordsByPatientId(String patientId);
    MedicalRecord getRecordById(String id);
}