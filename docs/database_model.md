# Database Model — Utility Billing System (PostgreSQL)

## Entity Relationship Diagram

```mermaid
erDiagram
    USERS ||--o| CUSTOMERS : "linked_for_ROLE_CUSTOMER"
    CUSTOMERS ||--{ METERS : has
    METERS ||--{ METER_READINGS : records
    TARIFFS ||--o{ TARIFF_TIERS : contains
    CUSTOMERS ||--{ BILLS : receives
    METERS ||--{ BILLS : generates
    METER_READINGS ||--|| BILLS : sources
    TARIFFS ||--{ BILLS : applies
    BILLS ||--{ PAYMENTS : paid_by
    CUSTOMERS ||--{ NOTIFICATIONS : receives
    BILLS ||--o{ NOTIFICATIONS : triggers

    USERS {
        bigint id PK
        varchar full_names
        varchar email UK
        varchar country_code
        varchar phone_number
        varchar password
        varchar role
        varchar status
        bigint customer_id FK
    }

    CUSTOMERS {
        bigint id PK
        varchar full_names
        varchar national_id UK
        varchar email
        varchar country_code
        varchar phone_number
        varchar address
        varchar status
    }

    METERS {
        bigint id PK
        varchar meter_number UK
        varchar meter_type
        varchar billing_mode
        date installation_date
        varchar status
        bigint customer_id FK
    }

    PREPAID_ACCOUNTS {
        bigint id PK
        bigint meter_id FK UK
        bigint customer_id FK
        decimal balance
        timestamp last_updated
    }

    METER_READINGS {
        bigint id PK
        bigint meter_id FK
        decimal previous_reading
        decimal current_reading
        decimal consumption
        date reading_date
        int billing_month
        int billing_year
    }

    TARIFFS {
        bigint id PK
        varchar meter_type
        varchar tariff_type
        decimal rate_per_unit
        decimal fixed_charge
        decimal vat_rate
        decimal penalty_rate
        int version
        date effective_from
    }

    TARIFF_TIERS {
        bigint id PK
        bigint tariff_id FK
        decimal min_units
        decimal max_units
        decimal rate_per_unit
    }

    BILLS {
        bigint id PK
        varchar bill_reference UK
        bigint customer_id FK
        bigint meter_id FK
        bigint reading_id FK
        bigint tariff_id FK
        int billing_month
        int billing_year
        date due_date
        decimal consumption_charge
        decimal fixed_charge
        decimal tax_amount
        decimal penalty_amount
        decimal total_amount
        decimal amount_paid
        decimal outstanding_balance
        varchar status
    }

    PAYMENTS {
        bigint id PK
        bigint bill_id FK
        decimal amount_paid
        varchar payment_method
        timestamp payment_date
    }

    NOTIFICATIONS {
        bigint id PK
        bigint customer_id FK
        bigint bill_id FK
        text message
        timestamp created_at
        boolean email_sent
    }

    OTP_VERIFICATIONS {
        bigint id PK
        varchar email
        varchar code
        timestamp expires_at
        boolean used
        timestamp created_at
    }
```

## Database Routines

| Routine | Type | Behavior |
|---------|------|----------|
| `notify_on_bill_insert` | Trigger | Inserts notification when a bill is generated |
| `process_payment` | Stored Procedure (with Cursor) | Records payment, updates balance, marks bill PAID and notifies on full payment |

## Notification Message Format

```
Dear <CustomerName>,
Your <Month/Year> utility bill of <Amount> FRW has been successfully processed.
```
