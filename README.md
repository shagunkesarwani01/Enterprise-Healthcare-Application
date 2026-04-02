# 🏥 Enterprise Healthcare Application

A robust, enterprise-grade RESTful API for managing hospital operations, built with **Java 21** and **Spring Boot 3.5.12**. This system handles everything from patient registration and doctor scheduling to medical records, automated billing, and event-driven webhook notifications.

## 🚀 Tech Stack

* **Java 21:** Utilizing modern features like `record` for immutable DTOs and structured concurrency.
* **Spring Boot 3.4.4:** Core framework for REST APIs, dependency injection, and application context.
* **Spring Security:** Advanced Role-Based (RBAC) and Attribute-Based Access Control (ABAC).
* **Spring Data MongoDB:** NoSQL database integration for flexible document storage.
* **Lombok:** Boilerplate reduction (`@Builder`, `@RequiredArgsConstructor`, `@Slf4j`).
* **Swagger / OpenAPI 3:** Automated API documentation and testing UI.

## ✨ Key Features & Architecture

### 1. Advanced Security & Authorization 🛡️
* **BCrypt Password Hashing:** Secure storage of user credentials.
* **Granular Access Control:** Role-based access (`ADMIN`, `DOCTOR`, `RECEPTIONIST`, `PATIENT`). Implemented a custom authorization layer without relying on external OAuth providers. The system enforces strict method-level security (`@PreAuthorize`) based on roles (`ADMIN`, `DOCTOR`, `RECEPTIONIST`, `PATIENT`).
* **Ownership Verification (ABAC):** Custom `@securityService` ensures patients and doctors can only access or modify their own personal data (e.g., `isPatientSelf(id)`).

### 2. Core Modules 🏥
* **User Registration:** Open endpoints for new user onboarding.
* **Patient & Doctor Management:** Complete CRUD operations with pagination and sorting.
* **Appointment Engine:** * Schedule, cancel, and complete appointments.
    * Dedicated rescheduling logic (updates date, time, and status simultaneously).
    * Auditable status updates (no hard deletes for historical integrity).
* **Medical Records:** Immutable history tracking for patient diagnoses and prescriptions.
* **Billing System:** Automated invoice generation with unique IDs and payment status tracking (`PENDING`, `PAID`).

### 3. Enterprise Integrations 🌐
* **Webhook Service:** Event-driven notification system. Automatically triggers external URLs (with secure `X-Webhook-Secret` headers) on key events like `APPOINTMENT_SCHEDULED` or `BILL_PAID`.

### 4. Resilient Error Handling 🚦
* **Global Exception Handler:** Intercepts system errors, missing resources (`ResourceNotFoundException`), and security breaches (`AccessDeniedException`).
* **Standardized Error Responses:** Returns clean, predictable JSON responses (timestamp, status, clear message, and URI path) preventing stack-trace leaks.

## 🗂️ API Endpoints Overview

| Module | Endpoint | Method | Access Level |
| :--- | :--- | :--- | :--- |
| **Auth** | `/api/v1/public/register` | `POST` | Public |
| **Patient** | `/api/v1/patient` | `GET`, `POST` | Admin, Receptionist, Patient |
| **Patient** | `/api/v1/patient/{id}` | `GET`, `PUT`, `DELETE`| Self or Staff (Delete = Admin only) |
| **Doctor** | `/api/v1/doctor` | `GET`, `POST` | Public (GET), Admin (POST) |
| **Doctor** | `/api/v1/doctor/{id}` | `PUT`, `DELETE` | Self or Admin |
| **Appointment**| `/api/v1/appointment` | `GET`, `POST` | Authenticated Users |
| **Appointment**| `/api/v1/appointment/{id}/status` | `PUT` | All Roles |
| **Appointment**| `/api/v1/appointment/{id}/reschedule`| `PUT` | All Roles |

*(Note: Medical Records, Billing, and complete parameter details are available in the Swagger UI)*

## 🛠️ Getting Started

### Prerequisites
* JDK 21 or higher
* Maven 3.8+
* MongoDB instance (Local or Atlas)

## 📚 API Documentation (Swagger)
Once the application is running, you can explore and interact with the REST APIs via the Swagger UI.

* Swagger UI URL: http://localhost:8080/swagger-ui.html

* OpenAPI JSON: http://localhost:8080/v3/api-docs

(To test secured endpoints in Swagger, click the "Authorize" button and provide your Basic Auth credentials generated via the /register endpoint).

---

## 🧪 Testing & Quality Assurance

The project follows a rigorous testing strategy, covering both business logic and security constraints using **JUnit 5**, **Mockito**, and **MockMvc**.

### 1. Unit Testing (Service Layer) 🧠
Focuses on isolating business logic by mocking database and external service dependencies.
* **Tools:** JUnit 5, Mockito.
* **Key Coverage:** Appointment scheduling logic, status transitions, and automatic webhook triggering.
* **Example:** `AppointmentServiceImplTest` ensures that rescheduling an appointment updates the date, time, and status in one atomic operation.

### 2. Integration Testing (Web Layer) 🌐
Verifies the REST endpoints, JSON serialization, and **Security Filters**.
* **Tools:** MockMvc, `@WebMvcTest`, `@WithMockUser`.
* **Key Coverage:**
    * **RBAC:** Ensuring Admins can create patients while Doctors are restricted. (for Operational Efficiency)
    * **ABAC (Ownership):** Verifying that a Patient can only access their own records and not others.
    * **Status Codes:** Validating 201 Created, 403 Forbidden, and 404 Not Found responses.

## 🏗️ Future Enhancements
[ ] Implement JWT (JSON Web Tokens) for stateless authentication.

[ ] Add Asynchronous processing (@Async) for the Webhook Service.

[ ] Soft Delete implementation for Patient and Doctor records.
