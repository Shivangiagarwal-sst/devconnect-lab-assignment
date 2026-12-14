# DevConnect – Developer Collaboration Platform

## Overview
DevConnect is a Spring Boot REST API application that connects developers and projects. It supports developer management, project management, skill-based searching, and project membership.

## Technologies Used
- Java 17
- Spring Boot
- Spring Data JPA
- PostgreSQL
- Maven
- REST APIs

## Project Structure
- `controller` – REST API endpoints
- `service` – Business logic
- `repository` – Database operations
- `model` – JPA entities
- `dto` – Request and response objects

## Main Features
- Create, retrieve, update, and partially update developers.
- Search developers by skill.
- Create, retrieve, update, and partially update projects.
- Search projects by skill.
- Retrieve projects associated with a developer.
- Persist data using PostgreSQL.

## Running the Application
1. Configure PostgreSQL in `src/main/resources/application.properties`.
2. Set your database credentials locally.
3. Run the application:

```bash
./mvnw spring-boot:run
```

The application runs on `http://localhost:8080`.

## API Base Paths
- Developers: `/api/v1/developers`
- Projects: `/api/v1/projects`

## Running Tests

```bash
./mvnw clean test
```
