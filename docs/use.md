# Swagger Testing Guide — Sample Data

Use this document when testing the Utility Billing System in Swagger UI.

**Swagger URL:** http://localhost:8080/swagger-ui.html

**Start the app:**
```cmd
.\mvnw spring-boot:run
```

---

## Quick setup

### 1. Auth flow (every test session)

All protected endpoints need a JWT. Flow:

1. `POST /api/auth/login` → OTP sent to the user's email (+ printed in the console)
2. `POST /api/auth/verify-otp` → copy the `token` from the response
3. In Swagger, click **Authorize** → enter: `Bearer <your-token>`

OTP expires in **5 minutes**. Use `POST /api/auth/resend-otp` if needed.

### 2. Role cheat sheet

| Role | Use for |
|------|---------|
| `ROLE_ADMIN` | Customers, meters, tariffs, bills, payments, users |
| `ROLE_OPERATOR` | Meter readings only |
| `ROLE_FINANCE` | Approve bills, payments, view tariffs |
| `ROLE_CUSTOMER` | Own bills, payments, notifications |

### 3. Validation rules (copy-paste safe values)

| Field | Rule | Example |
|-------|------|---------|
| Password | 8+ chars, upper, lower, digit, special | `Test@1234` |
| National ID | Exactly 16 digits | `1199880012345678` |
| Country code | `+` plus 1–4 digits | `+250` |
| Phone number | 9 digits (no country code) | `788123456` |
| Meter number | 5–25 uppercase letters/digits/hyphens | `WTR-001-2025` |
| OTP | 6 digits | `482910` (from email/console) |

---

## Working credentials (copy-paste — guaranteed on app startup)

These accounts are **seeded by `DataInitializer`** when the app starts. Use them for all Swagger testing.

| Role | Email | Password | Notes |
|------|-------|----------|-------|
| **ADMIN** | `admin@wasac.rw` | `Admin@1234!` | Tariffs, users, customers, bills |
| **ADMIN** | `nyirabisabokarangwaedvine@gmail.com` | `Admin@1234!` | Same role; OTP arrives in real Gmail inbox |
| **OPERATOR** | `operator@wasac.rw` | `Operator@123` | Capture meter readings only |
| **FINANCE** | `finance@wasac.rw` | `Finance@123` | Approve bills, record payments |
| **CUSTOMER** | `customer@wasac.rw` | `Customer@123` | Own bills/payments; meter **`WTR-SEED-2025`** |

### Login JSON (one per role)

**Admin**
```json
{ "email": "admin@wasac.rw", "password": "Admin@1234!" }
```

**Admin (Gmail OTP inbox)**
```json
{ "email": "nyirabisabokarangwaedvine@gmail.com", "password": "Admin@1234!" }
```

**Operator**
```json
{ "email": "operator@wasac.rw", "password": "Operator@123" }
```

**Finance**
```json
{ "email": "finance@wasac.rw", "password": "Finance@123" }
```

**Customer**
```json
{ "email": "customer@wasac.rw", "password": "Customer@123" }
```

### Verify OTP (after login)

Replace `123456` with the 6-digit code from the **app console** or email.

```json
{ "email": "admin@wasac.rw", "otp": "123456" }
```
```json
{ "email": "operator@wasac.rw", "otp": "123456" }
```
```json
{ "email": "finance@wasac.rw", "otp": "123456" }
```
```json
{ "email": "customer@wasac.rw", "otp": "123456" }
```

**OTP in console:** `Login OTP sent to admin@wasac.rw: 482910`

**Seeded customer details:** After login as `customer@wasac.rw`, call `GET /api/customers/me/profile` — customer id **9**, national id `1199880099990001`, meter **`WTR-SEED-2025`** (meter id **9**).

---

## Seeded test accounts (reference)

| Email | Password | Role | Use for |
|-------|----------|------|---------|
| `admin@wasac.rw` | `Admin@1234!` | ADMIN | Tariffs, approve bills, manage users |
| `nyirabisabokarangwaedvine@gmail.com` | `Admin@1234!` | ADMIN | Same + OTP in real Gmail inbox |
| `operator@wasac.rw` | `Operator@123` | OPERATOR | Capture meter readings |
| `finance@wasac.rw` | `Finance@123` | FINANCE | Approve bills, record payments |
| `customer@wasac.rw` | `Customer@123` | CUSTOMER | View bills/payments; meter `WTR-SEED-2025` |

