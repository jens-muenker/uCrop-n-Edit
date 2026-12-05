# OpenAPI Documentation (Backend)

DOC-06 and DOC-07 apply to every REST endpoint in a Spring Boot module (default: `Backend/` or as defined by the project profile).

## Required per endpoint (DOC-06)

Every controller endpoint **MUST** have:

1. `@Operation` with `summary` and `description` (in English, why/context in the description)
2. `@ApiResponses` with **all** relevant status codes (at least success + typical errors)

```kotlin
@Operation(
    summary = "Create user",
    description = "Creates a new user. The password setup email is " +
        "sent asynchronously to keep the response time stable."
)
@ApiResponses(
    OpenApiResponse(
        responseCode = "201",
        description = "User created",
        content = [Content(schema = Schema(implementation = ApiResponse::class))]
    ),
    OpenApiResponse(
        responseCode = "400",
        description = "Invalid input",
        content = [Content(
            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
            schema = Schema(implementation = ProblemDetails::class)
        )]
    ),
    OpenApiResponse(
        responseCode = "409",
        description = "Email already registered",
        content = [Content(
            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
            schema = Schema(implementation = ProblemDetails::class)
        )]
    )
)
@PostMapping
fun createUser(@Valid @RequestBody userDto: UserCreateDTO): ResponseEntity<ApiResponse<UserBasicDTO>> { }
```

## operationId (DOC-07)

**MUST:** globally unique, stable, **no** numeric suffixes (`create1`, `getById3`).

- `OpenApiOperationIdBuilder` + `OperationCustomizer` in `OpenApiConfig` qualifies generic method names
- Descriptive Kotlin method names (`createFAQ`) or `@Operation(operationId = "uniqueName")`
- After API changes: regenerate the OpenAPI client scripts; check in the PR that the client contains no `create\d+` methods

## DTOs

**SHOULD:** `@Schema(description = "...")` on request/response DTO fields that are not self-explanatory.

## Review

Missing `@Operation`/`@ApiResponses` on new or changed endpoints = **Critical** (DOC-06).

API design details: `spring-boot-code-style` skill (`references/api-design.md`).
