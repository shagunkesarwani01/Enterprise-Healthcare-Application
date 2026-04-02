package com.example.HospitalManagementSystem.repository;

import com.example.HospitalManagementSystem.entity.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends MongoRepository<User, String> {     // <Return Type, Primary Key type>
    Optional<User> findByUsername(String username);
    boolean existsByUsername(String username);
}

/*
UserRepository (Security & Authentication)

findByUsername(): Yeh login ke waqt kaam aayega.
@Optional use kiya hai taaki agar user na mile toh NullPointerException se bach saken.

existsByUsername(): Yeh Registration ke waqt kaam aata hai check karne ke liye ki username pehle se taken toh nahi hai.
 */