package com.example.HospitalManagementSystem.security;

import com.example.HospitalManagementSystem.entity.User;
import com.example.HospitalManagementSystem.repository.DoctorRepository;
import com.example.HospitalManagementSystem.repository.PatientRepository;
import com.example.HospitalManagementSystem.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service("securityService")
@RequiredArgsConstructor
@Slf4j
public class SecurityService {

    private final UserRepository userRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;

    /**
     * Checks if the currently logged-in user owns the requested Patient profile.
     */
    public boolean isPatientSelf(String patientId) {
        User currentUser = getCurrentUser();
        if (currentUser == null) return false;

        return patientRepository.findById(patientId)
                .map(patient -> patient.getUserId().equals(currentUser.getId()))
                .orElse(false);
    }

    /**
     * Checks if the currently logged-in user owns the requested Doctor profile.
     */
    public boolean isDoctorSelf(String doctorId) {
        User currentUser = getCurrentUser();
        if (currentUser == null) return false;

        return doctorRepository.findById(doctorId)
                .map(doctor -> doctor.getUserId().equals(currentUser.getId()))
                .orElse(false);
    }

    /**
     * Helper method to extract the User entity from the current security context.
     */
    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }

        Object principal = authentication.getPrincipal();
        if (principal instanceof UserDetails userDetails) {
            return userRepository.findByUsername(userDetails.getUsername()).orElse(null);
        }
        return null;
    }
}

/*
Ye Spring Security ka ek bahut advanced aur powerful feature (Custom Method Security Expression) ka implementation hai.

Ise technically ABAC (Attribute-Based Access Control) kaha jata hai.
RBAC (Role-Based) sirf yeh dekhta hai ki user "Patient" hai ya nahi,
lekin ABAC yeh check karta hai ki kya yeh "Wahi Patient" hai jiska data manga ja raha hai.

1. getCurrentUser() (The ID Card Checker)
Yeh method is poori class ki jaan hai.

Logic: Jab bhi koi request aati hai, Spring Security us user ka data
ek temporary thread-local memory (jise SecurityContextHolder kehte hain) mein rakh deta hai.

Yeh method wahan se user ka username nikalta hai aur database se uska poora User object fetch karke le aata hai.

Safety: Humne check lagaya hai ki agar (authentication == null) hai, toh seedha null return kar do, jisse code crash nahi hota.

2. isPatientSelf & isDoctorSelf (The Ownership Logic)
Humne <Optional> ke .map().orElse(false) ka use kiya hai.

Backend flow:

    1. Frontend se patientId aayi.

    2. Database se us id ka Patient record nikala.

    3. Check kiya ki us Patient document ke andar jo userId save hai, kya woh login kiye hue currentUser.getId() se match karta hai?

    4. Agar haan (True), toh API access de do. Agar nahi (False) ya patient na mile, toh AccessDeniedException throw kar do.
 */