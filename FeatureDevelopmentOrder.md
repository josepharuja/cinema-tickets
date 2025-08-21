# 📋 Feature Development & TDD Order — Updated for User Stories & Duplicates

This file maps out each feature by user story, including the recommended order for test-first (TDD) implementation.
Each increment matches the acceptance criteria described in your requirements, including duplicate type restriction.

---

| Feature Name                  | User Story #   | Acceptance Criteria Summary                                                                         | Suggested TDD Order |
|-------------------------------|----------------|-----------------------------------------------------------------------------------------------------|---------------------|
| Ticket Purchase Flow          | 1              | Accept multiple ticket types (**no duplicates per type**); up to **25** tickets; reject >25 tickets | 1                   |
| Duplicate Type Validation     | 1, 8           | Reject purchase containing duplicate ticket types                                                   | 2                   |
| Adult Ticket Requirement      | 2, 8           | Child/Infant cannot be booked without at least one adult ticket                                     | 3                   |
| Infant Exclusion              | 3, 6           | Infant tickets cost £0; no seat allocation for infants                                              | 4                   |
| Ticket Pricing Logic          | 4              | Calculate price: Adult £25, Child £15, Infant £0                                                    | 5                   |
| Payment Processing            | 5              | Use TicketPaymentService to process total price; reject invalid account ID                          | 6                   |
| Seat Reservation              | 6              | Only Adult/Child tickets result in seat reservation; use SeatReservationService                     | 7                   |
| System/Design Constraints     | 7              | Enforce immutability; don’t modify forbidden interfaces/packages                                    | Throughout          |
| Validation & Rejection Rules  | 8              | Reject invalid requests: negative quantity, only infants/children, duplicate types, nulls, etc.     | After core features |
| Automated Validation & Testing| 9 (Technical)  | JUnit/Mockito tests for all valid/invalid scenarios, including duplicates                           | With every feature  |
| Non-Functional Requirements   | NF             | Logging, error messaging,                                                                           | Finalization        |

---

## 🏁 Recommended Development Steps (TDD-Driven)

1. **Ticket Purchase Flow**
    - Tests: Accept multiple ticket types, max 25 tickets, reject over 25, **no duplicate types**
    - Feature: Core ticket purchase logic

2. **Duplicate Type Validation**
    - Tests: Fail when the same ticket type is requested more than once
    - Feature: Validation rule for duplicates

3. **Adult Ticket Requirement**
    - Tests: Reject purchases of children/infants without an adult
    - Feature: Validation rule for adult presence

4. **Infant Exclusion**
    - Tests: Infant pricing, seat allocation
    - Feature: Pricing/seating logic for infants

5. **Ticket Pricing Logic**
    - Tests: Total for mixed tickets and correct per-type prices
    - Feature: Price calculation

6. **Payment Processing**
    - Tests: Payment service called correctly, an invalid account rejected
    - Feature: Payment orchestration

7. **Seat Reservation**
    - Tests: Seat service called with the correct seat count (adults/children only)
    - Feature: Reservation logic

8. **Design Constraints & Edge Cases**
    - Continuously: Check immutability, package restrictions, validate nulls/negatives/duplicates

9. **Automated Testing for All Features**
    - Write JUnit/Mockito tests as each feature is completed



---

## 🗂️ User Story to Test/Feature Mapping

| Area                 | Primary Tests                          | Implementation Focus             |
|----------------------|----------------------------------------|----------------------------------|
| Purchase Flow        | TicketServiceImplTest                  | TicketServiceImpl.purchaseTickets|
| Validation Rules     | TicketValidatorTest                    | TicketValidator.validate         |
| Pricing              | TicketServiceImplTest                  | TicketServiceImpl (pricing)      |
| Payment              | TicketServiceImplTest                  | TicketServiceImpl (payment)      |
| Seat Reservation     | TicketServiceImplTest                  | TicketServiceImpl (seats)        |
| Edge Cases/Duplicates| TicketServiceImplTest, TicketValidatorTest | Validator + Service          |

---

This mapping reflects the explicit requirements—including no duplicate ticket types—and the recommended TDD development order.
