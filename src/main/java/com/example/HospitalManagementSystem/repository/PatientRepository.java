package com.example.HospitalManagementSystem.repository;

import com.example.HospitalManagementSystem.entity.Patient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PatientRepository extends MongoRepository<Patient, String> {

    // Useful for admin or doctor search features
    // Page<Patient> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(String firstName, String lastName, Pageable pageable);
}

/*

Advanced Search (Patient):
findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase():
Yeh ek powerful method hai. It means: "First name ya Last name mein agar user ka input kahin bhi match ho (Ignoring case), toh result de do."
Pageable ka use pagination ke liye kiya gaya hai taaki ek saath hazaron records load na hon.

 */
