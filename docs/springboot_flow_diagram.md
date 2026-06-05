# Spring Boot Flow Diagram

```mermaid
flowchart TD

A[User Accesses API]

A --> B{Authenticated}

B -->|No| C[Login]

C --> D[Generate JWT Token]

D --> E[Access Secured APIs]

B -->|Yes| E

E --> F{Role}

F -->|ADMIN| G[Manage Users]

F -->|ADMIN| H[Configure Tariffs]

F -->|OPERATOR| I[Capture Meter Readings]

F -->|FINANCE| J[Approve Bills]

F -->|FINANCE| K[Record Payments]

F -->|CUSTOMER| L[View Bills]

I --> M[Validate Reading]

M --> N[Generate Bill]

N --> O[Insert Notification]

K --> P[Update Balance]

P --> Q{Balance = 0}

Q -->|Yes| R[Mark Bill PAID]

R --> S[Send Payment Notification]
```
