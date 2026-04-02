package com.example.HospitalManagementSystem.service;

import com.example.HospitalManagementSystem.entity.MedicalRecord;
import com.example.HospitalManagementSystem.repository.MedicalRecordRepository;
import com.example.HospitalManagementSystem.serviceInterfaces.MedicalRecordService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class MedicalRecordServiceImpl implements MedicalRecordService {

    private final MedicalRecordRepository medicalRecordRepository;

    // Saves a newly created medical record (like a new diagnosis or prescription) into the database.
    @Override
    public MedicalRecord createMedicalRecord(MedicalRecord record) {
        log.info("Creating medical record for patient ID: {}", record.getPatientId());
        return medicalRecordRepository.save(record);
    }

    // Retrieves the complete medical history (a list of all past records) belonging to one specific patient.
    @Override
    public List<MedicalRecord> getRecordsByPatientId(String patientId) {
        log.info("Fetching medical records for patient ID: {}", patientId);
        return medicalRecordRepository.findByPatientId(patientId);
    }

    // Fetches a single, specific medical record document using its unique database ID (ObjectId).
    @Override
    public MedicalRecord getRecordById(String id) {
        return medicalRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Medical record not found"));
    }
}