# Endterm Project API (Spring Boot)

This is the endterm transformation of Assignment 3/4 into a **Spring Boot RESTful API** with:
- Layered architecture (Controller → Service → Repository → Database)
- Creational Design Patterns (**Singleton**, **Factory**, **Builder**)
- Component Principles (REP/CCP/CRP) reflected by the package layout
- Global exception handling with REST error responses
- SQLite database (via JDBC)

## Domain
A small learning platform backend:
- **Instructors**
- **Courses** (abstract base type) with subtypes:
  - `VideoCourse`
  - `LiveCourse`
- **Enrollments** linking students to courses

---

## How to run
Prereqs: Java 17+ and Maven.

```bash
cd endterm-project-api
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

Example: create instructor
```bash
curl -X POST http://localhost:8080/api/instructors \
  -H "Content-Type: application/json" \
  -d '{"name":"Dr. Smith"}'
```

### Courses
- `GET /api/courses`
- `GET /api/courses/{id}`
- `POST /api/courses`
- `PUT /api/courses/{id}`
- `DELETE /api/courses/{id}`

Example: create VIDEO course
```bash
curl -X POST http://localhost:8080/api/courses \
  -H "Content-Type: application/json" \
  -d '{
        "name":"Java JDBC",
        "price":120,
        "type":"VIDEO",
        "instructorId":1,
        "videoHours":10
      }'
```

Example: create LIVE course
```bash
curl -X POST http://localhost:8080/api/courses \
  -H "Content-Type: application/json" \
  -d '{
        "name":"Design Patterns Live",
        "price":150,
        "type":"LIVE",
        "instructorId":1,
        "liveSessions":6
      }'
```

### Enrollments
- `GET /api/enrollments`
- `GET /api/enrollments/{id}`
- `POST /api/enrollments`
- `PUT /api/enrollments/{id}`
- `DELETE /api/enrollments/{id}`

Example: enroll student 100 into course 1
```bash
curl -X POST http://localhost:8080/api/enrollments \
  -H "Content-Type: application/json" \
  -d '{"studentId":100, "courseId":1}'
```

---

## Error Handling
All errors are returned as JSON via `@ControllerAdvice` (`GlobalExceptionHandler`).

Example (404):
```json
{
  "timestamp": "2026-02-08T12:00:00Z",
  "status": 404,
  "error": "Not Found",
  "message": "Course not found: 999",
  "path": "/api/courses/999"
}
```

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
Migrating from a console JDBC app to Spring Boot required clear separation of responsibilities and consistent error handling. Using DTOs kept the API stable even when domain objects evolved, and creational patterns helped make object construction/creation explicit in a REST architecture.
