package com.example.HospitalManagementSystem.repository;

import com.example.HospitalManagementSystem.entity.Appointment;
import com.example.HospitalManagementSystem.entity.MedicalRecord;
import com.example.HospitalManagementSystem.enums.AppointmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface MedicalRecordRepository extends MongoRepository<MedicalRecord, String> {

    List<MedicalRecord> findByPatientId(String patientId);

    // Optional<MedicalRecord> findByAppointmentId(String appointmentId);
}

/*
findByAppointmentId: Har record ek specific appointment se juda hota hai,
toh yeh "One-to-One" mapping fetch karne ke kaam aata hai.
 */

/*
In the repository, findByPatientId is declared but not defined, how will it work?

Yeh ek bahut valid aur basic sawal hai jo har naye Spring developer ke dimaag mein aata hai.
Iska jawab Spring Data MongoDB ke ek magical concept mein hai jise "Query Derivation" kehte hain.

Aaiye samajhte hain ki bina definition ke yeh kaam kaise karta hai:

1. Spring Data ka "Magic" (Query Derivation)
Spring Data MongoDB aapke method ke naam (Name) ko scan karta hai.
Jab aap likhte hain findByPatientId, toh Spring isse teen hisson mein tod deta hai:

 - find: Iska matlab hai ki humein ek query chalani hai (SQL ke SELECT ya Mongo ke db.collection.find() ki tarah).

 - By: Yeh ek delimiter hai jo batata hai ki ab "Criteria" shuru hone wala hai.

 - PatientId: Yeh aapke MedicalRecord entity ki field ka naam hai.

Spring automatically samajh jata hai ki aapko ek aisi query chahiye jo patientId field par filter lagaye.
Background mein, Spring iska implementation khud generate kar deta hai jo kuch aisa dikhta hai:
{ "patientId" : ?0 }

2. Implementation Kaun Karta Hai?
Aapne sirf interface banaya hai, lekin runtime par (jab application start hoti hai), Spring ek Proxy Object banata hai.

Spring interface ko scan karta hai. Method names se logic generate karta hai.

Aur ek "In-memory implementation" taiyar kar deta hai.

3. Syntax ke Rules
Agar aap method ka naam galat likhenge, toh application start hi nahi hogi (Compile time error ki jagah Startup error aayega).

Agar aapki field ka naam patId hai aur aapne method findByPatientId likha,
toh Spring error dega: "No property PatientId found for type MedicalRecord!"
 */