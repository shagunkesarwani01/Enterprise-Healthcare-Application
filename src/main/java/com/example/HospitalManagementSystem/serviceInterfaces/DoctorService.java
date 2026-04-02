package com.example.HospitalManagementSystem.serviceInterfaces;

import com.example.HospitalManagementSystem.entity.Doctor;
import org.springframework.data.domain.Page;

public interface DoctorService {

    Doctor createDoctor(Doctor doctor);
    Doctor getDoctorById(String id);
    Page<Doctor> getAllDoctors(int page, int size, String sortBy, String sortDir);
    Doctor updateDoctor(String id, Doctor doctorDetails);
    void deleteDoctor(String id);
}
