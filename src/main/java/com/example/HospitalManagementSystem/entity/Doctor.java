package com.example.HospitalManagementSystem.entity;

import com.example.HospitalManagementSystem.enums.Gender;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(collection = "doctors")
public class Doctor {

    @Id
    private String id;     // PK

    @Indexed(unique = true)
    private String userId; // Reference to User document - FK

    private String firstName;
    private String lastName;
    private Gender gender;

    // @NotBlank(message = "Specialization is required") - for avoiding null values/empty Strings
    private String specialization;      // Paediatrician, Dermatologist

    private List<String> qualifications;        // MBBS, M.D.
    private Integer experienceYears;
    private Double consultationFee;
    private String contactNumber;
    private String availabilitySchedule; // Could be expanded to a complex object later if needed

    @CreatedDate
    private LocalDateTime createdAt;
    @LastModifiedDate
    private LocalDateTime updatedAt;
}

/*
Validation: Enterprise application hai, toh fields par @NotBlank, @Email, aur @Size jaise constraints (JSR 303/380) lagana zaroori hai.

Examples:
    @NotBlank(message = "Password is required")
	@Size(min = 8, message = "Password must be at least 8 characters long")
	private String password;

    @NotBlank(message = "Email is required")
	@Email(message = "Invalid email format")
	@Indexed(unique = true)      // stores only unique values in the column - for optimization and faster look up
	private String email;

    @NotNull(message = "Joining date is required")
	private LocalDate joiningDate;
 */