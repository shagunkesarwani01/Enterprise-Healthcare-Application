package com.example.HospitalManagementSystem.repository;

import com.example.HospitalManagementSystem.entity.Doctor;
import org.springframework.stereotype.Repository;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

@Repository
public interface DoctorRepository extends MongoRepository<Doctor, String> {

    // Useful for patients to search type of doctors/specialists
    // List<Doctor> findBySpecializationIgnoreCase(String specialization);
}

/*

Advanced Search (Doctor):
Specialization Search (Doctor):
findBySpecializationIgnoreCase: Patients ko specific doctors (like "Cardiologist") dhoondne mein help karega.

 */