# Member Management System

A beginner-friendly Spring Boot REST API for learning Java backend development. The project manages members with normal CRUD operations:

- Create a member
- Read all members
- Read one member by ID
- Update a member
- Delete a member

The architecture is intentionally simple:

```text
Postman
-> Controller
-> Service
-> Repository
-> JPA/Hibernate
-> PostgreSQL
-> response back to Postman
```

## Technologies Used

- Java 21
- Spring Boot 3.5.16
- Gradle with Gradle Wrapper
- Spring Web
- Spring Data JPA
- Hibernate
- PostgreSQL
- Bean Validation
- JUnit 5
- Mockito
- IntelliJ IDEA
- Postman

No Docker is used. The project does not create, modify, or configure your PostgreSQL server automatically.

## Project Structure

```text
src/main/java/com/example/membermanagement/
    MemberManagementApplication.java
    config/
        JpaConfig.java
    controller/
        MemberController.java
    dto/
        ApiErrorResponse.java
        MemberRequest.java
        MemberResponse.java
    entity/
        Member.java
        MemberStatus.java
    exception/
        DuplicateEmailException.java
        GlobalExceptionHandler.java
        MemberNotFoundException.java
    repository/
        MemberRepository.java
    service/
        MemberService.java

src/main/resources/
    application.properties

src/test/java/com/example/membermanagement/
    controller/
        MemberControllerTest.java
    service/
        MemberServiceTest.java

postman/
    member-management-system.postman_collection.json
```

## How The Layers Work

### Controller

`MemberController` receives HTTP requests from Postman or any API client.

It defines the API URLs:

- `POST /api/members`
- `GET /api/members`
- `GET /api/members/{id}`
- `PUT /api/members/{id}`
- `DELETE /api/members/{id}`

The controller does not contain business logic. It accepts request DTOs, calls the service, and returns HTTP responses.

### Service

`MemberService` contains the application logic.

It decides how to:

- Create a member
- Find members
- Update a member
- Delete a member
- Throw a clear exception when a member does not exist
- Reject duplicate email addresses

The service uses `@Transactional` because create, update, and delete operations should happen inside a database transaction.

### Repository

`MemberRepository` extends `JpaRepository<Member, Long>`.

Spring Data JPA automatically provides common database methods such as:

- `save`
- `findAll`
- `findById`
- `delete`

The project also adds:

- `existsByEmail`
- `findByEmail`

Spring Data JPA creates these queries from the method names.

### Entity

`Member` is the database-mapped Java class.

It maps to the `members` table and has these fields:

- `id`
- `name`
- `email`
- `status`
- `designation`
- `joinedDate`

`id` uses `@GeneratedValue(strategy = GenerationType.IDENTITY)`, which lets PostgreSQL generate the primary key value.

### DTO

DTO means Data Transfer Object.

This project uses DTOs so the controller does not expose the JPA entity directly.

- `MemberRequest` is used for create and update requests.
- `MemberResponse` is returned to the client.
- `ApiErrorResponse` is returned when something goes wrong.

This keeps the API contract separate from the database entity.

### Exception Handling

`GlobalExceptionHandler` uses `@RestControllerAdvice` to handle exceptions in one place.

Examples:

- Missing member returns HTTP `404 Not Found`.
- Invalid request data returns HTTP `400 Bad Request`.
- Duplicate email returns HTTP `400 Bad Request`.

## PostgreSQL Configuration

The application reads database settings from `src/main/resources/application.properties`.

```properties
spring.datasource.url=${DB_URL:jdbc:postgresql://localhost:5432/member_management}
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
```

The database name used by default is:

```text
member_management
```

You must create the database and configure credentials yourself.

Example SQL:

```sql
CREATE DATABASE member_management;
```

Do not put your PostgreSQL administrator password in source code.

## Hibernate Schema Setting

The project uses this development setting:

```properties
spring.jpa.hibernate.ddl-auto=${JPA_DDL_AUTO:update}
```

`update` means Hibernate will compare the `Member` entity with the database and try to create or update the table during application startup.

