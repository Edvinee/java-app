# UTILITY BILLING SYSTEM

## High Level Design Document

### Project Overview

The Utility Billing System is a backend application developed for WASAC and REG to automate utility service management including customer registration, meter management, meter readings, tariff configuration, bill generation, payment processing, and customer notifications.

The system will be implemented using:

* Java 21
* Spring Boot
* Spring Security
* JWT Authentication
* Spring Data JPA
* PostgreSQL
* Swagger UI
* Maven

---

# System Objectives

The system should:

* Manage customers and utility meters
* Capture monthly meter readings
* Configure tariffs, taxes and penalties
* Generate utility bills automatically
* Process payments
* Notify customers
* Secure APIs using JWT

---

# User Roles

## ROLE_ADMIN

Responsibilities:

* Manage users
* Configure tariffs
* Configure taxes
* Configure penalties
* Approve bills

---

## ROLE_OPERATOR

Responsibilities:

* Capture meter readings
* Manage meter data

---

## ROLE_FINANCE

Responsibilities:

* Approve bills
* Record payments

---

## ROLE_CUSTOMER

Responsibilities:

* View bills
* View payment history
* View notifications

---

# Main Modules

## Authentication Module

Features:

* Signup
* Login
* JWT Authentication
* Role Authorization

---

## User Management Module

Features:

* Create users
* Update users
* Activate users
* Deactivate users

---

## Customer Management Module

Features:

* Register customers
* Update customers
* Search customers

Business Rules:

* National ID must be unique
* Inactive customers cannot receive bills

---

## Meter Management Module

Features:

* Register meters
* Assign meters to customers

Business Rules:

* Meter number must be unique

---

## Meter Reading Module

Features:

* Capture readings
* View reading history

Business Rules:

* Current reading must be greater than previous reading
* One reading per month/year
* Meter must be active

---

## Tariff Module

Features:

* Configure tariffs
* Configure taxes
* Configure penalties

Business Rules:

* Tariffs are versioned
* New tariffs affect future bills only

---

## Billing Module

Features:

* Generate bills
* Calculate consumption
* Apply tariffs
* Apply taxes
* Apply penalties

---

## Payment Module

Features:

* Record payments
* Partial payments
* Full payments

Business Rules:

* Automatically update outstanding balance
* Mark bill as PAID when balance reaches zero

---

## Notification Module

Features:

* Bill notifications
* Payment notifications

Example Message:

Dear Customer,

Your utility bill has been successfully processed.