**Note:** Other emails in the database (e.g. from past register tests) may exist but are **not** guaranteed — always use the five accounts above for demos.

**Customer id:** After login as `customer@wasac.rw`, call `GET /api/customers/me/profile` to see linked customer id.

### Existing customers (for `customerId` in signup)

| ID | Name | Email | Has user? |
|----|------|-------|-----------|
| 1 | Jean Uwimana | jean@example.com | Yes |
| 2 | Jean Uwimana | jean2@example.com | Yes |
| 3 | Test Customer | testcustomer358745903@exam.rw | **No — use for new CUSTOMER signup** |
| 4 | Exam Test | exam551737563@test.rw | **No** |
| 5 | Exam Ready | ready1835303072@exam.rw | **No** |
| 6 | Muvunyi Clovis | muvunyiclovis53@gmail.com | **No** |

### Existing meters

| ID | Meter number | Type | Customer | Billing |
|----|--------------|------|----------|---------|
| 1 | WTR-001-2025 | WATER | 1 | POSTPAID |
| 2 | WTR-006-2025 | WATER | 2 | POSTPAID |
| 3 | WTR-TEST-556155578 | WATER | 3 | POSTPAID |
| 4 | ELC-TEST-1896076198 | ELECTRICITY | 3 | POSTPAID |
| 5 | WTR-551737563 | WATER | 4 | POSTPAID |
| 6 | ELC-551737563 | ELECTRICITY | 4 | POSTPAID |
| 7 | WTR-1835303072 | WATER | 5 | POSTPAID |
| 8 | ELC-1835303072 | ELECTRICITY | 5 | **PREPAID** |

### Pending bills (ready for approve + pay)

| ID | Bill reference | Customer | Outstanding |
|----|----------------|----------|-------------|
| 3 | `BILL-2025-08-WTR-TEST-556155578-BF526EDE` | 3 | 31860.00 |
| 4 | `BILL-2025-08-ELC-TEST-1896076198-65B3FD15` | 3 | 15930.00 |
| 5 | `BILL-2025-09-WTR-551737563-4B56AA0E` | 4 | 31860.00 |
| 6 | `BILL-2025-09-ELC-551737563-A6192F94` | 4 | 13098.00 |

---

## Recommended test order

```
Login (ADMIN) → Create customer → Create meter → Login (OPERATOR) → Submit reading
→ Login (ADMIN) → Approve bill → Record payment → Check notifications
```

For prepaid: top up meter **8** first, then submit a reading on that meter.

---

## 1. Authentication (`/api/auth`)

### Login — 5 examples (all working seeded accounts)

**Example 1 — Admin (Gmail OTP inbox)**
```json
{
  "email": "nyirabisabokarangwaedvine@gmail.com",
  "password": "Admin@1234!"
}
```

**Example 2 — Admin**
```json
{
  "email": "admin@wasac.rw",
  "password": "Admin@1234!"
}
```

**Example 3 — Operator**
```json
{
  "email": "operator@wasac.rw",
  "password": "Operator@123"
}
```

**Example 4 — Finance**
```json
{
  "email": "finance@wasac.rw",
  "password": "Finance@123"
}
```

**Example 5 — Customer (seeded profile + meter)**
```json
{
  "email": "customer@wasac.rw",
  "password": "Customer@123"
}
```

### Verify OTP — 5 examples

Use the 6-digit code from email or console.

```json
{ "email": "nyirabisabokarangwaedvine@gmail.com", "otp": "123456" }
```
```json
{ "email": "admin@wasac.rw", "otp": "123456" }
```
```json
{ "email": "operator@wasac.rw", "otp": "123456" }
```
```json
{ "email": "finance@wasac.rw", "otp": "123456" }
```
```json
{ "email": "customer@wasac.rw", "otp": "123456" }
```

### Register — `POST /api/auth/register` (no token, any role)

Then verify OTP via `POST /api/auth/verify-otp`. Customer shortcut: `POST /api/customers/register` (same as CUSTOMER below).

