# Technical Documentation - Book Store Hackathon

## Purpose
This repository contains a small Java 11 REST API for managing bookstore inventory backed by MongoDB.

The implementation uses:
- Jersey for JAX-RS resources
- Grizzly as the embedded HTTP server
- MongoDB Java driver for persistence
- JSON-B for request and response serialization
- JUnit 5 and Mockito for tests
- JaCoCo for test coverage reporting
- Docker multi-stage build for container packaging

## High-Level Architecture
The application follows a simple three-layer structure:

1. HTTP layer
   - accepts REST requests under `/api`
   - exposes the book endpoints from `BookController`

2. Service layer
   - contains catalog and persistence logic in `BookService`
   - performs category lookup, book retrieval, create, and update operations

3. Data layer
   - stores book documents in MongoDB collection `books`
   - seeds category metadata through MongoDB init scripts

The runtime is intentionally lightweight and does not use Spring, CDI, or a separate repository abstraction.

## Runtime Flow
Startup sequence:

1. `BookstoreApp.main` creates a Jersey `ResourceConfig`.
2. `JsonBindingFeature` is registered so POJOs are serialized as JSON.
3. `BookController` is registered as the REST resource.
4. Grizzly starts an embedded server at `http://0.0.0.0:8080/api/`.
5. Requests are routed to controller methods, which call `BookService`.
6. `BookService` opens a MongoDB client, reads or writes documents, and returns `Book` objects.

There is no graceful shutdown hook in the current implementation.

## Project Structure

### Source Layout
- `src/main/java/com/bookstore/BookstoreApp.java`
  - application entry point
  - server bootstrap and Jersey registration

- `src/main/java/com/bookstore/controller/`
  - REST resource classes and request DTOs
  - `BookController`
  - `CreateBookDTO`
  - `UpdateBookDTO`

- `src/main/java/com/bookstore/service/`
  - `BookService`
  - MongoDB access and catalog logic

- `src/main/java/com/bookstore/model/`
  - domain objects
  - `Book`
  - `Category`

- `src/test/java/com/bookstore/controller/`
  - controller-level unit tests using Mockito

### Supporting Files
- `pom.xml`
  - Maven build, dependencies, test plugins, and shading configuration

- `Dockerfile`
  - multi-stage image build for packaging and runtime

- `docker-compose.yml`
  - runs the API with MongoDB

- `mongo-init/01-init-bookstore.js`
  - seeds the category catalog in MongoDB

## Package And Class Design

### `com.bookstore.BookstoreApp`
Application bootstrap class.

Responsibilities:
- defines the API base path `/api`
- creates the embedded Grizzly server
- registers JSON binding and REST resources

### `com.bookstore.controller.BookController`
REST facade for book operations.

Endpoints:
- `GET /api/books/health`
- `GET /api/books`
- `GET /api/books/single`
- `POST /api/books`
- `PUT /api/books`

Implementation notes:
- the default constructor creates a new `BookService`
- a second constructor accepts a `BookService`, which makes unit testing easier
- request validation is minimal and handled inline

### `com.bookstore.controller.CreateBookDTO`
Request model for create operations.

Fields:
- title
- author
- categoryId
- quantity
- description
- language
- active
- inactiveDate
- publisher
- publisherDate

Technical note:
- `categoryId` is a string input even though the persisted book stores an integer category id

### `com.bookstore.controller.UpdateBookDTO`
Request model for update operations.

Fields:
- id
- quantity
- active

### `com.bookstore.model.Book`
MongoDB-facing domain model.

Fields:
- id
- title
- author
- categoryId
- quantity
- description
- language
- active
- inactiveDate
- publisher
- publisherDate

Technical note:
- the model is a plain Java object with getters and setters only

### `com.bookstore.model.Category`
Static category catalog.

Behavior:
- holds the category id and display name
- exposes six predefined categories through `STATIC_CATEGORIES`

### `com.bookstore.service.BookService`
Persistence and catalog service.

Responsibilities:
- connects to MongoDB using `mongodb://mongodb:27017`
- reads all book documents from `bookstore.books`
- filters books by category
- creates new book documents
- updates quantity and active state
- resolves static categories by name

