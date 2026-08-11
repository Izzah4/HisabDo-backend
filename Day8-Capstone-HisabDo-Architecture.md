# Day 8 Capstone — HisabDo Backend Architecture
**Track:** Java (Spring Boot) &nbsp;|&nbsp; **Author:** Izzah &nbsp;|&nbsp; **Date:** 11 Aug 2026

HisabDo is a khata/ledger app for shopkeepers and small businesses: customers ("khata" accounts), udhar (credit) and payment tracking, expenses, reports, PDF export, backup/restore, WhatsApp/SMS reminders, and multi-language/multi-currency support. This document lays the backend foundation before any implementation begins.

---

## 1. Feature / Module List

| Module | Description |
|---|---|
| **Auth & User** | Registration, login, JWT-based session, password reset, profile/business settings |
| **Customer (Khata) Management** | Create/edit/delete customer accounts, per-customer running balance |
| **Transactions** | Record udhar (credit given), payments received/made, view transaction history |
| **Expenses** | Track business expenses by category |
| **Ledger / Balance Engine** | Computes running balance per customer and overall business balance |
| **Reports & Insights** | Income/expense/balance summaries by day/month/year |
| **PDF Export** | Generate downloadable PDF of ledger/reports |
| **Backup & Restore** | Export/import user data snapshot |
| **Reminders** | Scheduled WhatsApp/SMS payment reminders to customers |
| **Settings** | Language and currency preference per user |
| **Notifications/Support** (stretch) | In-app help & support ticketing |

## 2. User Flow

1. User registers (business name, phone/email, password) → logs in → receives JWT
2. User sets business profile (currency, language)
3. User adds a **Customer** (khata) with optional opening balance
4. User records a **Transaction** against that customer (udhar given / payment received) → balance recalculates
5. User separately logs **Expenses** by category (not tied to a customer)
6. User views **Reports** (date-range filtered summary) and per-customer ledger
7. User **exports** a ledger/report as PDF
8. User schedules a **Reminder** for a customer with an outstanding balance
9. User triggers **Backup**, or **Restores** from a prior backup

## 3. Entity List

| Entity | Key Fields |
|---|---|
| `User` | id, businessName, email, phone, passwordHash, language, currency, createdAt |
| `Customer` | id, userId (FK), name, phone, address, openingBalance, currentBalance, createdAt |
| `Transaction` | id, userId (FK), customerId (FK), type [CREDIT, PAYMENT_IN, PAYMENT_OUT], amount, currency, description, transactionDate, createdAt |
| `ExpenseCategory` | id, userId (FK), name |
| `Expense` | id, userId (FK), categoryId (FK), amount, description, expenseDate |
| `Reminder` | id, userId (FK), customerId (FK), message, channel [WHATSAPP, SMS], scheduledAt, status |
| `BackupRecord` | id, userId (FK), fileRef, createdAt, status |
| `Setting` | id, userId (FK, 1:1), language, currency, notificationsEnabled |

## 4. Database ERD

```
User (1) ──< (N) Customer
User (1) ──< (N) Transaction
Customer (1) ──< (N) Transaction
User (1) ──< (N) ExpenseCategory
ExpenseCategory (1) ──< (N) Expense
User (1) ──< (N) Expense
User (1) ──< (N) Reminder
Customer (1) ──< (N) Reminder
User (1) ──< (N) BackupRecord
User (1) ──── (1) Setting
```

```mermaid
erDiagram
    USER ||--o{ CUSTOMER : owns
    USER ||--o{ TRANSACTION : records
    USER ||--o{ EXPENSE : logs
    USER ||--o{ EXPENSE_CATEGORY : defines
    USER ||--o{ REMINDER : schedules
    USER ||--o{ BACKUP_RECORD : creates
    USER ||--|| SETTING : has
    CUSTOMER ||--o{ TRANSACTION : has
    CUSTOMER ||--o{ REMINDER : receives
    EXPENSE_CATEGORY ||--o{ EXPENSE : classifies

    USER {
        Long id PK
        string businessName
        string email
        string phone
        string passwordHash
        string language
        string currency
    }
    CUSTOMER {
        Long id PK
        Long userId FK
        string name
        string phone
        decimal openingBalance
        decimal currentBalance
    }
    TRANSACTION {
        Long id PK
        Long userId FK
        Long customerId FK
        string type
        decimal amount
        string currency
        date transactionDate
    }
    EXPENSE_CATEGORY {
        Long id PK
        Long userId FK
        string name
    }
    EXPENSE {
        Long id PK
        Long userId FK
        Long categoryId FK
        decimal amount
        date expenseDate
    }
    REMINDER {
        Long id PK
        Long userId FK
        Long customerId FK
        string channel
        datetime scheduledAt
        string status
    }
    BACKUP_RECORD {
        Long id PK
        Long userId FK
        string fileRef
        string status
    }
    SETTING {
        Long id PK
        Long userId FK
        string language
        string currency
    }
```