**Operator**
```json
{
  "fullNames": "Alice Operator",
  "email": "alice.operator@exam.rw",
  "countryCode": "+250",
  "phoneNumber": "788111001",
  "password": "Operator@123",
  "role": "ROLE_OPERATOR"
}
```

**Finance**
```json
{
  "fullNames": "Bob Finance",
  "email": "bob.finance@exam.rw",
  "countryCode": "+250",
  "phoneNumber": "788111002",
  "password": "Finance@123",
  "role": "ROLE_FINANCE"
}
```

**Admin**
```json
{
  "fullNames": "Extra Admin",
  "email": "extra.admin@exam.rw",
  "countryCode": "+250",
  "phoneNumber": "788111003",
  "password": "Admin@1234!",
  "role": "ROLE_ADMIN"
}
```

**Customer (new profile)**
```json
{
  "fullNames": "Marie Mukamana",
  "email": "marie.mukamana@exam.rw",
  "countryCode": "+250",
  "phoneNumber": "788222001",
  "password": "Customer@123",
  "role": "ROLE_CUSTOMER",
  "nationalId": "1199881122334455",
  "address": "Kigali, Gasabo, Remera"
}
```

**Customer (link existing customer id 3)**
```json
{
  "fullNames": "Test Customer User",
  "email": "testuser3@exam.rw",
  "countryCode": "+250",
  "phoneNumber": "788111004",
  "password": "Customer@123",
  "role": "ROLE_CUSTOMER",
  "customerId": 3
}
```

### Resend OTP — examples (seeded accounts)

```json
{ "email": "nyirabisabokarangwaedvine@gmail.com" }
```
```json
{ "email": "admin@wasac.rw" }
```
```json
{ "email": "operator@wasac.rw" }
```
```json
{ "email": "finance@wasac.rw" }
```
```json
{ "email": "customer@wasac.rw" }
```

---

## 2. Customer self-service (`/api/customers/me`) — CUSTOMER token

| Endpoint | Description |
|----------|-------------|
| `POST /api/customers/register` | Self-register (public, no token) |
| `GET /api/customers/me/account` | Own login account |
| `GET /api/customers/me/profile` | Own utility customer profile |
| `PUT /api/customers/me/profile` | Update profile (name, NID, email, phone, address) |
| `PUT /api/customers/me/account` | Update account (name, phone, password) |

**Update profile example**
```json
{
  "fullNames": "Marie Mukamana Updated",
  "nationalId": "1199881122334455",
  "email": "marie.mukamana@exam.rw",
  "countryCode": "+250",
  "phoneNumber": "788222099",
  "address": "Kigali, Gasabo, Remera — updated"
}
```

**Update account example**
```json
{
  "fullNames": "Marie Mukamana",
  "countryCode": "+250",
  "phoneNumber": "788222099",
  "password": "NewPass@123"
}
```

## 3. Customers — staff lookup (`/api/customers`) — ADMIN / OPERATOR / FINANCE

| Endpoint | Example |
|----------|---------|
| `GET /api/customers` | List all |
| `GET /api/customers/3` | Customer id 3 |
| `GET /api/customers/4` | Customer id 4 |
| `GET /api/customers/5` | Customer id 5 |
| `GET /api/customers/6` | Customer id 6 |

---

## 3. Meters (`/api/meters`) — ADMIN token

### POST create — 5 examples

Use a **new customer id** from the customers you created above (e.g. 7, 8, 9…).

**Example 1 — Postpaid water**
```json
{
  "meterNumber": "WTR-EXAM-001",
  "meterType": "WATER",
  "billingMode": "POSTPAID",
  "installationDate": "2025-01-15",
  "status": "ACTIVE",
  "customerId": 3
}
```

**Example 2 — Postpaid electricity**
```json
{
  "meterNumber": "ELC-EXAM-001",
  "meterType": "ELECTRICITY",
  "billingMode": "POSTPAID",
  "installationDate": "2025-02-20",
  "status": "ACTIVE",
  "customerId": 3
}
```

**Example 3 — Prepaid electricity**
```json
{
  "meterNumber": "ELC-PREPAID-001",
  "meterType": "ELECTRICITY",
  "billingMode": "PREPAID",
  "installationDate": "2025-03-10",
  "status": "ACTIVE",
  "customerId": 4
}
```

