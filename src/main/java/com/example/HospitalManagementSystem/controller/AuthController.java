package com.example.HospitalManagementSystem.controller;

import com.example.HospitalManagementSystem.entity.User;
import com.example.HospitalManagementSystem.enums.Role;
import com.example.HospitalManagementSystem.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/public")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // Java 21 Record for the incoming registration payload
    public record RegisterRequest(String username, String password, Role role) {}

    @PostMapping("/register")
    public ResponseEntity<String> registerUser(@RequestBody RegisterRequest request) {
        log.info("Attempting to register new user: {}", request.username());

        if (userRepository.existsByUsername(request.username())) {      // Duplicate Check: if username already exists,
            log.warn("Registration failed: Username {} already exists", request.username());    // sets username of new User object
            return ResponseEntity.badRequest().body("Error: Username is already taken.");       // return 400 Bad Request
        }

        // Create the user and encode the password using BCrypt
        User newUser = User.builder()               // creates a new User object using @Builder annotation (lombok)
                .username(request.username())
                .password(passwordEncoder.encode(request.password()))       // password hashing in database
                .role(request.role())               // set the role of the new user
                .isActive(true)                     // set the Account to Active state. If false, user won't be able to login without admin approval (Authorization concept).
                .build();

        userRepository.save(newUser);               // saves newUser in the database
        log.info("Successfully registered user: {} with role: {}", request.username(), request.role());     // never print password (sensitive data) in logs

        return new ResponseEntity<>("User registered successfully", HttpStatus.CREATED);        // return 201
    }
}

/*
Humne yahan modern Java ka feature use kiya hai.
1. Record ek aisi class hoti hai jo sirf data carry karne ke liye bani hoti (DTO - Data Transfer Object).

Isme humko Getter, Setter ya Constructor likhne ki zaroorat nahi padti,
yeh automatically "Immutable" (jo badla na ja sake) hota hai.

2. Creates a new User object using @Builder annotation (lombok)
Agar hum @Builder (Lombok) use nahi karte, toh humein object aise banana padta.

User newUser = new User(null, request.username(), passwordEncoder.encode(request.password()), request.role(), true, null, null);

Yeh dekhne mein kitna messy lag raha hai. Pata hi nahi chal raha kaunsa null kis field ke liye hai.
@Builder aapke code ko Highly Readable aur Clean banata hai. Isse humein wahi fields set karni padti hain jo zaroori hain.


3. .username(request.username())
Kyunki RegisterRequest ek Java Record hai (since records are immutable),
isliye hum request.getUsername() ki jagah direct request.username() use kar rahe hain.


4. Password Security (The BCrypt Rule)
.password(passwordEncoder.encode(request.password()))

Hum user ka password plain text (jaise "12345") mein save nahi kar rahe, balki use BCrypt se hash kar rahe hain.
Database mein ab sirf hashes dikhenge.

4.1 Pehle request.password() ne user ka diya hua normal password nikala (e.g., "Secret@123").
4.2 Fir passwordEncoder.encode(...) ne us normal password ko ek complex, unreadable string (hash) mein badal diya (e.g., "$2a$10$vI8...").
4.3 Fir woh hashed password is object mein set ho gaya. (Database mein hamesha hash jayega, normal password nahi).

5. isActive(true)
Abhi aapne naye user ko directly isActive(true) kar diya hai, jiska matlab woh turant login kar sakta hai.

Enterprise Apps mein kya hota hai?

 - Aksar hum isse isActive(false) rakhte hain.

 - Phir webhook ya email service ke through ek OTP ya Verification Link bhejte hain.

 - Jab user us link par click karta hai (e.g., /api/v1/public/verify?token=abc),
 tab system usse isActive(true) karta hai.

6. .build();
Kya ho raha hai: Object banane ka process complete (seal) ho raha hai.

Matlab: Builder ko command mil rahi hai:
"Maine saari details de di hain, ab in sabko mila kar final User object bana do."
Yeh final object ban kar pehli line wale newUser variable mein save ho jata hai.
  */