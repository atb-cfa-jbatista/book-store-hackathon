# Bookstore

Book inventory API built with Java 17, Jersey, Grizzly, and MongoDB.

## Prerequisites
- Java 17
- Maven 3.9+
- Docker and Docker Compose
- A running MongoDB instance or the provided Docker setup

## Getting started
1. Clone the repository.
2. Start the supporting services with `docker-compose up`.
3. Build and run the application with:
   ```bash
   mvn clean package
   java -jar target/bookstore-java-0.1.0-SNAPSHOT.jar
   ```

## API documentation
- OpenAPI document: [openapi.yaml](openapi.yaml)
- Local API docs endpoint: http://localhost:8080/api/v3/api-docs
- Swagger UI is available through the OpenAPI document in non-production environments.

## Testing
Run unit tests with:
```bash
mvn test
```

## Architecture notes
The service exposes REST endpoints for listing, creating, and updating books. Persistence is handled through a dedicated repository layer, and validation errors are returned as RFC 7807-style problem responses.

## Maintainers
Contact the maintainers through the repository team channel for support.

