# Student Management System

Spring Boot web application for managing student records, entering marks, and generating performance reports.

## Features

- Student CRUD with validation
- Marks entry, update, and delete for each student
- Search students by registration number, name, or email
- Dashboard with overall statistics and top performers
- Student performance report page
- CSV report download for each student
- Thymeleaf UI with responsive layout

## Tech Stack

- Java 21
- Spring Boot 3
- Spring Data JPA
- Thymeleaf
- MySQL
- Maven

## Project Structure

- `src/main/java/com/example/studentmanagement` contains controllers, services, repositories, entities, and view models
- `src/main/resources/templates` contains Thymeleaf pages
- `src/main/resources/static/css` contains the stylesheet

## Database Setup

This project includes a private local MySQL setup in the `local-mysql` folder and uses the MySQL binaries already installed on this PC.

1. Initialize and start local MySQL:

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\init-local-mysql.ps1
```

2. The application is already configured to use:

```properties
spring.datasource.url=jdbc:mysql://127.0.0.1:3307/student_management_system
spring.datasource.username=student_app
spring.datasource.password=StudentApp@123
```

The app uses `spring.jpa.hibernate.ddl-auto=update`, so tables are created automatically on startup.

## Run the Application

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\run-project.ps1
```

Open [http://localhost:8080](http://localhost:8080).

## Useful Commands

Start only MySQL:

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\start-local-mysql.ps1
```

Stop MySQL:

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\stop-local-mysql.ps1
```

## Run Tests

```bash
mvn test
```

## Notes

- Tests run against an in-memory H2 database in MySQL compatibility mode.
- CSV report export is available from the student detail page and report page.
