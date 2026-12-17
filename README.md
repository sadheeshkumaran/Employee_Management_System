# Employee Management System

A learning/practical-assignment backend using Java 17, Spring Boot, Gradle, MySQL, Spring Data JPA, Spring Security and JWT.

## Features
- Employee CRUD REST APIs
- Composite primary key: `(employee_id, department_code)`
- CSV upload with per-row validation and duplicate detection
- Pagination
- JWT login and stateless authentication
- Bean Validation and centralized exception handling

## Requirements
- JDK 17
- MySQL 8+
- IntelliJ IDEA or Gradle

## 1. Configure database credentials
Set environment variables before starting the app, or edit `src/main/resources/application.yml` locally:
- `DB_PASSWORD`: MySQL password
- `DEMO_PASSWORD`: demo login password (default `ChangeMe123!`)
- `JWT_SECRET`: random secret with at least 32 characters

The application creates the `employee_management_system` database if MySQL permissions allow it.

PowerShell example:
```powershell
$env:DB_PASSWORD="your-mysql-password"
$env:JWT_SECRET="replace-with-a-long-random-secret-of-at-least-32-characters"
$env:DEMO_PASSWORD="ChangeMe123!"
.\gradlew bootRun
```
If no Gradle wrapper is present, use IntelliJ Gradle Tasks > application > bootRun, or run `gradle bootRun`.

## 2. Demo login
`POST http://localhost:8080/api/auth/login`
```json
{"username":"admin","password":"ChangeMe123!"}
```
Copy `accessToken` from the response. In Postman, choose Authorization > Bearer Token and paste only the token value.

## 3. Employee APIs
All `/api/employees/**` endpoints require a valid JWT.

Create:
`POST /api/employees`
```json
{
  "employeeId": 1001,
  "departmentCode": "IT",
  "employeeName": "Asha Kumar",
  "email": "asha.kumar@example.com",
  "salary": 55000
}
```

List with pagination:
`GET /api/employees?page=0&size=10`

Get one:
`GET /api/employees/1001/IT`

Update (the body must contain the same composite key):
`PUT /api/employees/1001/IT`
```json
{
  "employeeId": 1001,
  "departmentCode": "IT",
  "employeeName": "Asha Kumar Updated",
  "email": "asha.updated@example.com",
  "salary": 60000
}
```

Delete:
`DELETE /api/employees/1001/IT`

CSV upload:
`POST /api/employees/upload`
- Authorization: Bearer Token
- Body > form-data
- key `file`, type File, choose a `.csv` file
- Do not manually set Content-Type; Postman creates the multipart boundary.

CSV header must be:
`employee_id,department_code,employee_name,email,salary`

## Important implementation notes
- `EmployeeId` is an `@Embeddable` composite key and implements `equals`/`hashCode`.
- CSV parsing in this learning sample expects simple comma-separated fields without embedded commas or quoted multiline values. For general-purpose CSV, use a dedicated parser such as Apache Commons CSV.
- CSV processing runs in one transaction. For very large files, use chunked/batch processing and explicit partial-failure design.
- Demo user is in-memory, not a production user-management system.
- `ddl-auto: update` is for development; use schema migrations in production.
- Keep secrets out of source control. Rotate any credential or token that has been exposed.