This is useful while learning. In real production projects, teams usually use migration tools instead of `ddl-auto=update`.

## Constructor Injection

This project uses constructor injection:

```java
public MemberController(MemberService memberService) {
    this.memberService = memberService;
}
```

Constructor injection is preferred because:

- Required dependencies are visible in the constructor.
- Fields can be `final`.
- Classes are easier to unit test.
- The object cannot be created without the dependencies it needs.

Field injection with `@Autowired` works, but it hides required dependencies inside the class.

## How To Run

### 1. Create the PostgreSQL database manually

Use pgAdmin or SQL:

```sql
CREATE DATABASE member_management;
```

### 2. Set environment variables

PowerShell example:

```powershell
$env:DB_USERNAME="your_postgres_username"
$env:DB_PASSWORD="your_postgres_password"
$env:DB_URL="jdbc:postgresql://localhost:5432/member_management"
```

Optional:

```powershell
$env:JPA_DDL_AUTO="update"
```

### 3. Run the application

Windows:

```powershell
.\gradlew bootRun
```

macOS or Linux:

```bash
./gradlew bootRun
```

The API starts at:

```text
http://localhost:8080
```

## IntelliJ IDEA

1. Open this folder in IntelliJ IDEA.
2. Let IntelliJ import the Gradle project.
3. Use Java 21 as the project SDK.
4. Add the environment variables `DB_USERNAME`, `DB_PASSWORD`, and optionally `DB_URL` to the run configuration.
5. Run `MemberManagementApplication`.

## API Endpoints

### Create Member

```http
POST /api/members
```

Request:

```json
{
  "name": "Asha Kumar",
  "email": "asha@example.com",
  "status": "ACTIVE",
  "designation": "Software Engineer",
  "joinedDate": "2026-08-01"
}
```

Response: HTTP `201 Created`

```json
{
  "id": 1,
  "name": "Asha Kumar",
  "email": "asha@example.com",
  "status": "ACTIVE",
  "designation": "Software Engineer",
  "joinedDate": "2026-08-01"
}
```

### Get All Members

```http
GET /api/members
```

Response: HTTP `200 OK`

```json
[
  {
    "id": 1,
    "name": "Asha Kumar",
    "email": "asha@example.com",
    "status": "ACTIVE",
    "designation": "Software Engineer",
    "joinedDate": "2026-08-01"
  }
]
```

### Get Member By ID

```http
GET /api/members/1
```

Response: HTTP `200 OK`

```json
{
  "id": 1,
  "name": "Asha Kumar",
  "email": "asha@example.com",
  "status": "ACTIVE",
  "designation": "Software Engineer",
  "joinedDate": "2026-08-01"
}
```

If the member does not exist:

Response: HTTP `404 Not Found`

```json
{
  "timestamp": "2026-08-17T15:00:00",
  "status": 404,
  "error": "Not Found",
  "message": "Member not found with id: 99",
  "path": "/api/members/99",
  "fieldErrors": null
}
```

### Update Member

```http
PUT /api/members/1
```

Request:

```json
{
  "name": "Asha Kumar",
  "email": "asha.kumar@example.com",
  "status": "ACTIVE",
  "designation": "Senior Software Engineer",
  "joinedDate": "2026-08-01"
}
```

Response: HTTP `200 OK`

```json
{
  "id": 1,
  "name": "Asha Kumar",
  "email": "asha.kumar@example.com",
  "status": "ACTIVE",
  "designation": "Senior Software Engineer",
  "joinedDate": "2026-08-01"
}
```

### Delete Member

```http
DELETE /api/members/1
```

Response: HTTP `204 No Content`

The response body is empty because the delete operation succeeded.

## Validation

`MemberRequest` validates incoming JSON.

Rules:

- `name` must not be blank.
- `email` must not be blank and must be valid.
- `status` must not be null.
- `designation` must not be blank.
- `joinedDate` must not be null.

Example invalid request:

```json
{
  "name": "",
  "email": "wrong-email",
  "status": null,
  "designation": "",
  "joinedDate": null
}
```

