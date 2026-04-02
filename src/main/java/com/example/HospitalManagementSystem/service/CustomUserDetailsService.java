package com.example.HospitalManagementSystem.service;

import com.example.HospitalManagementSystem.entity.User;
import com.example.HospitalManagementSystem.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

// To make SecurityConfig.java configuration class fully operational, you will eventually need a custom UserDetailsService implementation
// in your Service layer that fetches the User from the UserRepository and maps the roles to Spring Security GrantedAuthority objects.

// This class is the "Identity Verifier" of the application.

@Service
@RequiredArgsConstructor
@Slf4j
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;        // Injects the repository to interact with the 'Users' collection in MongoDB

    // This method is triggered by Spring Security during the authentication/login process
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.info("Attempting to load user by username: {}", username);      // Logs an info message indicating a login attempt for the given username

        User user = userRepository.findByUsername(username)     // Searches the database for the user; if not found, it throws an exception
                .orElseThrow(() -> {
                    log.error("User not found with username: {}", username);        // Logs an error message if the user is not found in the database
                    return new UsernameNotFoundException("User not found: " + username);    // Throws Spring Security's specific exception to fail the login process
                });

        // Converts our custom 'User' entity into Spring Security's built-in 'User' object
        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),         // The username for validation
                user.getPassword(),         // The hashed password from the database to compare against the user's input

                // Checks if the account is enabled (false will block login)
                user.isActive(),
                true, true, true,

                // Converts our Enum role (e.g., ADMIN) into a Spring Security authority (e.g., ROLE_ADMIN)
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()))
        );
    }
}

/*
Jab bhi koi user login karne ki koshish karta hai, Spring Security is service ke paas aata hai aur puchta hai:
"Does any user with this "username" exist in our database? Aur agar hai, toh uske paas kya-kya permissions hain?"
Isko step-by-step breakdown karte hain:

1. The loadUserByUsername Method
This is the required method from the UserDetailsService interface. It dictates exactly what happens when someone tries to log in:

- Fetching the User: It uses your UserRepository to look up the provided username.

- Handling Missing Users: If the Optional returns empty (meaning the user doesn't exist), it throws a UsernameNotFoundException.
Spring Security catches this and safely rejects the login attempt.

2. Creating the UserDetails Object
Spring Security cannot directly use your custom "User" entity class. It requires its own specific object called UserDetails.
The return new org.springframework.security.core.userdetails.User(...) statement maps your database data to Spring Security's required format.

- It passes the hashed password so Spring Security can compare it using the BCryptPasswordEncoder.

- It passes the isActive() flag. If you ever set a user's isActive to false in the database,
Spring Security will automatically block their login attempts.

3. Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()))

By default, Spring Security expects roles to be prefixed with ROLE_ under the hood. Since your database enum is
simply ADMIN, this line dynamically concatenates "ROLE_" to "ADMIN", resulting in "ROLE_ADMIN".
This ensures your database roles match Spring Security's internal authorization logic perfectly.
 */

/*
The UserDetails interface in Spring Security acts as the core contract for user information,
providing essential data like username, password, and authorities (roles) for authentication and authorization.

It encapsulates non-security user details (like email) and defines account status methods (expiration, locking).
Key Aspects of UserDetails Interface:
Method Requirements: It requires methods like

- getUsername(),
- getPassword(),
- getAuthorities(), and status checks (isAccountNonExpired(), isEnabled()) to be implemented.

Security Context: It enables Spring Security to manage authentication by loading data from any source—
such as a database or LDAP—via the UserDetailsService interface.

UserDetailsManager: An extension of UserDetailsService that allows for creating, updating, and deleting user data.

Customization: Developers often create a custom class that implements UserDetails to represent their application's user entity.
 */