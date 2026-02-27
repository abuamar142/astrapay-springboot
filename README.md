# Simple Notes Application - Spring Boot

REST API untuk manajemen catatan (notes) menggunakan Spring Boot, mengikuti konvensi Astrapay.

## Deskripsi Project

Aplikasi Simple Notes adalah REST API yang menyediakan operasi CRUD (Create, Read, Update, Delete) untuk mengelola catatan dengan fitur pagination, search, dan sorting. Aplikasi ini menggunakan in-memory storage dan mengimplementasikan clean architecture dengan separation of concerns yang jelas.

## Tech Stack

- **Java 11**
- **Spring Boot 2.7.18**
- **Spring Web** - RESTful API
- **Spring Validation** - Bean Validation (JSR-380)
- **Lombok** - Reduce boilerplate code
- **In-Memory Storage** - CopyOnWriteArrayList (thread-safe)
- **JUnit 5** - Unit testing
- **Mockito** - Mocking framework
- **Maven** - Build tool

## Project Structure

```
com.astrapay
├── AstrapayBaseExternal.java          # Main application
├── configuration
│   └── mapper
│       └── NoteMapper.java            # Entity <-> DTO mapper
├── controller
│   ├── NoteController.java            # REST endpoints
│   └── advice
│       └── ExampleAdvice.java         # Global exception handler
├── dto
│   ├── request
│   │   ├── CreateNoteRequestDto.java
│   │   ├── UpdateNoteRequestDto.java
│   │   └── NotePaginationRequestDto.java
│   └── response
│       ├── NoteResponseDto.java
│       ├── BaseResponseDto.java
│       └── PageResponseDto.java
├── entity
│   └── Note.java                      # Note entity
├── exception
│   └── NoteNotFoundException.java     # Custom exception
├── repository
│   ├── NoteRepository.java            # Repository interface
│   └── InMemoryNoteRepository.java    # In-memory implementation
└── service
    └── NoteService.java               # Business logic
```

## How to Run

### Prerequisites
- Java 11 or higher
- Maven 3.6+

### Running the Application

1. **Clone the repository**
```bash
git clone <repository-url>
cd astrapay-springboot
```

2. **Build the project**
```bash
mvn clean install
```

3. **Run the application**
```bash
mvn spring-boot:run
```

4. **Access the API**
- Base URL: `http://localhost:8080`
- API Endpoints: `http://localhost:8080/notes`

### Running Tests

```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=NoteServiceTest
```

## API Endpoints

### Base Response Format

Semua response menggunakan format standar:

```json
{
  "success": true,
  "message": "Success message",
  "data": { /* response data */ },
  "requestId": "uuid"
}
```

### 1. Create Note

**POST** `/notes`

**Request Body:**
```json
{
  "title": "Meeting Notes",
  "content": "Discuss project requirements and timeline"
}
```

**Response:** `201 Created`
```json
{
  "success": true,
  "message": "Successfully created note",
  "data": {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "title": "Meeting Notes",
    "content": "Discuss project requirements and timeline",
    "createdAt": "2026-02-27T10:30:00",
    "updatedAt": null
  },
  "requestId": "7c9e6679-7425-40de-944b-e07fc1f90ae7"
}
```

**Validation:**
- `title`: Required, min 3 chars, max 100 chars
- `content`: Required, min 1 char

### 2. Get All Notes (with Pagination)

**GET** `/notes?page={page}&size={size}&search={keyword}&sortBy={field}&sortDirection={asc|desc}`

**Query Parameters:**
- `page` (optional, default: 0) - Page number
- `size` (optional, default: 10) - Items per page
- `search` (optional) - Search keyword (title or content)
- `sortBy` (optional, default: createdAt) - Sort field: `createdAt` or `updatedAt`
- `sortDirection` (optional, default: desc) - Sort direction: `asc` or `desc`

**Example:**
```
GET /notes?page=0&size=5&search=meeting&sortBy=createdAt&sortDirection=desc
```

**Response:** `200 OK`
```json
{
  "success": true,
  "message": "Successfully retrieved notes",
  "data": {
    "content": [
      {
        "id": "550e8400-e29b-41d4-a716-446655440000",
        "title": "Meeting Notes",
        "content": "Discuss project requirements",
        "createdAt": "2026-02-27T10:30:00",
        "updatedAt": null
      }
    ],
    "page": 0,
    "size": 5,
    "totalElements": 1,
    "totalPages": 1
  },
  "requestId": "7c9e6679-7425-40de-944b-e07fc1f90ae7"
}
```

### 3. Get Note by ID

**GET** `/notes/{id}`

**Response:** `200 OK`
```json
{
  "success": true,
  "message": "Successfully retrieved note",
  "data": {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "title": "Meeting Notes",
    "content": "Discuss project requirements and timeline",
    "createdAt": "2026-02-27T10:30:00",
    "updatedAt": null
  },
  "requestId": "7c9e6679-7425-40de-944b-e07fc1f90ae7"
}
```

**Error Response:** `404 Not Found`
```json
{
  "success": false,
  "message": "Note with ID 550e8400-e29b-41d4-a716-446655440000 not found",
  "data": null,
  "requestId": "7c9e6679-7425-40de-944b-e07fc1f90ae7"
}
```

### 4. Update Note

**PUT** `/notes/{id}`

**Request Body:**
```json
{
  "title": "Updated Meeting Notes",
  "content": "Updated content with new information"
}
```

**Response:** `200 OK`
```json
{
  "success": true,
  "message": "Successfully updated note",
  "data": {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "title": "Updated Meeting Notes",
    "content": "Updated content with new information",
    "createdAt": "2026-02-27T10:30:00",
    "updatedAt": "2026-02-27T11:45:00"
  },
  "requestId": "7c9e6679-7425-40de-944b-e07fc1f90ae7"
}
```

### 5. Delete Note (Soft Delete)

**DELETE** `/notes/{id}`

**Response:** `200 OK`
```json
{
  "success": true,
  "message": "Successfully deleted note",
  "data": null,
  "requestId": "7c9e6679-7425-40de-944b-e07fc1f90ae7"
}
```

## Error Handling

### Validation Error (400 Bad Request)

```json
{
  "success": false,
  "message": "Validation failed",
  "data": {
    "title": "Title tidak boleh kosong",
    "content": "Content tidak boleh kosong"
  },
  "requestId": "7c9e6679-7425-40de-944b-e07fc1f90ae7"
}
```

### Not Found Error (404 Not Found)

```json
{
  "success": false,
  "message": "Note with ID xxx not found",
  "data": null,
  "requestId": "7c9e6679-7425-40de-944b-e07fc1f90ae7"
}
```

## Architecture & Design Patterns

### Clean Architecture
- **Controller Layer**: Handle HTTP requests/responses
- **Service Layer**: Business logic
- **Repository Layer**: Data access abstraction
- **DTO Layer**: Data transfer objects for API contracts

### Design Patterns Used
- **Repository Pattern**: Abstract data access
- **DTO Pattern**: Separation of API contract and domain model
- **Mapper Pattern**: Entity to DTO conversion
- **Builder Pattern**: Object construction (Lombok @Builder)
- **Singleton Pattern**: Spring beans

## Conventions & Guidelines

Project ini mengikuti **Astrapay Coding Conventions**. Untuk detail lengkap mengenai:
- Package structure
- Naming conventions
- Configuration management
- Exception handling
- DTO patterns
- Service patterns
- Repository patterns

Silakan lihat [Astrapay Guidelines](./docs/Astrapay%20Guidelines.md) di bawah.

---
