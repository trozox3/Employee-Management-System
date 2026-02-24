# Employee Management System (Spring Boot + REST + MySQL)

A complete backend Employee Management System built using:
- **Spring Boot 3**
- **RESTful APIs**
- **Spring Data JPA**
- **MySQL**
- **Bean Validation**

## Features

- Department management (CRUD)
- Employee management (CRUD)
- Employee listing with:
  - pagination
  - sorting
  - filtering by department and status
- Validation and structured error responses
- Global exception handling
- CORS configuration for frontend integration
- Integration tests with H2 in-memory DB

---

## Project Structure

```text
src/main/java/com/example/ems
├── config
├── controller
├── dto
├── entity
├── exception
├── repository
└── service
```

---

## Prerequisites

- Java 17+
- Maven 3.9+
- Docker (optional, for MySQL)

---

## Run MySQL quickly (Docker)

```bash
docker compose up -d
```

MySQL defaults:
- host: `localhost`
- port: `3306`
- database: `employee_management`
- username: `root`
- password: `root`

---

## Configure application

Default config is in `src/main/resources/application.yml`.

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/employee_management?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
    username: root
    password: root
```

---

## Run the application

```bash
mvn spring-boot:run
```

Base URL: `http://localhost:8080`

---

## API Endpoints

### Departments

- `POST /api/v1/departments` - Create department
- `GET /api/v1/departments` - List all departments
- `GET /api/v1/departments/{departmentId}` - Get department by ID
- `PUT /api/v1/departments/{departmentId}` - Update department
- `DELETE /api/v1/departments/{departmentId}` - Delete department

### Employees

- `POST /api/v1/employees` - Create employee
- `GET /api/v1/employees/{employeeId}` - Get employee by ID
- `GET /api/v1/employees` - List employees (with filters)
- `PUT /api/v1/employees/{employeeId}` - Update employee
- `DELETE /api/v1/employees/{employeeId}` - Delete employee

#### Query Parameters for employee list

- `departmentId` (optional)
- `status` (optional: `ACTIVE`, `ON_LEAVE`, `INACTIVE`, `TERMINATED`)
- `page` (default `0`)
- `size` (default `10`)
- `sortBy` (default `id`)
- `sortDir` (default `asc`)

---

## Sample Requests

### Create Department

```http
POST /api/v1/departments
Content-Type: application/json

{
  "name": "Engineering",
  "description": "Builds and maintains products"
}
```

### Create Employee

```http
POST /api/v1/employees
Content-Type: application/json

{
  "firstName": "Alice",
  "lastName": "Johnson",
  "email": "alice.johnson@example.com",
  "phoneNumber": "+1-202-555-0101",
  "jobTitle": "Software Engineer",
  "salary": 85000,
  "hireDate": "2024-01-15",
  "status": "ACTIVE",
  "departmentId": 1
}
```

---

## Run tests

```bash
mvn test
```

---

## Build JAR

```bash
mvn clean package
```

Generated artifact in `target/`.
