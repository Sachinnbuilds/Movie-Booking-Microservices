# MovieBooking-Microservices

A production-style movie ticket booking backend built using Spring Boot Microservices. The system demonstrates service decomposition, stateless authentication, inter-service communication, distributed data management, and booking lifecycle orchestration.

---

## Overview

MovieBooking-Microservices simulates the backend architecture of an online movie ticketing platform. The application is split into independent services, each owning its own database and business domain.

The project was built to explore real-world backend engineering concepts including:

* Microservices Architecture
* JWT Authentication & Authorization
* Service-to-Service Communication
* Distributed Data Ownership
* Booking State Management
* Global Exception Handling
* Multi-Module Maven Projects

---

## Architecture

```text
                    +------------------+
                    | Identity Service |
                    |     Port 8085    |
                    +---------+--------+
                              |
                              | JWT
                              v

+------------------+     +--------------------+
| Movie Catalog    |<--->|  Booking Service   |
| Service          |     |    Port 8084       |
| Port 8083        |     +--------------------+
+------------------+

```

### Services

| Service               | Port | Database         | Responsibility                                       |
| --------------------- | ---- | ---------------- | ---------------------------------------------------- |
| Identity Service      | 8085 | identity_db      | User registration, authentication, JWT generation    |
| Movie Catalog Service | 8083 | movie_catalog_db | Movies, theaters, show schedules, ticket information |
| Booking Service       | 8084 | booking_db       | Seat reservations, booking lifecycle management      |

---

## Repository Structure

```text
MovieBooking-Microservices/
│
├── identity-service/
│   └── Authentication & JWT generation
│
├── movie-catalog-service/
│   └── Movie inventory and scheduling
│
├── booking-service/
│   └── Booking workflow and seat management
│
├── pom.xml
└── README.md
```

---

## Key Engineering Concepts

### Stateless Authentication

Authentication is handled through JSON Web Tokens (JWT).

* Users authenticate via the Identity Service
* JWT tokens are generated using HS384 signing
* Protected services validate tokens independently
* No server-side session storage is required

### Inter-Service Communication

The Booking Service communicates with the Movie Catalog Service using Spring Cloud OpenFeign.

Before creating a reservation:

1. Booking Service receives request
2. Movie Catalog Service validates movie/show information
3. Booking workflow proceeds only after validation

### Booking Lifecycle Management

Seats move through predefined states:

```text
AVAILABLE
    ↓
LOCKED
    ↓
BOOKED
```

Features:

* Temporary seat locking
* Reservation expiration handling
* Automatic cleanup of stale reservations
* Prevention of duplicate bookings

### Centralized Error Handling

A global exception handling layer standardizes API responses.

Implemented using:

```java
@RestControllerAdvice
```

Benefits:

* Consistent error payloads
* Clean HTTP status mapping
* No internal stack trace exposure
* Improved API consumer experience

---

## Technology Stack

### Backend

* Java 17
* Spring Boot
* Spring Web
* Spring Data JPA
* Spring Security

### Communication

* Spring Cloud OpenFeign

### Security

* JWT (JJWT)

### Database

* MySQL 8

### Build Tool

* Maven

---

## Database Setup

Create the required databases:

```sql
CREATE DATABASE identity_db;
CREATE DATABASE movie_catalog_db;
CREATE DATABASE booking_db;
```

Configure credentials inside each service's:

```text
src/main/resources/application.properties
```

---

## Running the Project

### Clone Repository

```bash
git clone https://github.com/<your-username>/MovieBooking-Microservices.git

cd MovieBooking-Microservices
```

### Build All Modules

```bash
mvn clean install
```

### Start Services

Identity Service

```bash
cd identity-service
mvn spring-boot:run
```

Movie Catalog Service

```bash
cd movie-catalog-service
mvn spring-boot:run
```

Booking Service

```bash
cd booking-service
mvn spring-boot:run
```

---

## Authentication Flow

```text
User Login
      │
      ▼
Identity Service
      │
      ▼
JWT Token Issued
      │
      ▼
Protected API Request
      │
      ▼
Booking Service Validates JWT
      │
      ▼
Access Granted
```

---

## Sample Authorization Header

```http
Authorization: Bearer <JWT_TOKEN>
```

---

## Future Improvements

* API Gateway
* Service Discovery (Eureka)
* Distributed Tracing
* Centralized Configuration Server
* Docker Containerization
* Kafka-based Event Communication
* Redis Caching
* CI/CD Pipeline Integration
* Monitoring with Prometheus & Grafana

---

## Learning Outcomes

This project demonstrates practical experience with:

* Spring Boot Microservices
* REST API Design
* JWT Security
* Database Isolation per Service
* Service Communication Patterns
* Exception Handling Strategies
* Maven Multi-Module Projects
* Backend System Design
* Transaction Lifecycle Management
* Production-Oriented Architecture Patterns
