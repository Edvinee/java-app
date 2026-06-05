# UTILITY BILLING SYSTEM

## System Architecture

### Architectural Pattern

The system follows a layered architecture:

```text
Client
(Postman / Swagger)
        |
        V
REST Controllers
        |
        V
Service Layer
(Business Logic)
        |
        V
Repository Layer
(Spring Data JPA)
        |
        V
PostgreSQL Database
```

---

## Components

### Presentation Layer

Contains:

* Swagger UI
* Postman Clients

Responsibilities:

* Receive requests
* Return responses

---

### Controller Layer

Responsibilities:

* Define REST APIs
* Validate requests
* Call service layer

---

### Service Layer

Responsibilities:

* Business rules
* Validation
* Calculations

---

### Repository Layer

Responsibilities:

* Database operations
* CRUD operations

---

### Database Layer

Responsibilities:

* Store data
* Enforce constraints
* Execute triggers

---

## Security Architecture

```text
User
  |
  V
Login
  |
  V
JWT Token Generated
  |
  V
Request with JWT
  |
  V
JWT Filter
  |
  V
Authorized Endpoint
```
