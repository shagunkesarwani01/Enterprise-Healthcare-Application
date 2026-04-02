package com.example.HospitalManagementSystem.serviceInterfaces;

import com.example.HospitalManagementSystem.entity.Patient;
import org.springframework.data.domain.Page;

public interface PatientService {

    Patient createPatient(Patient patient);
    Patient getPatientById(String id);
    Page<Patient> getAllPatients(int page, int size, String sortBy, String sortDir);
    Patient updatePatient(String id, Patient patientDetails);
    void deletePatient(String id);
}

/*
deletePatient(String id): Record ko delete karna.
(Halanki enterprise apps mein hum mostly "Soft Delete" karte hain, yani isActive = false kar dete hain).

Sabse Important Feature: Pagination & Sorting

Page<Patient> getAllPatients(int page, int size, String sortBy, String sortDir);

Jab hospital mein hazaron patients honge, toh saare records ek sath fetch karne se server crash ho sakta hai.
Isliye humne Page return type aur 4 parameters use kiye hain:

1. page: Kaunsa page number dekhna hai? (e.g., Page 1)

2. size: Ek page par kitne records hone chahiye? (e.g., 10 records)

3. sortBy: Kis field ke hisaab se arrange karna hai? (e.g., "firstName" ya "createdAt")

4. sortDir: Ascending (A-Z) chahiye ya Descending (Z-A)?
 */