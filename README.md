# Bharat Heritage Hub - back end

Spring Boot backend with JWT auth and MySQL.

## Prerequisites

- Java 17+
- Maven 3.9+
- MySQL running locally

## Database

Configured in `src/main/resources/application.properties`:

- Database: `bharat_heritage_hub`
- Username: `root`
- Password: configured as provided

## Run

mvn spring-boot:run

Server starts on http://localhost:8080

## API Endpoints

- POST `/api/auth/register`
- POST `/api/auth/login`
- POST `/api/auth/change-password` (auth)
- GET `/api/monuments`
- GET `/api/admin/users` (admin)
- GET `/api/articles`
- POST `/api/articles` (auth)
- GET `/api/discussions`
- POST `/api/discussions` (auth)
