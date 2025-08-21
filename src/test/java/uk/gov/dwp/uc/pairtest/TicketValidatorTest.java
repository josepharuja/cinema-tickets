package uk.gov.dwp.uc.pairtest;

import org.junit.jupiter.api.Test;
import uk.gov.dwp.uc.pairtest.domain.TicketTypeRequest;
import uk.gov.dwp.uc.pairtest.exception.InvalidPurchaseException;
import uk.gov.dwp.uc.pairtest.exception.ValidationErrorMessage;

import static org.junit.jupiter.api.Assertions.*;

class TicketValidatorTest {

    private final TicketValidator validator = new TicketValidator();

    // Happy path
    @Test
    void validate_acceptsValidMixedTickets() {
        TicketTypeRequest adult = new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 2);
        TicketTypeRequest child = new TicketTypeRequest(TicketTypeRequest.Type.CHILD, 1);
        TicketTypeRequest infant = new TicketTypeRequest(TicketTypeRequest.Type.INFANT, 1);
        assertDoesNotThrow(() -> validator.validate(100L, adult, child, infant));
    }

    // Structural validations
    @Test
    void validate_rejectsNullAccountId() {
        TicketTypeRequest adult = new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 1);
        InvalidPurchaseException ex = assertThrows(InvalidPurchaseException.class,
                () -> validator.validate(null, adult));
        assertEquals(ValidationErrorMessage.INVALID_ACCOUNT_ID.getMessage(), ex.getMessage());
        assertEquals("INVALID_ACCOUNT_ID", ValidationErrorMessage.INVALID_ACCOUNT_ID.name());
    }

    @Test
    void validate_rejectsZeroOrNegativeAccountId() {
        TicketTypeRequest adult = new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 1);
        InvalidPurchaseException ex1 = assertThrows(InvalidPurchaseException.class,
                () -> validator.validate(0L, adult));
        assertEquals(ValidationErrorMessage.INVALID_ACCOUNT_ID.getMessage(), ex1.getMessage());
        assertEquals("INVALID_ACCOUNT_ID", ValidationErrorMessage.INVALID_ACCOUNT_ID.name());

        InvalidPurchaseException ex2 = assertThrows(InvalidPurchaseException.class,
                () -> validator.validate(-5L, adult));
        assertEquals(ValidationErrorMessage.INVALID_ACCOUNT_ID.getMessage(), ex2.getMessage());
        assertEquals("INVALID_ACCOUNT_ID", ValidationErrorMessage.INVALID_ACCOUNT_ID.name());
    }

    @Test
    void validate_rejectsNullTicketRequestsArray() {
        InvalidPurchaseException ex = assertThrows(InvalidPurchaseException.class,
                () -> validator.validate(1L, (TicketTypeRequest[]) null));
        assertEquals(ValidationErrorMessage.NO_TICKET_REQUESTS.getMessage(), ex.getMessage());
        assertEquals("NO_TICKET_REQUESTS", ValidationErrorMessage.NO_TICKET_REQUESTS.name());
    }

    @Test
    void validate_rejectsEmptyTicketRequestsArray() {
        InvalidPurchaseException ex = assertThrows(InvalidPurchaseException.class,
                () -> validator.validate(1L));
        assertEquals(ValidationErrorMessage.NO_TICKET_REQUESTS.getMessage(), ex.getMessage());
        assertEquals("NO_TICKET_REQUESTS", ValidationErrorMessage.NO_TICKET_REQUESTS.name());
    }

    @Test
    void validate_rejectsNullElementInRequests() {
        TicketTypeRequest adult = new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 1);
        InvalidPurchaseException ex = assertThrows(InvalidPurchaseException.class,
                () -> validator.validate(1L, adult, null));
        assertEquals(ValidationErrorMessage.NULL_TICKET_REQUEST.getMessage(), ex.getMessage());
        assertEquals("NULL_TICKET_REQUEST", ValidationErrorMessage.NULL_TICKET_REQUEST.name());
    }

    // Business rule validations
    @Test
    void validate_rejectsWhenTotalTicketsIsZero() {
        TicketTypeRequest adult = new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 0);
        TicketTypeRequest child = new TicketTypeRequest(TicketTypeRequest.Type.CHILD, 0);
        TicketTypeRequest infant = new TicketTypeRequest(TicketTypeRequest.Type.INFANT, 0);
        InvalidPurchaseException ex = assertThrows(InvalidPurchaseException.class,
                () -> validator.validate(10L, adult, child, infant));
        assertEquals(ValidationErrorMessage.NO_TICKETS_REQUESTED.getMessage(), ex.getMessage());
        assertEquals("NO_TICKETS_REQUESTED", ValidationErrorMessage.NO_TICKETS_REQUESTED.name());
    }

    @Test
    void validate_rejectsMoreThan25Tickets() {
        TicketTypeRequest manyAdults = new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 26);
        InvalidPurchaseException ex = assertThrows(InvalidPurchaseException.class,
                () -> validator.validate(1L, manyAdults));
        assertEquals(ValidationErrorMessage.MAXIMUM_TICKETS_EXCEEDED.getMessage(), ex.getMessage());
        assertEquals("MAXIMUM_TICKETS_EXCEEDED", ValidationErrorMessage.MAXIMUM_TICKETS_EXCEEDED.name());
    }

    @Test
    void validate_rejectsChildWithoutAdult() {
        TicketTypeRequest child = new TicketTypeRequest(TicketTypeRequest.Type.CHILD, 2);
        InvalidPurchaseException ex = assertThrows(InvalidPurchaseException.class,
                () -> validator.validate(2L, child));
        assertEquals(ValidationErrorMessage.ADULT_REQUIRED.getMessage(), ex.getMessage());
        assertEquals("ADULT_REQUIRED", ValidationErrorMessage.ADULT_REQUIRED.name());
    }

    @Test
    void validate_rejectsInfantWithoutAdult() {
        TicketTypeRequest infant = new TicketTypeRequest(TicketTypeRequest.Type.INFANT, 1);
        InvalidPurchaseException ex = assertThrows(InvalidPurchaseException.class,
                () -> validator.validate(2L, infant));
        assertEquals(ValidationErrorMessage.ADULT_REQUIRED.getMessage(), ex.getMessage());
        assertEquals("ADULT_REQUIRED", ValidationErrorMessage.ADULT_REQUIRED.name());
    }

    @Test
    void validate_rejectsDuplicateTicketTypes() {
        TicketTypeRequest child1 = new TicketTypeRequest(TicketTypeRequest.Type.CHILD, 1);
        TicketTypeRequest child2 = new TicketTypeRequest(TicketTypeRequest.Type.CHILD, 1);
        InvalidPurchaseException ex = assertThrows(InvalidPurchaseException.class,
                () -> validator.validate(1L, child1, child2));
        String msg = ex.getMessage();
        assertTrue(msg.contains(ValidationErrorMessage.DUPLICATE_TICKET_TYPE.getMessage()));
        assertTrue(msg.contains(ValidationErrorMessage.ADULT_REQUIRED.getMessage()));
        assertEquals("DUPLICATE_TICKET_TYPE", ValidationErrorMessage.DUPLICATE_TICKET_TYPE.name());
        assertEquals("ADULT_REQUIRED", ValidationErrorMessage.ADULT_REQUIRED.name());
    }

    @Test
    void validate_aggregatesMultipleBusinessRuleFailures() {
        // >25 tickets and no adult present
        TicketTypeRequest child = new TicketTypeRequest(TicketTypeRequest.Type.CHILD, 26);
        InvalidPurchaseException ex = assertThrows(InvalidPurchaseException.class,
                () -> validator.validate(1L, child));
        String message = ex.getMessage();
        assertTrue(message.contains(ValidationErrorMessage.MAXIMUM_TICKETS_EXCEEDED.getMessage()));
        assertTrue(message.contains(ValidationErrorMessage.ADULT_REQUIRED.getMessage()));
        assertEquals("MAXIMUM_TICKETS_EXCEEDED", ValidationErrorMessage.MAXIMUM_TICKETS_EXCEEDED.name());
        assertEquals("ADULT_REQUIRED", ValidationErrorMessage.ADULT_REQUIRED.name());
    }

    @Test
    void validate_shortCircuitsOnStructuralErrorsOnly() {
        // Invalid accountId but otherwise business-rule-violating payload should return only accountId error
        TicketTypeRequest child = new TicketTypeRequest(TicketTypeRequest.Type.CHILD, 26);
        InvalidPurchaseException ex = assertThrows(InvalidPurchaseException.class,
                () -> validator.validate(0L, child));
        String message = ex.getMessage();
        assertTrue(message.contains(ValidationErrorMessage.INVALID_ACCOUNT_ID.getMessage()));
        assertFalse(message.contains(ValidationErrorMessage.MAXIMUM_TICKETS_EXCEEDED.getMessage()));
        assertFalse(message.contains(ValidationErrorMessage.ADULT_REQUIRED.getMessage()));
        assertEquals("INVALID_ACCOUNT_ID", ValidationErrorMessage.INVALID_ACCOUNT_ID.name());
    }
}
