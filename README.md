# REST-API-investment-tracker
University project: Investment tracker REST API with currency rates from NBP.

REST API for tracking investments and users. Includes currency exchange rates fetched from the public NBP API.

## Tech stack
- Java + Spring Boot (MVC)
- Spring Data JPA + Hibernate
- PostgreSQL
- Maven

## Features
- CRUD for investments
- Basic user management
- Currency conversion using NBP exchange rates

## Getting started

### 1) Configure application properties
Create a local config file (not committed to Git):

1. Copy:
   `src/main/resources/application.example.properties`
   to:
   `src/main/resources/application.properties`
2. Set your local database connection settings.

### 2) Run the app

The app will start on the port configured in `application.properties`.

## API quick test
You can use `src/request.http` (IntelliJ HTTP Client) to try endpoints quickly.

## Notes
- Exchange rates are fetched from the public NBP API (no API key required).
