# License Portal Backend

License Portal Backend is a Spring Boot application built using **Java 21**, **Kotlin**, and **Maven**.

The application uses an embedded SQLite database (`license_portal.db`) with preloaded system data such as roles, permissions, role-permissions, and default users.

---

# Requirements

Before running the application, make sure you have installed:

- Java 21
- Maven 3+

Verify installations:

```bash
java -version
mvn -version
```

---

# Project Technologies

- Java 21
- Kotlin
- Spring Boot
- Maven
- SQLite

---

# Clone the Project

```bash
git clone <repository-url>
cd <project-folder>
```

---

# Database

The project includes a built-in SQLite database file:

```text
license_portal.db
```

The database already contains seeded data including:

- Roles
- Permissions
- Role Permissions
- Users

---

# Default Users Credentials

```text
 Username           Password      	Role 

admin@nbr.rw        Password@123     ADMIN

applicant@bk.rw		Password@123     APPLICANT

reviewer@nbr.rw		Password@123  	  REVIEWER

approver@nbr.rw		Password@123  	  APPROVER
```

> IMPORTANT: Change the default password after first login in production environments.

---



# Running the Application

## Run Using Maven

```bash
mvn spring-boot:run
```

---

# Build the Application

```bash
mvn clean package
```

After building, run the generated JAR file:

```bash
java -jar target/<jar-file-name>.jar
```

Example:

```bash
java -jar target/license-portal-0.0.1-SNAPSHOT.jar
```

---

# Application Configuration

Configuration file location:

```text
src/main/resources/application.properties
```

Example database configuration:

```properties
spring.datasource.url=jdbc:sqlite:license_portal.db
spring.datasource.driver-class-name=org.sqlite.JDBC

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

---

# API Authentication

The application uses JWT authentication.

After login, include the token in request headers:

```http
Authorization: Bearer <token>
```
 

# Features

- Authentication & Authorization
- Role-Based Access Control (RBAC)
- Permission Management
- Workflow Approvals
- Audit Trail Logging
- JWT Security
- File Upload Support
- Embedded SQLite Database

---

# Notes

- The SQLite database is automatically loaded on application startup.
- Initial system data is already seeded in the database.
- Ensure Java 21 is used to avoid compatibility issues.
---

## Swagger Documentation

Once the application is running, open:

```text
http://localhost:8080/swagger-ui/index.html
```

OpenAPI JSON documentation:

```text
http://localhost:8080/v3/api-docs
```

---

## Postman Collection

A ready-to-use Postman collection is available in the project directory:

```text
docs/api/License OpenAPI.postman_collection.json
```

### Importing into Postman

1. Open Postman
2. Click **Import**
3. Select the file:

```text
docs/api/License OpenAPI.postman_collection.json
```
