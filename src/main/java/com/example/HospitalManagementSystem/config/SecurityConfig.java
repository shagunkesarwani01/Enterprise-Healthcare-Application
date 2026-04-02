package com.example.HospitalManagementSystem.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration        // class can be used by the Spring IoC container as a source of bean definitions
@EnableWebSecurity    // activates the default settings of Spring Security and allow us to customize it
@EnableMethodSecurity // Allows using @PreAuthorize in your controllers for fine-grained control
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();     // Uses complex BCrypt hashing algorithm for secure password storage
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // Disable CSRF since this is a stateless REST API
                .csrf(AbstractHttpConfigurer::disable)

                // Configure Request Matchers for RBAC
                .authorizeHttpRequests(auth -> auth
                        // Public endpoints (e.g., registration, actuator health checks)
                        .requestMatchers("/api/v1/public/**").permitAll()
                        .requestMatchers("/actuator/health", "/actuator/info").permitAll()

                        // MAKE SWAGGER PUBLIC: This stops the browser popup!
                        .requestMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll()

                        // Admin only endpoints
                        .requestMatchers("/api/v1/admin/**").hasRole("ADMIN")
                        .requestMatchers("/actuator/**").hasRole("ADMIN") // Secure monitoring

                        // Doctor specific endpoints
                        .requestMatchers("/api/v1/doctor/**").hasAnyRole("DOCTOR", "ADMIN")

                        // Patient specific endpoints
                        .requestMatchers("/api/v1/patient/**").hasAnyRole("PATIENT", "ADMIN")

                        // Webhook endpoints (might need their own security logic or open access depending on the sender)
                        .requestMatchers("/api/v1/webhooks/**").permitAll()

                        // Any other request must be authenticated
                        .anyRequest().authenticated()
                )
                // Use Basic Authentication for API requests
                .httpBasic(Customizer.withDefaults());

        return http.build();
    }
}

/*
Security Filter Chain (The Checkpost)
Yeh method define karta hai ki HTTP requests ke saath kya treatment kiya jaye.

A. CSRF Disable Kyun Kiya?
csrf(AbstractHttpConfigurer::disable)
Stateless APIs (jahan  Basic Auth ya JWT use hota hai) mein CSRF (Cross-Site Request Forgery) ki zaroorat nahi hoti,
isliye performance aur ease ke liye isse disable kar dete hain.

B. Request Matchers (Kaun Kaise permit hoga/kisko bina authentication ke allow  kiya Jayega?)
These permissions are divided into three categories:

1. Public Access (.permitAll())
2. Role-Based Access (.hasRole() / .hasAnyRole())
3. Catch-all (.anyRequest().authenticated())

C. Authentication Method
.httpBasic(Customizer.withDefaults())

 - Humne Basic Auth use kiya hai.
 Isme har request ke header mein Username:Password (Base64 encoded) bhejna padta hai.
 */

/*
CSRF (Cross-Site Request Forgery) protection is often disabled when using Basic Auth or JWT in a specific manner
because these authentication methods, when properly implemented for non-browser clients, do not rely on the mechanism
that CSRF attacks exploit: automatic browser attachment of session cookies.

Why CSRF is Generally Not Required?
 - The core of a CSRF attack is that a malicious website can trick a victim's browser into sending an "unintended request"
 to a trusted site, and the browser automatically includes the "victim's session cookies" with that request,
 even if the request is to a different domain.

 - The server, seeing valid session cookies, cannot distinguish between a legitimate request and a forged one.
 Basic Auth and JWT, when used with the Authorization header, circumvent (bypass/avoid) this mechanism.

 1. Manual Header Inclusion: With Basic Auth and JWT (stored in local storage or memory), the token is manually added to the request headers,
 typically via JavaScript. Browsers do not automatically attach data from local storage or set the Authorization header for cross-origin requests.

 2. Statelessness: no server-side session is maintained through cookies that the browser would auto-attach.

 3. Non-Browser Clients: They are often used for APIs consumed by non-browser clients like mobile apps, which are not
 susceptible to browser-based CSRF attacks. For these use cases, CSRF protection is unnecessary.
 */

/*
When to Keep CSRF Enabled?
It is important to note that disabling CSRF protection is only safe if you are confident that your authentication mechanism is not vulnerable.

1. Cookie-based JWTs: If a JWT is stored in an "HttpOnly" cookie (often done to mitigate XSS risks),
it reintroduces the CSRF vulnerability because the browser will automatically attach the cookie to all relevant requests,
including forged ones. In this specific scenario, additional CSRF protection (such as a separate anti-CSRF token) is recommended.

2. Traditional Web Applications: For traditional web applications that rely on standard session cookies for state management,
CSRF protection is essential for any state-changing request (like POST, PUT, DELETE).
 */