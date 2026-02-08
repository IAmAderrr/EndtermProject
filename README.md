# Endterm Project API (Spring Boot)

This is the endterm project using:
- Layered architecture (Controller → Service → Repository → Database)
- Creational Design Patterns 
- Component Principles (REP/CCP/CRP) reflected by the package layout
- Global exception handling with REST error responses
- SQLite database (via JDBC)

## Domain
A learning platform backend:
- **Instructors**
- **Courses** with subtypes:
  - `VideoCourse`
  - `LiveCourse`
- **Enrollments** linking students to courses

---

## How to run
Prereqs: Java 17+ and Maven.

```bash
mvn spring-boot:run
```

The API starts on `http://localhost:8080`.

Database:
- SQLite file `alibi.db` is created in the project root
- Schema is auto-initialized from `src/main/resources/schema.sql`

---

## REST API Documentation
### Instructors
- `GET /api/instructors`
- `GET /api/instructors/{id}`
- `POST /api/instructors`
- `PUT /api/instructors/{id}`
- `DELETE /api/instructors/{id}`

### Courses
- `GET /api/courses`
- `GET /api/courses/{id}`
- `POST /api/courses`
- `PUT /api/courses/{id}`
- `DELETE /api/courses/{id}`


### Enrollments
- `GET /api/enrollments`
- `GET /api/enrollments/{id}`
- `POST /api/enrollments`
- `PUT /api/enrollments/{id}`
- `DELETE /api/enrollments/{id}`
- 
---

## Error Handling
All errors are returned as JSON via `@ControllerAdvice` (`GlobalExceptionHandler`).

---

## Design Patterns (Required)
### Singleton
- `patterns/singleton/AppLogger` – shared logging service
- `patterns/singleton/DatabaseConfigManager` – shared DB config accessor

### Factory
- `patterns/factory/CourseFactory` creates `VideoCourse` or `LiveCourse` while returning the base type `Course`.

### Builder
- `patterns/builder/CourseBuilder` builds course objects (many parameters + optional fields).
- `patterns/builder/EnrollmentBuilder` builds `Enrollment` objects fluently.

---

## Component Principles (REP / CCP / CRP)
Package organization aligns with the recommended structure:
- `controller` contains only REST controllers
- `service` contains business logic that changes together with use-cases (CCP)
- `repository` is reusable DB access code (REP)
- `patterns` is isolated so other modules do not depend on unused pattern code (CRP)
- `model` contains only domain entities
- `dto` isolates API contracts from domain entities

---

## SOLID & Advanced OOP Summary
- **S**: controllers delegate; services coordinate; repositories persist
- **O**: new course types can be added by extending `Course` and updating the factory
- **L**: `Course` subtypes (`VideoCourse`, `LiveCourse`) can be used wherever `Course` is expected
- **I**: small interfaces kept in `model/interfaces`
- **D**: high-level services depend on repositories via constructor injection

---

## Database Schema
See `src/main/resources/schema.sql`.

---

## UML Diagram
`docs/uml.png`

---

## Reflection
Migrating from a console JDBC app to Spring Boot required me to learn new skills about GET/POST commands. Using DTOs kept the API stable even when domain objects evolved, and creational patterns helped make object construction/creation explicit in a REST architecture.