**Example 4 — Water for customer 5**
```json
{
  "meterNumber": "WTR-EXAM-005",
  "meterType": "WATER",
  "billingMode": "POSTPAID",
  "installationDate": "2025-04-01",
  "status": "ACTIVE",
  "customerId": 5
}
```

**Example 5 — Electricity for customer 6**
```json
{
  "meterNumber": "ELC-EXAM-006",
  "meterType": "ELECTRICITY",
  "billingMode": "PREPAID",
  "installationDate": "2025-05-01",
  "status": "ACTIVE",
  "customerId": 6
}
```

### GET examples

| Endpoint | Example |
|----------|---------|
| `GET /api/meters` | All meters |
| `GET /api/meters/1` | Meter WTR-001-2025 |
| `GET /api/meters/8` | Prepaid meter ELC-1835303072 |
| `GET /api/meters/customer/3` | Meters for customer 3 |
| `GET /api/meters/customer/5` | Meters for customer 5 |

---

## 4. Meter readings (`/api/meter-readings`) — OPERATOR token only

Submit a reading **higher than the previous reading**. A bill is auto-generated for POSTPAID meters.

### POST create — 5 examples

**Example 1 — Water meter 1 (50 units consumed)**
```json
{
  "meterId": 1,
  "previousReading": 100.0,
  "currentReading": 150.0,
  "readingDate": "2025-06-01"
}
```

**Example 2 — Water meter 3**
```json
{
  "meterId": 3,
  "previousReading": 0.0,
  "currentReading": 45.0,
  "readingDate": "2025-06-02"
}
```

**Example 3 — Electricity meter 4**
```json
{
  "meterId": 4,
  "previousReading": 0.0,
  "currentReading": 80.0,
  "readingDate": "2025-06-03"
}
```

**Example 4 — Water meter 5**
```json
{
  "meterId": 5,
  "previousReading": 0.0,
  "currentReading": 60.0,
  "readingDate": "2025-06-04"
}
```

**Example 5 — Electricity meter 6**
```json
{
  "meterId": 6,
  "previousReading": 0.0,
  "currentReading": 100.0,
  "readingDate": "2025-06-05"
}
```

### GET examples

| Endpoint | Example |
|----------|---------|
| `GET /api/meter-readings` | All readings |
| `GET /api/meter-readings/meter/1` | Readings for meter 1 |
| `GET /api/meter-readings/meter/3` | Readings for meter 3 |
| `GET /api/meter-readings/meter/5` | Readings for meter 5 |
| `GET /api/meter-readings/meter/8` | Prepaid meter readings |

---

## 5. Tariffs (`/api/tariffs`) — ADMIN or FINANCE token

### POST create — 5 examples

**Example 1 — Flat water tariff**
```json
{
  "meterType": "WATER",
  "tariffType": "FLAT",
  "ratePerUnit": 500,
  "fixedCharge": 2000,
  "vatRate": 18,
  "penaltyRate": 5,
  "effectiveFrom": "2025-06-01"
}
```

**Example 2 — Flat electricity tariff**
```json
{
  "meterType": "ELECTRICITY",
  "tariffType": "FLAT",
  "ratePerUnit": 120,
  "fixedCharge": 1500,
  "vatRate": 18,
  "penaltyRate": 5,
  "effectiveFrom": "2025-06-01"
}
```

**Example 3 — Tiered water tariff**
```json
{
  "meterType": "WATER",
  "tariffType": "TIER_BASED",
  "fixedCharge": 1500,
  "vatRate": 18,
  "penaltyRate": 5,
  "effectiveFrom": "2025-07-01",
  "tiers": [
    { "minUnits": 0, "maxUnits": 10, "ratePerUnit": 300 },
    { "minUnits": 10, "maxUnits": 30, "ratePerUnit": 500 },
    { "minUnits": 30, "maxUnits": null, "ratePerUnit": 700 }
  ]
}
```

**Example 4 — Tiered electricity tariff**
```json
{
  "meterType": "ELECTRICITY",
  "tariffType": "TIER_BASED",
  "fixedCharge": 1000,
  "vatRate": 18,
  "penaltyRate": 3,
  "effectiveFrom": "2025-07-01",
  "tiers": [
    { "minUnits": 0, "maxUnits": 50, "ratePerUnit": 100 },
    { "minUnits": 50, "maxUnits": null, "ratePerUnit": 150 }
  ]
}
```

