# UCUNav Backend

Spring Boot REST API for the UCUNav mobile application and admin dashboard.

## Features

- User registration, login, JWT authentication, and password recovery
- Building and facility information
- Favorites, recent searches, and accessibility preferences
- Campus announcements, FAQs, settings, map calibration, waypoints, and pathways
- Administrator APIs for campus data, dashboard statistics, activity logs, and image uploads
- Ask UCUNav answers campus questions from matching database content

## Technology

- Java 17
- Spring Boot 4.1.1
- Spring Security and JWT
- Spring Data JPA and Hibernate
- MySQL Connector/J
- Maven
- dotenv-java
- Gmail SMTP, Cloudinary, and Gemini integrations

## Project structure

    src/main/java/com/ucunav/backend/
    ├── config/       Security, JWT, and upload configuration
    ├── controller/  REST endpoints
    ├── dto/         Request and response objects
    ├── entity/      JPA database entities
    ├── exception/   API exception handling
    ├── repository/  Database access
    ├── service/     Application and business logic
    └── util/        Shared utilities

    src/main/resources/
    └── application.properties

## Prerequisites

- JDK 17
- Maven
- A reachable MySQL database
- Network access to configured external services

## Configuration

The application loads values from a local .env file when present and also supports operating-system environment variables. Keep real secrets out of GitHub. Configure these values in your local environment or hosting provider:

    DB_URL=jdbc:mysql://<mysql-host>:<port>/<database-name>
    DB_USER=<database-user>
    DB_PASSWORD=<database-password>
    JWT_SECRET=<long-random-secret>
    MAIL_USERNAME=<gmail-address>
    MAIL_APP_PASSWORD=<gmail-app-password>
    GEMINI_API_KEY=<gemini-api-key>
    CLOUDINARY_URL=<cloudinary-url>
    APP_CORS_ALLOWED_ORIGINS=http://localhost:5173,http://localhost:8081

To seed the first administrator, configure all four values below. The seeder creates an administrator only when the database has no admin account; it does not overwrite an existing admin.

    ADMIN_IDENTIFIER=<admin-login-id>
    ADMIN_FULL_NAME=<admin-name>
    ADMIN_EMAIL=<admin-email>
    ADMIN_PASSWORD=<strong-unique-password>

Image uploads require CLOUDINARY_URL. If Cloudinary is not configured, the upload endpoint returns a service-unavailable response and the admin dashboard can use a pasted image URL instead.

## Database setup

UCUNav uses a MySQL database, which may be hosted on Aiven. Apply the database schema to the intended database before starting the API. Hibernate is configured with ddl-auto=validate: it validates entity/table compatibility but does not create or update tables. Keep schema changes and entity changes in sync.

## Run locally

From the backend directory:

    mvn spring-boot:run

Compile the project:

    mvn -q compile

Build a deployable JAR:

    mvn clean package

Run the packaged JAR:

    java -jar target/backend-0.0.1-SNAPSHOT.jar

## API overview

- Authentication: /api/auth/**
- Buildings and facilities: /api/buildings/** and /api/facilities/**
- User features: /api/favorites, /api/recent-searches, /api/accessibility-preferences, and /api/users/me
- Campus content: /api/announcements, /api/faq, and /api/settings
- Map data: /api/map-calibration, /api/waypoints, and /api/pathways
- Ask UCUNav: POST /api/ask-ucunav
- Administrator operations: /api/admin/**

Protected requests use an Authorization: Bearer <token> header. Administrator endpoints require an administrator role. Configure APP_CORS_ALLOWED_ORIGINS with the exact browser origins used by the dashboard and Expo Web. Native mobile requests do not use browser CORS, but still require a reachable backend address.

## Security notes

- Passwords are stored as BCrypt hashes.
- Password-reset codes are hashed, expire after 30 minutes, and become invalid after five incorrect attempts.
- Ask UCUNav requires authentication, limits requests per user, blocks common prompt-injection phrases, and avoids an AI call when campus data does not match the question.
- Never commit .env files, API keys, passwords, JWT secrets, or production database URLs.

[Visit Repository Admin](https://github.com/jude342/UCUNav-frontend-admin) <br>
[Visit Repository Mobile](https://github.com/jude342/UCUNav-frontend-mobile)
