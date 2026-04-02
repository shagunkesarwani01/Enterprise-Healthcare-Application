package com.example.HospitalManagementSystem.service;

import com.example.HospitalManagementSystem.entity.Doctor;
import com.example.HospitalManagementSystem.repository.DoctorRepository;
import com.example.HospitalManagementSystem.serviceInterfaces.DoctorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class DoctorServiceImpl implements DoctorService {

    private final DoctorRepository doctorRepository;

    @Override
    public Doctor createDoctor(Doctor doctor) {
        log.info("Creating new doctor profile for: Dr. {} {}", doctor.getFirstName(), doctor.getLastName());        // used prefix "Dr." in log to distinguish patient and doctor
        return doctorRepository.save(doctor);
    }

    @Override
    public Doctor getDoctorById(String id) {
        log.info("Fetching doctor profile with ID: {}", id);
        return doctorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Doctor not found with id: " + id));
    }

    @Override
    public Page<Doctor> getAllDoctors(int page, int size, String sortBy, String sortDir) {
        log.info("Fetching all doctors. Page: {}, Size: {}, SortBy: {}, SortDir: {}", page, size, sortBy, sortDir);
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, size, sort);
        return doctorRepository.findAll(pageable);
    }

    @Override
    public Doctor updateDoctor(String id, Doctor doctorDetails) {
        log.info("Updating doctor profile with ID: {}", id);
        Doctor existingDoctor = getDoctorById(id);

        existingDoctor.setSpecialization(doctorDetails.getSpecialization());
        existingDoctor.setConsultationFee(doctorDetails.getConsultationFee());
        existingDoctor.setAvailabilitySchedule(doctorDetails.getAvailabilitySchedule());
        existingDoctor.setContactNumber(doctorDetails.getContactNumber());

        return doctorRepository.save(existingDoctor);
    }

    @Override
    public void deleteDoctor(String id) {
        log.warn("Deleting doctor profile with ID: {}", id);        // warning before deletion
        Doctor doctor = getDoctorById(id);
        doctorRepository.delete(doctor);
    }
}

/*
Action	    Logic Highlight                 Why it's important?
------      -------------------------       ---------------------------------------------
Create	    log.info("Dr. " + name)         Audit trail ke liye zaroori hai.
Get By ID	Optional.orElseThrow            Data integrity ensure karta hai.
Get All	    Pageable & Sort                 Performance aur UI filtering ke liye best hai.
Update	    setSpecialization, setFee       Specific profile fields ko modify karta hai.
Delete	    log.warn before delete          Permanent data removal ka alert deta hai.
 */