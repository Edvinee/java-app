# Exam Requirements Compliance Checklist

## Integrated Situation
| Requirement | Status | Implementation |
|-------------|--------|----------------|
| WASAC/REG utility billing | ✅ | Spring Boot backend for water & electricity |
| Postpaid water billing | ✅ | `BillingMode.POSTPAID` default for WATER meters |
| Prepaid electricity (legacy) | ✅ | `BillingMode.PREPAID` for ELECTRICITY meters |
| Transition to postpaid electricity | ✅ | Set `"billingMode": "POSTPAID"` on electricity meters |
| Automated billing, payments, notifications | ✅ | Full REST API + DB triggers + email |

## Task 1 — User Management & Security (JWT)
| Requirement | Status | Implementation |
|-------------|--------|----------------|
| Full names, email, phone, password, status | ✅ | `User` entity |
| Phone: country code + number (+250 default) | ✅ | `countryCode` + `phoneNumber` fields |
| Password validation (8+ chars, symbols) | ✅ | `ValidationConstants.PASSWORD_PATTERN` |
| ROLE_ADMIN, OPERATOR, FINANCE, CUSTOMER | ✅ | `Role` enum + `@PreAuthorize` |
| Signup & login | ✅ | `/api/auth/signup`, `/api/auth/login` |
| Secure all endpoints except auth | ✅ | `SecurityConfig` + JWT filter |
| Swagger documentation | ✅ | http://localhost:8080/swagger-ui.html |

## Task 2 — Customer & Meter Management
| Requirement | Status | Implementation |
|-------------|--------|----------------|
| Customer fields + unique National ID | ✅ | `Customer` + validation `^[0-9]{16}$` |
| Prevent duplicate registration | ✅ | `CustomerService` email/NID checks |
| Inactive customers cannot receive bills | ✅ | `BillService.generateBill()` |
| Meter unique number, type, installation date, status | ✅ | `Meter` entity |
| Installation date validation | ✅ | `@PastOrPresent` + service validation |
| One or more meters per customer | ✅ | `@OneToMany` relationship |

## Task 3 — Meter Reading Management
| Requirement | Status | Implementation |
|-------------|--------|----------------|
| Operator captures readings | ✅ | `POST /api/meter-readings` (OPERATOR only) |
| Current > previous reading | ✅ | `MeterReadingService` |
| One reading per meter/month/year | ✅ | Unique constraint + repository check |
| Meter must be active | ✅ | Status check in service |

## Task 4 — Tariff, Tax & Penalty Configuration
| Requirement | Status | Implementation |
|-------------|--------|----------------|
| Flat or tier-based tariffs | ✅ | `TariffType.FLAT`, `TIER_BASED` |
| Fixed charges, VAT, penalties | ✅ | `Tariff` entity fields |
| Versioned tariffs | ✅ | Auto-increment `version` per meter type |
| New tariffs for future cycles only | ✅ | `effectiveFrom` date lookup |

## Task 5 — Payment Processing
| Requirement | Status | Implementation |
|-------------|--------|----------------|
| Bill reference, amount, method, date | ✅ | `PaymentRequest` + `Payment` entity |
| Partial and full payments | ✅ | `process_payment` stored procedure |
| Update outstanding balance | ✅ | DB procedure + service |
| Mark PAID when balance = 0 | ✅ | DB procedure |
| Late payment penalties | ✅ | `BillService.applyLatePenaltyIfOverdue()` |

## Task 6 — Database Routines & Messaging
| Requirement | Status | Implementation |
|-------------|--------|----------------|
| DB trigger on bill generation | ✅ | `notify_on_bill_insert` trigger |
| DB procedure on full payment | ✅ | `process_payment` with CURSOR |
| Notification message format | ✅ | Exact format in trigger/procedure |
| Email notifications | ✅ | `NotificationEmailScheduler` + `EmailService` |

## Design & Documentation
| Requirement | Status | Location |
|-------------|--------|----------|
| ERD | ✅ | `docs/database_model.md` |
| Spring Boot flow diagram | ✅ | `docs/springboot_flow_diagram.md` |
| System architecture | ✅ | `docs/system_architecture.md` |
| High level design | ✅ | `docs/high_level_design.md` |
| Database export | ✅ | `docs/database_full_export.sql` |

## Default Test Credentials
- **Admin:** `admin@wasac.rw` / `Admin@123` (existing) or `Admin@1234!` (new installs)
