package com.example.HospitalManagementSystem.service;

import com.example.HospitalManagementSystem.entity.Patient;
import com.example.HospitalManagementSystem.repository.PatientRepository;
import com.example.HospitalManagementSystem.serviceInterfaces.PatientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor        // automatically creates a constructor for PatientRepository
@Slf4j                          // To use log.info(), log.warn() - logging
public class PatientServiceImpl implements PatientService {

    private final PatientRepository patientRepository;

    @Override
    public Patient createPatient(Patient patient) {
        log.info("Creating new patient profile for: {} {}", patient.getFirstName(), patient.getLastName());
        return patientRepository.save(patient);     // saves in the database
    }

    @Override
    public Patient getPatientById(String id) {
        log.info("Fetching patient profile with ID: {}", id);
        return patientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Patient not found with id: " + id));       // throws RuntimeException if id is not found
    }

    @Override
    public Page<Patient> getAllPatients(int page, int size, String sortBy, String sortDir) {
        log.info("Fetching all patients. Page: {}, Size: {}, SortBy: {}, SortDir: {}", page, size, sortBy, sortDir);

        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, size, sort);
        return patientRepository.findAll(pageable);
    }

    @Override
    public Patient updatePatient(String id, Patient patientDetails) {
        log.info("Updating patient profile with ID: {}", id);
        Patient existingPatient = getPatientById(id);

        existingPatient.setFirstName(patientDetails.getFirstName());
        existingPatient.setLastName(patientDetails.getLastName());
        existingPatient.setAge(patientDetails.getAge());
        existingPatient.setGender(patientDetails.getGender());
        existingPatient.setContactNumber(patientDetails.getContactNumber());
        existingPatient.setAddress(patientDetails.getAddress());

        return patientRepository.save(existingPatient);
    }

    @Override
    public void deletePatient(String id) {
        log.warn("Deleting patient profile with ID: {}", id);       // uses log.warn() - because deletion is a sensitive action
        Patient patient = getPatientById(id);
        patientRepository.delete(patient);
    }
}

/*
Enterprise apps mein logging bahut zaroori hai taaki pata chale ki kab kaunsa action perform hua.

Pagination & Sorting

Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
Pageable pageable = PageRequest.of(page, size, sort);

Yeh section bahut smart hai.
1. Pehle check karta hai ki user ko data A to Z (ASC) chahiye ya Z to A (DESC).

2. Phir PageRequest object banata hai jo database ko bolta hai: "Mujhe sirf itne records do, is page number ke liye,
   aur is order mein sort karke."

Isse aapki API bahut fast chalti hai kyunki aap ek saath 10,000 records load nahi kar rahe.

 */