## 5. API Endpoint List

**Auth**
- `POST /api/auth/register`
- `POST /api/auth/login`
- `POST /api/auth/refresh`
- `POST /api/auth/logout`

**Users**
- `GET /api/users/me`
- `PUT /api/users/me`
- `PUT /api/users/me/settings`

**Customers**
- `GET /api/customers`
- `POST /api/customers`
- `GET /api/customers/{id}`
- `PUT /api/customers/{id}`
- `DELETE /api/customers/{id}`
- `GET /api/customers/{id}/ledger`

**Transactions**
- `GET /api/transactions`
- `POST /api/transactions`
- `GET /api/transactions/{id}`
- `PUT /api/transactions/{id}`
- `DELETE /api/transactions/{id}`
- `GET /api/customers/{id}/transactions`

**Expenses**
- `GET /api/expense-categories`
- `POST /api/expense-categories`
- `GET /api/expenses`
- `POST /api/expenses`

**Reports**
- `GET /api/reports/summary?from&to`
- `GET /api/reports/customer/{id}`
- `GET /api/reports/export/pdf`

**Reminders**
- `GET /api/reminders`
- `POST /api/reminders`
- `PUT /api/reminders/{id}`
- `DELETE /api/reminders/{id}`

**Backup**
- `POST /api/backup`
- `GET /api/backup/restore/{id}`

## 6. Java Project Architecture

Layered, package-by-feature-friendly structure:

```
com.hisabdo.backend
 ├── config          # SecurityConfig, CorsConfig, SwaggerConfig
 ├── controller       # REST controllers (thin — delegate to services)
 ├── service
 │    └── impl
 ├── repository        # Spring Data JPA interfaces
 ├── entity            # JPA entities
 ├── dto
 │    ├── request
 │    └── response
 ├── mapper             # Entity <-> DTO mapping
 ├── exception          # Custom exceptions + GlobalExceptionHandler
 ├── security           # JWT filter, JwtUtil, UserDetailsService impl
 ├── validation         # Custom validators/annotations
 └── util
```

Each feature (Customer, Transaction, Expense, Reminder…) gets a controller, service/service-impl, repository, entity, and request/response DTOs, wired through this layering. Controllers never talk to repositories directly.

## 7. Authentication Plan

- **Spring Security + JWT**: access token (short-lived, ~15 min) + refresh token (longer-lived), issued at login.
- Passwords hashed with **BCrypt**.
- `JwtAuthenticationFilter` validates the token on each request and populates the `SecurityContext`.
- All `/api/**` routes except `/api/auth/**` require a valid token.
- Single-tenant-per-user model (each user only sees their own customers/transactions) — enforced at the service layer by scoping queries to the authenticated `userId`, not just relying on the URL.
- Device biometric/PIN unlock stays a **client-side** concern (mobile app); backend only handles account-level auth and password reset.

## 8. Exception Handling Strategy

- Centralized `@RestControllerAdvice` (`GlobalExceptionHandler`) mapping exceptions to HTTP status + a standard error body: `{ timestamp, status, error, message, path }`.
- Custom exceptions: `ResourceNotFoundException` (404), `DuplicateResourceException` (409), `InvalidCredentialsException` (401), `AccessDeniedException` (403), `BusinessRuleException` (422 — e.g. invalid transaction amount).
- `MethodArgumentNotValidException` (bean validation failures) mapped to 400 with a field-level error list.
- All exceptions logged with correlation/request id; no stack traces leaked to the client.

## 9. Validation Strategy

- **DTO-level**: Bean Validation annotations (`@NotBlank`, `@Email`, `@Positive`, `@Size`, `@Pattern`) on request DTOs.
- **Custom validators**: currency code (ISO 4217 subset: PKR/USD/INR), phone number format.
- **Service-level business validation**: e.g., a `PAYMENT_IN` transaction can't exceed outstanding balance if the business rule requires it; category must belong to the requesting user before an expense references it.
- Validation errors surfaced through the same standardized error response used by the exception handler.

---

### Suggested tech stack for implementation phase
Java 21, Spring Boot 3.x, Spring Web, Spring Data JPA, Spring Security, MySQL/PostgreSQL, Lombok, MapStruct (DTO mapping), JJWT, springdoc-openapi (Swagger), JUnit 5 + Mockito for tests.
