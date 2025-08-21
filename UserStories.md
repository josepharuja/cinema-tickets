# User Stories

## 1. Ticket Purchasing
**As a customer**  
I want to declare how many tickets of each type I wish to purchase  
So that I can book cinema tickets in a single transaction.

**Acceptance Criteria:**
- The system must accept multiple ticket types (Adult, Child, Infant) in one purchase.
- There must be no more than one ticket request per type in a purchase (no duplicates).
- The system must allow up to a maximum of **25 tickets per purchase**.
- If more than 25 tickets are requested, the purchase is rejected.

---

## 2. Adult Ticket Requirement
**As a parent/guardian**  
I want to ensure that every booking with children or infants includes at least one adult ticket  
So that children/infants are not booked without supervision.

**Acceptance Criteria:**
- If **no adult tickets** are included in a request containing Children or Infants, the purchase is rejected.

---

## 3. Infant Tickets
**As a customer**  
I want to include infants in my ticket request without additional payment or seat reservation  
So that I am not charged for infants and they can sit on an adult’s lap.

**Acceptance Criteria:**
- Infant tickets cost **£0**.
- No seat is allocated for each infant.

---

## 4. Ticket Pricing
**As a customer**  
I want each ticket type to have a clearly defined price  
So that I know how much my purchase will cost.

**Acceptance Criteria:**
- Adult ticket = **£25**.
- Child ticket = **£15**.
- Infant ticket = **£0**.

---

## 5. Payment Processing
**As the ticketing system**  
I want to process payments using the external `TicketPaymentService`  
So that customers are charged the correct amount securely.

**Acceptance Criteria:**
- The correct total price must be calculated before calling the payment service.
- The system must use the provided `TicketPaymentService` to complete the payment.
- If account ID ≤ 0, the request is rejected.

---

## 6. Seat Reservation
**As the cinema operator**  
I want each valid ticket purchase to automatically reserve seats  
So that the correct number of seats is allocated.

**Acceptance Criteria:**
- Seats are reserved for **Adult and Child tickets only**.
- `SeatReservationService` is called with the correct seat count.

---

## 7. System Constraints
**As the development team**  
I want to protect the integrity of the system design  
So that we remain compliant with the given constraints.

**Acceptance Criteria:**
- `TicketService` interface must not be modified.
- Code in `thirdparty.*` packages must not be changed.
- `TicketTypeRequest` must be **immutable**.

---

## 8. Validation & Rejections
**As the ticket service**  
I want to reject invalid requests  
So that customers cannot place bookings that violate the rules.

**Acceptance Criteria:**
- More than 25 tickets = reject request.
- Request with only Infants or only Children = reject request.
- Account ID ≤ 0 = reject request.
- Negative ticket quantities = reject request.
- Request containing duplicate ticket types = reject request.
- Null or empty requests, or null elements in requests = reject request.

---

## 9. Testing & Quality (Technical Story)
**As an engineer**  
I want to have unit tests in place  
So that I can validate business rules, calculations, and integrations automatically.

**Acceptance Criteria:**
- JUnit tests must cover all valid and invalid scenarios, including duplicate type detection.
- External services (`TicketPaymentService` and `SeatReservationService`) must be mocked in tests.
- Edge case scenarios (e.g., 25 ticket max, account validation, duplicate type) must also be tested.
