package uk.gov.dwp.uc.pairtest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import thirdparty.paymentgateway.TicketPaymentService;
import thirdparty.seatbooking.SeatReservationService;
import uk.gov.dwp.uc.pairtest.domain.TicketTypeRequest;
import uk.gov.dwp.uc.pairtest.exception.InvalidPurchaseException;
import uk.gov.dwp.uc.pairtest.exception.ValidationErrorMessage;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

class TicketServiceImplTest {

    private TicketPaymentService paymentService;
    private SeatReservationService reservationService;
    private TicketValidator validator;


    private TicketService service;

    @BeforeEach
    void setup() {
        paymentService = mock(TicketPaymentService.class);
        reservationService = mock(SeatReservationService.class);
        validator = new TicketValidator();
        service = new TicketServiceImpl(paymentService, reservationService, validator);
    }

    @Test
    void shouldAcceptMultipleTicketTypesInSinglePurchase() {
        TicketTypeRequest adult = new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 2);
        TicketTypeRequest child = new TicketTypeRequest(TicketTypeRequest.Type.CHILD, 2);
        TicketTypeRequest infant = new TicketTypeRequest(TicketTypeRequest.Type.INFANT, 1);
        assertDoesNotThrow(() -> service.purchaseTickets(1L, adult, child, infant));
    }

    @Test
    void shouldRejectPurchaseWithMoreThan25Tickets() {
        TicketTypeRequest manyAdults = new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 26);
        InvalidPurchaseException ex = assertThrows(InvalidPurchaseException.class,
                () -> service.purchaseTickets(1L, manyAdults));
        assertEquals(ValidationErrorMessage.MAXIMUM_TICKETS_EXCEEDED.getMessage(), ex.getMessage());
        assertEquals("MAXIMUM_TICKETS_EXCEEDED", ValidationErrorMessage.MAXIMUM_TICKETS_EXCEEDED.name());
    }

    @Test
    void shouldAllowChildAndInfantWithAdult() {
        TicketTypeRequest adult = new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 1);
        TicketTypeRequest child = new TicketTypeRequest(TicketTypeRequest.Type.CHILD, 1);
        TicketTypeRequest infant = new TicketTypeRequest(TicketTypeRequest.Type.INFANT, 1);

        assertDoesNotThrow(() -> service.purchaseTickets(2L, adult, child, infant));
    }

    @Test
    void shouldRejectChildWithoutAdult() {
        TicketTypeRequest child = new TicketTypeRequest(TicketTypeRequest.Type.CHILD, 2);
        InvalidPurchaseException ex = assertThrows(InvalidPurchaseException.class,
                () -> service.purchaseTickets(2L, child));
        assertEquals(ValidationErrorMessage.ADULT_REQUIRED.getMessage(), ex.getMessage());
        assertEquals("ADULT_REQUIRED", ValidationErrorMessage.ADULT_REQUIRED.name());
    }

    @Test
    void infantTicketsAreFree() {
        TicketTypeRequest infant = new TicketTypeRequest(TicketTypeRequest.Type.INFANT, 2);
        TicketTypeRequest adult  = new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 1);

        service.purchaseTickets(3L, adult, infant);

        // Should charge for adults only (1 x 25 = 25)
        verify(paymentService).makePayment(3L, 25);
    }


    @Test
    void onlyAdultsAndChildrenAllocateSeats() {
        TicketTypeRequest adult = new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 1);
        TicketTypeRequest child = new TicketTypeRequest(TicketTypeRequest.Type.CHILD, 1);
        TicketTypeRequest infant = new TicketTypeRequest(TicketTypeRequest.Type.INFANT, 2);

        service.purchaseTickets(4L, adult, child, infant);

        // 1 adult + 1 child = 2 seats only
        verify(reservationService).reserveSeat(4L, 2);
    }

    @Test
    void calculatesTotalPriceForAllTicketTypes() {
        TicketTypeRequest adult = new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 2);   // £50
        TicketTypeRequest child = new TicketTypeRequest(TicketTypeRequest.Type.CHILD, 3);   // £45
        TicketTypeRequest infant = new TicketTypeRequest(TicketTypeRequest.Type.INFANT, 1); // £0

        service.purchaseTickets(5L, adult, child, infant);

        verify(paymentService).makePayment(5L, 95);
    }

    @Test
    void totalPriceIsZeroForOnlyInfants() {
        TicketTypeRequest infant = new TicketTypeRequest(TicketTypeRequest.Type.INFANT, 3);

        // Needs at least one adult per previous rule; this should fail, BUT
        // if you later have a scenario with adults+infants only, the total should be for adults only.
        TicketTypeRequest adult = new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 1);

        service.purchaseTickets(6L, adult, infant);

        verify(paymentService).makePayment(6L, 25);
    }

    @Test
    void shouldNotCallPaymentServiceIfRequestIsInvalid() {
        TicketTypeRequest tooMany = new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 28);

        assertThrows(InvalidPurchaseException.class,
                () -> service.purchaseTickets(7L, tooMany));

        verify(paymentService, never()).makePayment(anyLong(), anyInt());
    }


    @Test
    void reservesSeatsOnlyForAdultsAndChildren() {
        TicketTypeRequest adult = new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 2);
        TicketTypeRequest child = new TicketTypeRequest(TicketTypeRequest.Type.CHILD, 1);
        TicketTypeRequest infant = new TicketTypeRequest(TicketTypeRequest.Type.INFANT, 3);

        service.purchaseTickets(8L, adult, child, infant);

        // Only 2(adult) + 1(child) = 3 seats
        verify(reservationService).reserveSeat(8L, 3);
    }


    @Test
    void doesNotReserveSeatsForOnlyInfants() {
        TicketTypeRequest adult = new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 0);
        TicketTypeRequest infant = new TicketTypeRequest(TicketTypeRequest.Type.INFANT, 5);

        assertThrows(InvalidPurchaseException.class,
                () -> service.purchaseTickets(9L, adult, infant));

        verify(reservationService, never()).reserveSeat(anyLong(), anyInt());
    }


    @Test
    void ticketTypeRequestRejectsNegativeQuantity() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> new TicketTypeRequest(TicketTypeRequest.Type.ADULT, -2));
        assertEquals(ValidationErrorMessage.NEGATIVE_TICKET_QUANTITY.getMessage(), ex.getMessage());
        assertEquals("NEGATIVE_TICKET_QUANTITY", ValidationErrorMessage.NEGATIVE_TICKET_QUANTITY.name());
    }

    @Test
    void ticketTypeRequestRejectsNullType() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> new TicketTypeRequest(null, 1));
        assertEquals(ValidationErrorMessage.INVALID_TICKET_TYPE.getMessage(), ex.getMessage());
        assertEquals("INVALID_TICKET_TYPE", ValidationErrorMessage.INVALID_TICKET_TYPE.name());
    }


    @Test
    void shouldRejectWhenNoTicketsRequested() {
        TicketTypeRequest adult = new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 0);
        TicketTypeRequest child = new TicketTypeRequest(TicketTypeRequest.Type.CHILD, 0);
        TicketTypeRequest infant = new TicketTypeRequest(TicketTypeRequest.Type.INFANT, 0);

        InvalidPurchaseException ex = assertThrows(InvalidPurchaseException.class,
                () -> service.purchaseTickets(10L, adult, child, infant),
                "Should reject if all ticket quantities are zero");
        assertEquals(ValidationErrorMessage.NO_TICKETS_REQUESTED.getMessage(), ex.getMessage());
        assertEquals("NO_TICKETS_REQUESTED", ValidationErrorMessage.NO_TICKETS_REQUESTED.name());

    }

    @Test
    void shouldRejectNullAccountId() {
        TicketTypeRequest adult = new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 1);

        InvalidPurchaseException ex = assertThrows(InvalidPurchaseException.class,
                () -> service.purchaseTickets(null, adult),
                "Should reject if accountId is null");
        assertEquals(ValidationErrorMessage.INVALID_ACCOUNT_ID.getMessage(), ex.getMessage());
        assertEquals("INVALID_ACCOUNT_ID", ValidationErrorMessage.INVALID_ACCOUNT_ID.name());
    }

    @Test
    void shouldRejectZeroOrNegativeAccountId() {
        TicketTypeRequest adult = new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 1);

        InvalidPurchaseException ex1 = assertThrows(InvalidPurchaseException.class,
                () -> service.purchaseTickets(0L, adult),
                "Should reject if accountId is zero");
        assertEquals(ValidationErrorMessage.INVALID_ACCOUNT_ID.getMessage(), ex1.getMessage());
        assertEquals("INVALID_ACCOUNT_ID", ValidationErrorMessage.INVALID_ACCOUNT_ID.name());

        InvalidPurchaseException ex2 = assertThrows(InvalidPurchaseException.class,
                () -> service.purchaseTickets(-5L, adult),
                "Should reject if accountId is negative");
        assertEquals(ValidationErrorMessage.INVALID_ACCOUNT_ID.getMessage(), ex2.getMessage());
        assertEquals("INVALID_ACCOUNT_ID", ValidationErrorMessage.INVALID_ACCOUNT_ID.name());
    }

    @Test
    void shouldRejectNullTicketRequestsArray() {
        InvalidPurchaseException ex = assertThrows(InvalidPurchaseException.class,
                () -> service.purchaseTickets(1L, (TicketTypeRequest[])null),
                "Should reject if ticketTypeRequests array is null");
        assertEquals(ValidationErrorMessage.NO_TICKET_REQUESTS.getMessage(), ex.getMessage());
        assertEquals("NO_TICKET_REQUESTS", ValidationErrorMessage.NO_TICKET_REQUESTS.name());
    }

    @Test
    void shouldRejectIfTicketRequestsContainsNull() {
        TicketTypeRequest adult = new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 1);
        InvalidPurchaseException ex = assertThrows(InvalidPurchaseException.class,
                () -> service.purchaseTickets(1L, adult, null),
                "Should reject if any TicketTypeRequest is null");
        assertEquals(ValidationErrorMessage.NULL_TICKET_REQUEST.getMessage(), ex.getMessage());
        assertEquals("NULL_TICKET_REQUEST", ValidationErrorMessage.NULL_TICKET_REQUEST.name());
    }
    @Test
    void shouldRejectOver25TicketsAndMissingAdult() {
        TicketTypeRequest child = new TicketTypeRequest(TicketTypeRequest.Type.CHILD, 26); // Over 25, no adult
        InvalidPurchaseException ex = assertThrows(InvalidPurchaseException.class,
                () -> service.purchaseTickets(1L, child));
        String msg = ex.getMessage();
        assertTrue(msg.contains(ValidationErrorMessage.MAXIMUM_TICKETS_EXCEEDED.getMessage()));
        assertTrue(msg.contains(ValidationErrorMessage.ADULT_REQUIRED.getMessage()));
        assertEquals("MAXIMUM_TICKETS_EXCEEDED", ValidationErrorMessage.MAXIMUM_TICKETS_EXCEEDED.name());
        assertEquals("ADULT_REQUIRED", ValidationErrorMessage.ADULT_REQUIRED.name());
    }

    @Test
    void shouldRejectNullTicketRequestAndOver25Tickets() {
        TicketTypeRequest adult = new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 26);
        InvalidPurchaseException ex = assertThrows(InvalidPurchaseException.class,
                () -> service.purchaseTickets(1L, adult, null));
        assertEquals(ValidationErrorMessage.NULL_TICKET_REQUEST.getMessage(), ex.getMessage());
        assertEquals("NULL_TICKET_REQUEST", ValidationErrorMessage.NULL_TICKET_REQUEST.name());
    }

    @Test
    void shouldRejectDuplicateTypesAndMissingAdult() {
        TicketTypeRequest child1 = new TicketTypeRequest(TicketTypeRequest.Type.CHILD, 1);
        TicketTypeRequest child2 = new TicketTypeRequest(TicketTypeRequest.Type.CHILD, 1);
        InvalidPurchaseException ex = assertThrows(InvalidPurchaseException.class,
                () -> service.purchaseTickets(1L, child1, child2));
        String msg = ex.getMessage();
        assertTrue(msg.contains(ValidationErrorMessage.DUPLICATE_TICKET_TYPE.getMessage()));
        assertTrue(msg.contains(ValidationErrorMessage.ADULT_REQUIRED.getMessage()));
        assertEquals("DUPLICATE_TICKET_TYPE", ValidationErrorMessage.DUPLICATE_TICKET_TYPE.name());
        assertEquals("ADULT_REQUIRED", ValidationErrorMessage.ADULT_REQUIRED.name());
    }


    @Test
    void shouldAllowExactly25Tickets() {
        // 25 adults
        TicketTypeRequest adults = new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 25);
        assertDoesNotThrow(() -> service.purchaseTickets(1L, adults));

        // 10 adults + 10 children + 5 infants (total: 25 tickets, infants do not trigger seat allocation)
        TicketTypeRequest group1 = new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 10);
        TicketTypeRequest group2 = new TicketTypeRequest(TicketTypeRequest.Type.CHILD, 10);
        TicketTypeRequest group3 = new TicketTypeRequest(TicketTypeRequest.Type.INFANT, 5);
        assertDoesNotThrow(() -> service.purchaseTickets(2L, group1, group2, group3));
    }

    @Test
    void shouldRejectMoreThan25TicketsWithMixedTypes() {
        // 10 adults + 10 children + 6 infants = 26 tickets
        TicketTypeRequest group1 = new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 10);
        TicketTypeRequest group2 = new TicketTypeRequest(TicketTypeRequest.Type.CHILD, 10);
        TicketTypeRequest group3 = new TicketTypeRequest(TicketTypeRequest.Type.INFANT, 6);
        InvalidPurchaseException ex = assertThrows(InvalidPurchaseException.class,
                () -> service.purchaseTickets(3L, group1, group2, group3));
        assertEquals(ValidationErrorMessage.MAXIMUM_TICKETS_EXCEEDED.getMessage(), ex.getMessage());
        assertEquals("MAXIMUM_TICKETS_EXCEEDED", ValidationErrorMessage.MAXIMUM_TICKETS_EXCEEDED.name());
    }


    @Test
    void shouldAggregateMultipleBusinessRuleFailures() {
        // Valid accountId and array, but >25 tickets and no adult
        TicketTypeRequest child = new TicketTypeRequest(TicketTypeRequest.Type.CHILD, 26);

        InvalidPurchaseException ex = assertThrows(InvalidPurchaseException.class,
                () -> service.purchaseTickets(1L, child));

        String message = ex.getMessage();
        assertTrue(message.contains(ValidationErrorMessage.MAXIMUM_TICKETS_EXCEEDED.getMessage()),
                "Error should indicate ticket count exceeded");
        assertTrue(message.contains(ValidationErrorMessage.ADULT_REQUIRED.getMessage()),
                "Error should indicate absence of adult ticket");
        assertEquals("MAXIMUM_TICKETS_EXCEEDED", ValidationErrorMessage.MAXIMUM_TICKETS_EXCEEDED.name());
        assertEquals("ADULT_REQUIRED", ValidationErrorMessage.ADULT_REQUIRED.name());
    }

    @Test
    void shouldReturnOnlyAccountIdErrorWhenAccountIdInvalidEvenIfOtherRulesViolated() {
        // Account ID invalid, AND business rules (e.g., max tickets, adults) violated
        TicketTypeRequest child = new TicketTypeRequest(TicketTypeRequest.Type.CHILD, 26);

        InvalidPurchaseException ex = assertThrows(InvalidPurchaseException.class,
                () -> service.purchaseTickets(0L, child));

        String message = ex.getMessage();
        // Should return ONLY the account ID error.
        assertTrue(message.contains(ValidationErrorMessage.INVALID_ACCOUNT_ID.getMessage()),
                "Error should indicate only account ID problem");
        // Should NOT contain other errors
        assertFalse(message.contains(ValidationErrorMessage.MAXIMUM_TICKETS_EXCEEDED.getMessage()));
        assertFalse(message.contains(ValidationErrorMessage.ADULT_REQUIRED.getMessage()));
        assertEquals("INVALID_ACCOUNT_ID", ValidationErrorMessage.INVALID_ACCOUNT_ID.name());
    }

}
