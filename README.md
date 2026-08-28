# Hospital Appointment Scheduling API

Zelvora Industry Labs - Week 3 Java Development project.

## Features

- Doctor management
- Configurable doctor working hours
- Patient record management
- Appointment booking and cancellation
- Overlapping appointment conflict detection
- JWT authentication and role-based authorization
- Waitlist
- Simulated email notification when a cancelled slot becomes available
- Swagger/OpenAPI documentation
- MySQL database

## Tech Stack

- Java 17
- Spring Boot 3.5.5
- Spring Web
- Spring Data JPA / Hibernate
- Spring Security
- JWT (JJWT)
- MySQL
- Swagger/OpenAPI

## 1. Create the database

The application can create the database automatically if MySQL is running.

Make sure MySQL is running and update:

`src/main/resources/application.properties`

Change:

`spring.datasource.username=root`
`spring.datasource.password=YOUR_MYSQL_PASSWORD`

## 2. Run

From the project root:

```bash
mvn spring-boot:run
```

Or run `HospitalAppointmentApiApplication.java` from IntelliJ.

## 3. Swagger

Open:

http://localhost:8080/swagger-ui.html

## Authentication

Register a patient:

```http
POST /api/auth/register
Content-Type: application/json

{
  "username": "patient1",
  "password": "password123",
  "role": "PATIENT"
}
```

Then login:

```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "patient1",
  "password": "password123"
}
```

Copy the returned JWT and use:

`Authorization: Bearer YOUR_TOKEN`

Public registration intentionally creates only PATIENT accounts. In a real hospital system, ADMIN/DOCTOR/STAFF accounts should be provisioned by an administrator.

## Main API endpoints

### Authentication

- POST `/api/auth/register`
- POST `/api/auth/login`

### Doctors

- GET `/api/doctors`
- GET `/api/doctors/{id}`
- POST `/api/doctors`
- PUT `/api/doctors/{doctorId}/schedule`
- GET `/api/doctors/{doctorId}/schedule`

### Patients

- GET `/api/patients`
- GET `/api/patients/{id}`
- POST `/api/patients`
- PUT `/api/patients/{id}`
- DELETE `/api/patients/{id}`

### Appointments

- POST `/api/appointments`
- GET `/api/appointments/doctor/{doctorId}?date=2026-08-25`
- GET `/api/appointments/patient/{patientId}`
- PUT `/api/appointments/{id}/cancel`
- PUT `/api/appointments/{id}/complete`

### Waitlist

- POST `/api/waitlist`
- GET `/api/waitlist?doctorId=1&date=2026-08-25`

## Example flow

1. Register/login.
2. Create a doctor using an ADMIN/STAFF token.
3. Configure the doctor's Monday-Friday working hours.
4. Create a patient.
5. Book an appointment.
6. Try booking an overlapping time to see conflict detection.
7. Add another patient to the waitlist.
8. Cancel the booked appointment.
9. Check the console: the next eligible waitlisted patient receives a simulated email notification.

## Important note

The email feature is intentionally simulated because the project brief says "simulated email alert." No real email provider is required.