**Example 5 — Low-rate exam water tariff**
```json
{
  "meterType": "WATER",
  "tariffType": "FLAT",
  "ratePerUnit": 10,
  "fixedCharge": 500,
  "vatRate": 18,
  "penaltyRate": 2,
  "effectiveFrom": "2025-08-01"
}
```

### GET examples

| Endpoint | Example |
|----------|---------|
| `GET /api/tariffs` | All tariffs |
| `GET /api/tariffs/1` | Tariff id 1 |
| `GET /api/tariffs/2` | Tariff id 2 |
| `GET /api/tariffs/type/WATER` | Water tariffs |
| `GET /api/tariffs/type/ELECTRICITY` | Electricity tariffs |

---

## 6. Bills (`/api/bills`) — ADMIN / FINANCE / CUSTOMER

### Approve — 5 examples (ADMIN or FINANCE token)

| Endpoint | Bill |
|----------|------|
| `PUT /api/bills/3/approve` | Pending water bill for customer 3 |
| `PUT /api/bills/4/approve` | Pending electricity bill for customer 3 |
| `PUT /api/bills/5/approve` | Pending water bill for customer 4 |
| `PUT /api/bills/6/approve` | Pending electricity bill for customer 4 |
| `PUT /api/bills/{newId}/approve` | Approve a bill you just created via a new reading |

### GET examples

| Endpoint | Example |
|----------|---------|
| `GET /api/bills` | All bills |
| `GET /api/bills/pending` | Bills awaiting approval |
| `GET /api/bills/3` | Bill by id |
| `GET /api/bills/reference/BILL-2025-08-WTR-TEST-556155578-BF526EDE` | By reference |
| `GET /api/bills/customer/3` | All bills for customer 3 |

---

## 7. Payments (`/api/payments`) — ADMIN / FINANCE / CUSTOMER

**Important:** Pay the `outstandingBalance` from the bill (may include late penalty).

### POST create — 5 examples

**Example 1 — Mobile money (bill 3)**
```json
{
  "billReference": "BILL-2025-08-WTR-TEST-556155578-BF526EDE",
  "amountPaid": 31860.00,
  "paymentMethod": "MOBILE_MONEY",
  "paymentDate": "2025-06-05T10:30:00"
}
```

**Example 2 — Cash (bill 4)**
```json
{
  "billReference": "BILL-2025-08-ELC-TEST-1896076198-65B3FD15",
  "amountPaid": 15930.00,
  "paymentMethod": "CASH",
  "paymentDate": "2025-06-05T11:00:00"
}
```

**Example 3 — Bank transfer (bill 5)**
```json
{
  "billReference": "BILL-2025-09-WTR-551737563-4B56AA0E",
  "amountPaid": 31860.00,
  "paymentMethod": "BANK_TRANSFER",
  "paymentDate": "2025-06-05T12:00:00"
}
```

**Example 4 — Card (bill 6)**
```json
{
  "billReference": "BILL-2025-09-ELC-551737563-A6192F94",
  "amountPaid": 13098.00,
  "paymentMethod": "CARD",
  "paymentDate": "2025-06-05T13:00:00"
}
```

**Example 5 — Partial payment (use after approve)**
```json
{
  "billReference": "BILL-2025-08-WTR-TEST-556155578-BF526EDE",
  "amountPaid": 15000.00,
  "paymentMethod": "MOBILE_MONEY",
  "paymentDate": "2025-06-05T14:00:00"
}
```

`paymentMethod` values: `CASH`, `MOBILE_MONEY`, `BANK_TRANSFER`, `CARD`

### GET examples

| Endpoint | Example |
|----------|---------|
| `GET /api/payments` | All payments |
| `GET /api/payments/bill/3` | Payments for bill 3 |
| `GET /api/payments/customer/3` | Payments for customer 3 |
| `GET /api/payments/customer/4` | Payments for customer 4 |
| `GET /api/payments/customer/5` | Payments for customer 5 |

---