Response: HTTP `400 Bad Request`

```json
{
  "timestamp": "2026-08-17T15:00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/members",
  "fieldErrors": {
    "name": "Name is required",
    "email": "Email must be valid",
    "status": "Status is required",
    "designation": "Designation is required",
    "joinedDate": "Joined date is required"
  }
}
```

## HTTP Status Codes

| Operation | Status |
| --- | --- |
| Create member | `201 Created` |
| Get all members | `200 OK` |
| Get member by ID | `200 OK` |
| Update member | `200 OK` |
| Delete member | `204 No Content` |
| Validation error | `400 Bad Request` |
| Duplicate email | `400 Bad Request` |
| Member not found | `404 Not Found` |

## Testing With Postman

A Postman collection is available at:

```text
postman/member-management-system.postman_collection.json
```

Manual Postman steps:

1. Start the application with `.\gradlew bootRun`.
2. Open Postman.
3. Create a `POST` request to `http://localhost:8080/api/members`.
4. Select `Body`, then `raw`, then `JSON`.
5. Send the create JSON from this README.
6. Copy the returned `id`.
7. Send `GET http://localhost:8080/api/members`.
8. Send `GET http://localhost:8080/api/members/{id}`.
9. Send `PUT http://localhost:8080/api/members/{id}` with updated JSON.
10. Send `DELETE http://localhost:8080/api/members/{id}`.
11. Send `GET http://localhost:8080/api/members/{id}` again to confirm it now returns `404`.

## Verifying Changes In pgAdmin

1. Open pgAdmin.
2. Connect to your PostgreSQL server.
3. Open the `member_management` database.
4. Look for the `members` table.
5. Right-click the table and choose View/Edit Data.
6. After a `POST`, the row should appear.
7. After a `PUT`, the row values should change.
8. After a `DELETE`, the row should be gone.

You can also run:

```sql
SELECT * FROM members;
```

## Running Tests

Windows:

```powershell
.\gradlew test
```

Build everything:

```powershell
.\gradlew build
```

The tests do not require your PostgreSQL server because they focus on the service and controller layers with mocks.

## Important Annotations

`@SpringBootApplication` starts Spring Boot and enables component scanning.

`@Entity` tells JPA that `Member` maps to a database table.

`@Table(name = "members")` sets the table name.

`@Id` marks the primary key field.

`@GeneratedValue` tells JPA that the database generates the ID.

`@RestController` marks a class as a REST API controller.

`@RequestMapping("/api/members")` sets the base URL for all member endpoints.

`@GetMapping`, `@PostMapping`, `@PutMapping`, and `@DeleteMapping` map Java methods to HTTP methods.

`@Service` marks the service class as a Spring-managed business logic class.

`@Repository` marks the repository as a Spring-managed data access component.

`@Transactional` runs service methods inside a database transaction.

`@Valid` tells Spring to validate the request DTO.

`@NotBlank`, `@NotNull`, and `@Email` define validation rules.

`@RestControllerAdvice` allows global exception handling for controllers.

`@ExceptionHandler` maps specific Java exceptions to HTTP responses.

`@Configuration` marks a class as a Spring configuration class.

## Complete Request Flow

1. Postman sends JSON to `POST http://localhost:8080/api/members`.
2. `MemberController` receives the HTTP request.
3. `@Valid` checks the `MemberRequest` DTO.
4. If validation fails, `GlobalExceptionHandler` returns HTTP `400`.
5. If validation passes, the controller calls `MemberService`.
6. `MemberService` runs the business logic, such as checking duplicate emails.
7. The service calls `MemberRepository`.
8. `MemberRepository` uses Spring Data JPA.
9. JPA/Hibernate converts the `Member` object into SQL.
10. PostgreSQL stores or reads the row in the `members` table.
11. Hibernate converts the database row back into a Java object.
12. The service converts the entity into `MemberResponse`.
13. The controller returns the response JSON to Postman.

That is the full path:

```text
Postman
-> Controller
-> Service
-> Repository
-> JPA/Hibernate
-> PostgreSQL
-> response back to Postman
```
