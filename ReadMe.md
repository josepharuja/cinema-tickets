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
- Testing and Coverage
- Logging

## Overview
This project provides a robust ticket purchasing workflow with comprehensive validation, clear error messages, and unit/integration tests.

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
