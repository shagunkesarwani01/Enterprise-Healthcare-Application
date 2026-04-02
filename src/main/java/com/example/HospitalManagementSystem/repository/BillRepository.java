package com.example.HospitalManagementSystem.repository;

import com.example.HospitalManagementSystem.entity.Bill;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BillRepository extends MongoRepository<Bill, String> {

    List<Bill> findByPatientId(String patientId);

    // Optional<Bill> findByAppointmentId(String appointmentId);
}
