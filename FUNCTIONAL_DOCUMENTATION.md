# Functional Documentation - Book Store Hackathon

## Purpose
This application is a lightweight bookstore inventory API. It stores books in MongoDB, exposes REST endpoints for browsing and maintaining the catalog, and supports a small fixed set of book categories.

The functional scope is intentionally narrow:
- list books
- search a single book
- create a new book record
- update inventory and active status for an existing book
- verify the service is running

## Business Domain Summary
The business model is a book catalog managed by store staff or a back-office operator.

Each book record contains:
- identity data: `id`, `title`, `author`
- merchandising data: `categoryId`, `description`, `language`, `publisher`, `publisherDate`
- stock data: `quantity`, `active`, `inactiveDate`

Books are persisted in MongoDB database `bookstore`, collection `books`.

Category data is fixed and comes from a predefined catalog, not from user management:
- 1 - Fiction
- 2 - Non-Fiction
- 3 - Science
- 4 - Biography
- 5 - Children
- 6 - Programming

The same category list is also seeded into the `bookstore.categories` collection on startup.

## Actors
The code does not define authentication or user roles, so the API behaves as an open back-office service.

Typical business users are:
- Product Owner / Business Manager reviewing inventory behavior
- store operator creating and maintaining books
- integration client reading catalog data

## Application Entry Point
The service starts on `http://0.0.0.0:8080/api/`.

The API base path is `/api`, and all book endpoints are exposed below that root.

## Endpoints And Business Rules

### 1. Health Check
Method: `GET`
Path: `/api/books/health`

Purpose:
- confirms the application is up

Business behavior:
- always returns HTTP 200 when the application is running
- no payload is returned

### 2. List Books
Method: `GET`
Path: `/api/books`
Query parameter: `category` optional

Purpose:
- returns the current inventory list

Business rules:
- if `category` is not provided, all books are returned
- if `category` matches one of the fixed category names, only books in that category are returned
- if `category` does not match a known category name, the API returns the full book list instead of an error
- category matching is exact and case-sensitive because it uses the category name from the static catalog

Response behavior:
- HTTP 200 with a JSON array of book records

### 3. Retrieve One Book
Method: `GET`
Path: `/api/books/single`
Query parameters:
- `id` optional
- `name` optional
- `author` optional but not implemented

Purpose:
- supports lookup of one book by either identifier or title

Business rules:
- lookup by `name` searches for an exact title match
- lookup by `id` searches for the book identifier
- if both `name` and `id` are provided, the identifier lookup runs after the title lookup and becomes the final result
- if `author` is provided, the request fails because author filtering is explicitly not implemented yet

Response behavior:
- HTTP 200 with a single book object when a match is found
- HTTP 200 with `null` when no match is found

Important limitation:
- the current identifier comparison is implementation-sensitive, so id-based lookup is not fully reliable in the code as written

### 4. Create Book
Method: `POST`
Path: `/api/books`
Body: `CreateBookDTO`

Purpose:
- creates a new book record in MongoDB

Request fields:
- `title` required for the request to be accepted
- `author` optional
- `categoryId` optional, but when provided it must match one of the fixed category names
- `quantity` optional from the API contract perspective, defaulting to `0` when omitted
- `description` optional
- `language` optional
- `active` optional, defaulting to `true`
- `inactiveDate` optional
- `publisher` optional
- `publisherDate` optional

Business rules:
- the API only proceeds when `title` is present
- a new book id is generated automatically when one is not supplied by the caller
- `categoryId` is treated as a category name, not as a numeric id, despite its field name
- when a category name is provided, it is translated to the internal numeric category id
- invalid category names are not handled gracefully and will fail at runtime
- all provided values are persisted for the new record
- new books are stored as active unless the caller explicitly sends `active = false`

Response behavior:
- HTTP 201 with the created book object
- HTTP 404 when `title` is missing

### 5. Update Book
Method: `PUT`
Path: `/api/books`
Body: `UpdateBookDTO`

Purpose:
- updates inventory and publication state for an existing book record

Request fields:
- `id` required for the request to be accepted
- `quantity` optional from the API contract perspective, defaulting to `0` when omitted
- `active` optional, defaulting to `false` when omitted

Business rules:
- the API only proceeds when `id` is present
- only three fields are effectively handled during update: `quantity`, `active`, and `inactiveDate`
- when `active` is set to `false`, the service automatically sets `inactiveDate` to the current date and time
- when `active` is `true`, the request keeps the provided inactive date value, which is usually null
- title, author, category, description, language, publisher, and publisher date are not changed by update
- the update operation does not validate whether the record already exists before issuing the database update

Response behavior:
- HTTP 201 with the updated book object
- HTTP 404 when `id` is missing

## Data Rules

### Book identity
- each book has a MongoDB ObjectId stored as a string in the API model
- create generates a new object id when no id is provided

### Stock rules
- `quantity` is a simple integer and can be set directly
- the code does not enforce minimum or maximum stock values

### Active/inactive rules
- books are active by default in the model
- deactivating a book sets `inactiveDate` to the current timestamp during update
- there is no automatic reactivation audit trail beyond clearing or preserving the inactive date based on the request

### Category rules
- category options are fixed and must match the built-in catalog
- category selection uses the category name for input and the numeric category id for persistence
- only the six seeded categories are supported

## MongoDB Storage Rules
- database name: `bookstore`
- book collection: `books`
- seed collection: `categories`
- MongoDB connection URI used by the service: `mongodb://mongodb:27017`

The container setup mounts `mongo-init/01-init-bookstore.js`, which seeds the category catalog at database initialization time.

## Operational Assumptions
- the service is designed to run inside Docker Compose alongside MongoDB
- no authentication or authorization is implemented
- no pagination, sorting, or advanced filtering is implemented
- no delete operation exists
- no OpenAPI document is generated in the current codebase
- no central validation layer or problem-details error format is implemented

## Known Product Gaps In Current Implementation
These are not business requirements, but they matter for anyone consuming or extending the API:

- author search is advertised in the controller signature but is not implemented
- id lookup in the single-book endpoint is fragile because of the current Java string comparison logic
- invalid category names are not translated into a user-friendly validation error
- request bodies missing required fields return HTTP 404 instead of a validation error response
- update returns HTTP 201 Created even though it modifies an existing record
- the API does not confirm that an update matched a stored book before returning success

## Summary For Business Stakeholders
The current product is a minimal inventory service for managing books in a bookstore. It supports catalog browsing, record creation, and inventory updates with a fixed category list. The implementation is intentionally simple, but it currently lacks business-grade validation, rich search, deletion, authentication, and formal API documentation.