## 8. Prepaid (`/api/prepaid`) — ADMIN / FINANCE / CUSTOMER

Meter **8** (`ELC-1835303072`) is PREPAID. Top up before submitting readings.

### POST top-up — 5 examples

**Example 1**
```json
{ "meterId": 8, "amount": 5000 }
```

**Example 2**
```json
{ "meterId": 8, "amount": 10000 }
```

**Example 3**
```json
{ "meterId": 8, "amount": 25000 }
```

**Example 4** *(after creating a new prepaid meter)*
```json
{ "meterId": 9, "amount": 15000 }
```

**Example 5**
```json
{ "meterId": 8, "amount": 50000 }
```

### GET examples

| Endpoint | Example |
|----------|---------|
| `GET /api/prepaid/meter/8` | Balance for prepaid meter 8 |
| `GET /api/prepaid/meter/8` | Check balance after top-up |
| `GET /api/prepaid/meter/8` | Check balance after reading |
| `GET /api/prepaid/meter/9` | New prepaid meter (if created) |
| `GET /api/prepaid/meter/8` | Final balance check |

---

## 9. Notifications (`/api/notifications`)

| Endpoint | Token | Example |
|----------|-------|---------|
| `GET /api/notifications` | ADMIN | All system notifications |
| `GET /api/notifications/my` | CUSTOMER | Logged-in customer's notifications |
| `GET /api/notifications/customer/3` | ADMIN | Notifications for customer 3 |
| `GET /api/notifications/customer/4` | ADMIN | Notifications for customer 4 |
| `GET /api/notifications/customer/5` | ADMIN | Notifications for customer 5 |

Notifications are created automatically when bills are generated and payments are processed.

---

## 10. Users (`/api/users`) — ADMIN token only

| Endpoint | Description |
|----------|-------------|
| `GET /api/users` | List all users |
| `GET /api/users/{id}` | Get user by id |
| `PUT /api/users/{id}/role` | Upgrade or revoke role |
| `PUT /api/users/{id}/status` | Activate or deactivate user |

**Role update examples**
```json
{ "role": "ROLE_OPERATOR" }
```
```json
{ "role": "ROLE_FINANCE" }
```
```json
{ "role": "ROLE_CUSTOMER" }
```
```json
{ "role": "ROLE_ADMIN" }
```

**Deactivate user:** `PUT /api/users/5/status` with `{ "status": "INACTIVE" }` (cannot deactivate yourself or the last active admin)

**Reactivate user:** `PUT /api/users/5/status` with `{ "status": "ACTIVE" }`

---

## Common errors and fixes

| Error | Cause | Fix |
|-------|-------|-----|
| 401 Unauthorized | Missing or expired JWT | Re-login and verify OTP |
| 403 Forbidden | Wrong role for endpoint | Use OPERATOR for readings, ADMIN for tariffs |
| 400 Duplicate email | Email already registered | Use a new email or deactivate old user in DB |
| 400 National ID taken | Duplicate registration | Use a new 16-digit national ID |
| 400 Phone invalid | Wrong format | Use 9 digits: `788123456` |
| 400 Password weak | Missing special char | Use `Test@1234` pattern |
| Payment rejected | Amount ≠ outstanding balance | `GET /api/bills/{id}` first, pay exact `outstandingBalance` |

### Reuse an email (PostgreSQL)

```sql
DELETE FROM otp_verifications WHERE email = 'old@exam.rw';
UPDATE users SET status = 'INACTIVE' WHERE email = 'old@exam.rw';
```

---

## Full demo script (5-minute exam walkthrough)

1. **Login admin** → verify OTP → Authorize Swagger
2. **POST /api/customers/register** — new customer self-reg → verify OTP
3. **POST /api/meters** — assign meter (use customer id from profile)
4. **Login operator** → verify OTP → Authorize Swagger
5. **PUT /api/users/{id}/role** — promote user to OPERATOR if needed
6. **POST /api/meter-readings** — Example 2 (use new meter id)
7. **Login admin** again → **GET /api/bills/pending**
8. **PUT /api/bills/{id}/approve**
9. **POST /api/payments** — pay full outstanding balance
10. **GET /api/notifications** — confirm bill + payment messages

---

*Generated for Utility Billing System — WASAC/REG exam project.*
