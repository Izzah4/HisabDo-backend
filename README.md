# HisabDo Backend

Spring Boot REST API foundation for **HisabDo** (Khata & Ledger app for shopkeepers).

## Status
Architecture & project skeleton only — feature implementation begins next.
See `Day8-Capstone-HisabDo-Architecture.md` for the full design (features, ERD, API list,
auth plan, exception & validation strategy).

## Stack
Java 21 · Spring Boot 3.3 · Spring Data JPA · Spring Security (JWT) · MySQL

## Run
```bash
mvn spring-boot:run
```
Health check: `GET http://localhost:8080/api/health`

## Package structure
```
com.hisabdo.backend
 ├── config
 ├── controller
 ├── service / service.impl
 ├── repository
 ├── entity
 ├── dto (request / response)
 ├── mapper
 ├── exception
 ├── security
 ├── validation
 └── util
```
