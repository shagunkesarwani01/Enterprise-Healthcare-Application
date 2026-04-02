package com.example.HospitalManagementSystem.entity;

import com.example.HospitalManagementSystem.enums.Role;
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

@Data           // automatically generates Getters, Setters, Constructors, equals(), hashCode, and toString()
@NoArgsConstructor
@AllArgsConstructor
@Builder        // provides "Fluent API" for object creation - e.g., User.builder().username("abc").build()
@Document(collection = "users")     // tells the class is a MongoDB collection - similar to tables in SQL Databases
public class User {

    @Id
    private String id;       // Primary Key

    @Indexed(unique = true)
    private String username;

    private String password; // Will store the BCrypt hash
    private Role role;
    private boolean isActive;

    @CreatedDate             // for auditing, automatically saves timestamp
    private LocalDateTime createdAt;
    @LastModifiedDate        // for auditing, automatically saves timestamp
    private LocalDateTime updatedAt;
}

/*
A Fluent API (or Fluent Interface) for object creation is an object-oriented design style that uses method chaining to
create a more readable, expressive, and intuitive interface for configuring and building complex objects.

Method Chaining: Each method in the configuration process returns an instance of the object (or a related builder object),
allowing the next method call to be chained directly to the previous one in a single statement.

CreatedDate and @LastModifiedDate are Spring Data auditing annotations that automatically populate entity fields
with timestamps upon creation or modification.

 - Functionality:
 - @CreatedDate captures the timestamp when an entity is first saved.
 - @LastModifiedDate updates the timestamp whenever the entity is modified.

 - Requirements:
 Annotate your Spring Boot configuration class with @EnableJpaAuditing.
 Annotate your entity class with @EntityListeners(AuditingEntityListener.class).
 Set the field to nullable false if it must always exist (@Column(nullable = false, updatable = false)).

 public class AuditableEntity {

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdDate;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime lastModifiedDate;
}
 */