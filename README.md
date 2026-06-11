# Employee Management System with Multi-Database Connectivity (MySQL + MongoDB)

## Project Overview
A Spring Boot REST API that manages employee records using MySQL as the primary database and MongoDB for audit/history logs. Demonstrates CRUD operations, multi-database connectivity, synchronization, validation, and global exception handling.

## Architecture
Layered architecture: Controller -> Service -> Repository (MySQL + MongoDB) -> DBs

## Technology Stack
- Java 8
- Spring Boot 2.x
- Spring JDBC (`JdbcTemplate`)
- MongoTemplate
- MySQL
- MongoDB
- Maven

## Setup

### Root `.env`
Create a `.env` file in the project root and keep database credentials there:

```properties
DB_HOST=localhost
DB_PORT=3306
DB_NAME=employee_db
DB_USERNAME=root
DB_PASSWORD=your_mysql_password
MONGO_HOST=localhost
MONGO_PORT=27017
MONGO_DB=employeedb
SERVER_PORT=8081
```

### MySQL
1. Start MySQL server.
2. Create database and user (example):

```sql
CREATE DATABASE employee_db;
-- Run `src/main/resources/schema.sql` to create `employee` table or run manually:
-- CREATE TABLE employee (...)
```

3. Update `src/main/resources/application.properties` if credentials differ.

### MongoDB
1. Start MongoDB server (default port 27017).
2. Database `employeedb` will be used.

## Build and Run

From project root in PowerShell:

```powershell
mvn clean package
mvn spring-boot:run
```

The application runs on port `8081` (configured in `application.properties`).

## API Endpoints
Base URL: `/api/employees`

- POST `/api/employees` : Create employee
- GET `/api/employees/{id}` : Get employee by id
- GET `/api/employees` : Get all employees
- PUT `/api/employees/{id}` : Update employee
- DELETE `/api/employees/{id}` : Delete employee
- GET `/api/employees/audit/{employeeId}` : Get audit history for an employee

## Sample Request (Create)

POST /api/employees

```json
{
  "firstName": "Ravi",
  "lastName": "Kumar",
  "address": "No. 12, MG Road, Bengaluru",
  "salary": 45000.0,
  "joiningDate": "2022-06-01"
}
```

## Indian Sample Seed Data
Use the following SQL to pre-load the MySQL `employee` table with Indian sample records:

```sql
INSERT IGNORE INTO employee (employee_id, first_name, last_name, address, salary, joining_date) VALUES
(1, 'Ravi', 'Kumar', 'No. 12, MG Road, Bengaluru', 45000.00, '2022-06-01'),
(2, 'Asha', 'Patel', 'Flat 5, C Scheme, Ahmedabad', 52000.00, '2021-03-10'),
(3, 'Sanjay', 'Sharma', 'B-4, Connaught Place, New Delhi', 60000.00, '2020-11-20'),
(4, 'Priya', 'Nair', 'Kakkanad, Kochi', 48000.00, '2023-02-14');
```

## Logging
Uses SLF4J through Spring Boot. Logs created/updated/deleted/audit events and errors.

## Postman
See `postman/postman_collection.json` for sample requests.

## Git Commands
```
git init
git add .
git commit -m "Employee Management System with MySQL and MongoDB"
git branch -M main
git remote add origin <repository-url>
git push -u origin main
```

## Notes
- This project uses `JdbcTemplate` for MySQL operations and `MongoTemplate` for MongoDB.
- Validation uses `javax.validation` annotations.
- Do not use JPA/Hibernate or Lombok.