Implementation notes:
- each operation creates its own `MongoClient`
- the service does not use dependency injection
- category lookup is string based against the static list

## Integration Points

### MongoDB
Primary external integration.

Details:
- host: `mongodb`
- port: `27017`
- database: `bookstore`
- collection: `books`
- seed collection: `categories`

Write behavior:
- create inserts a full `Document`
- update writes only `quantity`, `active`, and `inactiveDate`

Read behavior:
- list operations query all documents in the collection and map them into `Book` objects

### Docker Compose
`docker-compose.yml` runs two services:
- `api`
- `mongodb`

Integration behavior:
- the API container depends on MongoDB being available
- MongoDB mounts the init script from `mongo-init/01-init-bookstore.js`
- the API receives its Mongo connection string through `MONGODB_URI`

### Embedded HTTP Server
Grizzly hosts the API directly in-process.

Details:
- base URI: `http://0.0.0.0:8080/api/`
- exposed port: `8080`
- JSON serialization: Jersey JSON-B feature

### Testing Stack
The repository currently contains controller unit tests.

Tools:
- JUnit 5
- Mockito

Coverage tooling:
- JaCoCo generates reports during `verify`

## Persistence Model
The code stores books as MongoDB documents rather than using ORM mapping.

Document shape used by the service:
- `_id`
- `title`
- `author`
- `categoryId`
- `quantity`
- `description`
- `language`
- `active`
- `inactiveDate`
- `publisher`
- `publisherDate`

Mapping behavior:
- missing `quantity` becomes `0`
- missing `categoryId` becomes `0`
- missing `active` becomes `false` when read from MongoDB unless explicitly present

## Error And Validation Behavior
The current implementation has only lightweight validation.

Observed behavior:
- `POST /api/books` returns 404 when `title` is missing
- `PUT /api/books` returns 404 when `id` is missing
- `GET /api/books/single` throws a runtime exception if `author` is supplied

Technical gap:
- there is no shared exception mapper or RFC 7807 error format
- there is no centralized bean validation layer

## Build And Packaging
### Maven
`pom.xml` configures:
- Java source and target level 11
- Jersey dependencies
- MongoDB driver
- test dependencies
- JaCoCo reporting
- Maven Shade Plugin to build an executable jar

### Docker
The Dockerfile uses a two-stage build:

1. Build stage
   - uses Maven with Eclipse Temurin 11
   - downloads dependencies and runs `mvn package -DskipTests`

2. Runtime stage
   - uses Eclipse Temurin 11 JRE
   - copies the shaded jar to `/app/app.jar`
   - exposes port `8080`

## Low-Level Implementation Notes

### List Books
`BookController.listBook` delegates to `BookService.getBookList(category)`.

Flow:
- if category is null, `listBooks()` is called
- if category matches a known category name, the service filters by numeric category id
- if category does not match, the full list is returned

### Get Single Book
`BookController.getBook` delegates to `BookService.getBook(id, name)`.

Flow:
- title lookup runs when `name` is present
- id lookup runs when `id` is present
- author lookup is not implemented

### Create Book
`BookController.createBook` delegates to `BookService.upsertBook(...)` with `id = null`.

Flow:
- title is checked in the controller
- category name is passed as a string
- service converts category name to internal id
- service creates a new MongoDB document and inserts it

### Update Book
`BookController.updateBook` delegates to `BookService.upsertBook(...)` with the provided id.

Flow:
- controller checks that id is present
- service updates quantity, active, and inactive date
- if active is false, service stamps the current date into inactiveDate
- service issues a MongoDB `$set` update

## Technical Limitations
These are current implementation constraints, not business requirements.

- no dependency injection container is used
- no pagination or sorting is implemented
- no delete endpoint exists
- no OpenAPI spec is generated
- no authentication or authorization exists
- no graceful shutdown logic exists for the embedded server
- some methods create a new Mongo client per request rather than reusing a shared pool

## Summary
This codebase is a minimal REST and MongoDB integration example rather than a layered enterprise service. The structure is straightforward: Jersey controller, plain service class, plain model objects, and Docker-based deployment. The integration surface is mainly MongoDB plus the embedded HTTP server, and the project structure is intentionally small and easy to navigate.