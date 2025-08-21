# Cinema Tickets Booking System

A clean, well-tested solution for the DWP Senior Java Engineer coding exercise. It implements all required business rules for purchasing cinema tickets and integrates with payment and seat reservation services.

## Table of Contents
- Overview
- Architecture
- Business Rules
- Technical Features
- Getting Started
- Usage Example
- Project Structure
- Validation Rules (Summary)
- Error Codes
- Testing and Coverage
- Logging
- Submission Notes

## Overview
This project provides a robust ticket purchasing workflow with comprehensive validation, clear error messages, and unit/integration tests.

Note on duplication and sources of truth:
- This README intentionally summarizes core concepts to avoid duplicating detailed requirements that already exist in Requirement.md and UserStories.md.
- For the definitive set of error texts, see src/main/java/uk/gov/dwp/uc/pairtest/exception/ValidationErrorMessage.java (this README mirrors them for convenience).
- Business/validation rule summaries here are concise; refer to Requirement.md and UserStories.md for full narrative context and examples.

## Architecture
- TicketService: Public interface (unchanged as per constraints)
- TicketServiceImpl: Core orchestration and calculation logic
- TicketValidator: Validation of structural and business rules
- domain/TicketTypeRequest: Immutable request model with constructor validation
- exception/InvalidPurchaseException: Validation failure signalling
- exception/ValidationErrorMessage: Centralized, user-friendly error texts
- thirdparty/*: Provided external service interfaces + simple implementations

## Business Rules
### Ticket types and pricing
- Adult: £25, allocates a seat
- Child: £15, allocates a seat
- Infant: £0, no seat (sits on adult’s lap)

### Purchase constraints
- Maximum 25 tickets per purchase (any combination)
- No duplicate ticket types in a single request payload
- If Child or Infant tickets are present, at least one Adult ticket is required
- Account ID must be a positive number

## Technical Features
- Constructor-based dependency injection for services
- Functional validation with reusable predicates
- Immutable domain objects with clear encapsulation
- Aggregated error messages for business-rule failures; fail-fast on structural errors
- SLF4J logging (simple backend) with helpful context

## Getting Started
### Prerequisites
- Java 21
- Maven 3.9+

### Build
```bash
mvn clean compile
```

### Run tests
```bash
mvn test
```

### Code coverage (JaCoCo)
```bash
mvn test
# Open the HTML report:
open target/site/jacoco/index.html  # macOS
# or use your browser to open target/site/jacoco/index.html
```
Notes:
- The coverage configuration excludes thirdparty/** packages from metrics.

## Usage Example
```java
// Create service with dependencies
TicketService service = new TicketServiceImpl(
    paymentService,
    reservationService,
    new TicketValidator()
);

// Purchase tickets
TicketTypeRequest adult = new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 2);
TicketTypeRequest child = new TicketTypeRequest(TicketTypeRequest.Type.CHILD, 1);
TicketTypeRequest infant = new TicketTypeRequest(TicketTypeRequest.Type.INFANT, 1);

service.purchaseTickets(12345L, adult, child, infant);
// Result: £65 charged, 3 seats reserved
```

## Project Structure
```text
src/
├── main/java/uk/gov/dwp/uc/pairtest/
│   ├── TicketService.java                 # Main interface (unchanged)
│   ├── TicketServiceImpl.java             # Core implementation
│   ├── TicketValidator.java               # Validation logic
│   ├── domain/
│   │   └── TicketTypeRequest.java         # Immutable domain object
│   └── exception/
│       ├── InvalidPurchaseException.java  # Custom exception
│       └── ValidationErrorMessage.java    # Error message enum
└── test/java/uk/gov/dwp/uc/pairtest/
    ├── TicketServiceImplTest.java         # Service tests
    └── TicketValidatorTest.java           # Validator unit tests
```

## Validation Rules (Summary)
Structural (fail-fast):
- Account ID must be non-null and > 0
- Requests array must be non-null and non-empty
- Requests must not contain null elements

Business (aggregate errors):
- Total requested tickets must be > 0
- Total requested tickets must be ≤ 25
- Child/Infant require at least one Adult
- No duplicate ticket types in a single purchase

All error texts come from ValidationErrorMessage to keep messages consistent and user-friendly.

## Error Codes
The system uses the following error codes (from src/main/java/uk/gov/dwp/uc/pairtest/exception/ValidationErrorMessage.java):

- INVALID_ACCOUNT_ID: Account ID must be a positive number. Please provide a valid account ID greater than 0.
- NO_TICKET_REQUESTS: No ticket requests provided. Please specify at least one ticket type and quantity.
- NULL_TICKET_REQUEST: Invalid ticket request found. Please ensure all ticket requests are properly specified.
- NO_TICKETS_REQUESTED: No tickets requested in this purchase. Please specify a quantity greater than 0 for at least one ticket type.
- MAXIMUM_TICKETS_EXCEEDED: Maximum 25 tickets per purchase exceeded. Please reduce your total ticket count to 25 or fewer.
- ADULT_REQUIRED: At least one adult ticket required when purchasing child or infant tickets. Please add an adult ticket to your request.
- DUPLICATE_TICKET_TYPE: Duplicate ticket types found. Please specify each ticket type (Adult, Child, Infant) only once per purchase.
- INVALID_TICKET_TYPE: Ticket type cannot be null. Please specify ADULT, CHILD, or INFANT.
- NEGATIVE_TICKET_QUANTITY: Ticket quantity must be non-negative. Please specify 0 or more tickets.

Notes:
- Messages are user-friendly and explain how to resolve the issue.
- Error messages are centralized; update the enum to change them project-wide.

## Testing and Coverage
- JUnit 5 for unit tests, Mockito for service mocking
- 100% line coverage across production code (per current configuration)
- JaCoCo reports generated under target/site/jacoco
- thirdparty/** packages are excluded from coverage calculations

Run a focused test:
```bash
mvn -Dtest=uk.gov.dwp.uc.pairtest.TicketServiceImplTest test
```

## Logging
SLF4J with the simple backend is used.
- Default log level can be adjusted, for example:
```bash
mvn test -Dorg.slf4j.simpleLogger.defaultLogLevel=debug
```
- TicketServiceImpl logs processing steps, amounts, seats, and success/failure reasons.
- TicketValidator logs structural and business rule failures with clear context.

## Submission Notes
- Assumptions and constraints:
  - The public TicketService interface remains unchanged as per the exercise constraints.
  - The 25-ticket maximum applies to the total of all types (Adult, Child, Infant).
  - Infants do not allocate seats and are free but still require at least one Adult in the same purchase.
  - Duplicate ticket types in a single request are disallowed; use the quantity field on each type instead.
  - Pricing is fixed per requirements: Adult £25, Child £15, Infant £0.
- Validation behavior:
  - Structural errors (e.g., null/invalid accountId, null/empty request array, null elements) fail fast and short-circuit.
  - Business-rule violations (e.g., >25 tickets, missing adult, duplicate types, zero total) are aggregated so the user sees all applicable issues at once.
  - All error messages are centralized in ValidationErrorMessage; update the enum to change copy project-wide.
- Operational notes:
  - Idempotency: purchaseTickets is not idempotent; repeated calls may re-charge and re-reserve seats. Callers should ensure at-most-once semantics.
  - Thread-safety: TicketServiceImpl and TicketValidator are stateless and safe to use across threads; third-party services are assumed to be thread-safe.
  - Currency handling: prices are whole-pound integers as per the exercise; for real systems consider using minor units (pence) or a Money type to avoid rounding issues.
- Extensibility / future work:
  - Externalize pricing and limits (e.g., via configuration or a pricing catalog/service).
  - Add discounts/promotions, booking reference IDs, transaction correlation, and structured logging fields.
  - Introduce retry/backoff and circuit breakers for third-party calls; surface partial failure handling.
  - Add mutation testing (e.g., PIT), property-based tests, and contract tests for third-party adapters.
  - Internationalize error messages and make them locale-aware.
- Quick review checklist:
  - mvn test (should be green).
  - Open target/site/jacoco/index.html for coverage.
  - Skim TicketServiceImpl and TicketValidator for orchestration/validation logic.
  - Review ValidationErrorMessage for the definitive error copy.
