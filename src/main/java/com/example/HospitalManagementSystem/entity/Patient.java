package com.example.HospitalManagementSystem.entity;

import com.example.HospitalManagementSystem.enums.Gender;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(collection = "patients")
public class Patient {

    @Id
    private String id;     // PK

    @Indexed(unique = true)
    private String userId; // Reference to User document - FK

    private String firstName;
    private String lastName;
    private Integer age;
    private Gender gender;

    @NotNull(message = "Date of Birth is required")
    private LocalDate dateOfBirth;

    @NotBlank(message = "Contact number is required")
    @Pattern(regexp = "^\\+?[0-9]{10,15}$", message = "Invalid contact number format")
    private String contactNumber;

    @NotBlank(message = "Address cannot be blank")
    private String address;
    private String emergencyContact;

    @NotBlank(message = "Blood group is required")
    private String bloodGroup;

    @CreatedDate
    private LocalDateTime createdAt;
    @LastModifiedDate
    private LocalDateTime updatedAt;
}

/*
Breakdown of core entities:

User & Role Separation

User: Isme sirf Security aur Login se related data hai (username, password, role).

Patient / Doctor: Inme sirf profile-specific details hain. Inke beech ka connection userId field se ho raha hai.
Isse security maintain karna aasan hota hai.
 */

/*
Validation: Enterprise app hai, toh fields par @NotBlank, @Email, aur @Size jaise constraints (JSR 303/380) lagana zaroori hai.
 */