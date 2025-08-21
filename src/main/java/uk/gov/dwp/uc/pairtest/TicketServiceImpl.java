package uk.gov.dwp.uc.pairtest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import thirdparty.paymentgateway.TicketPaymentService;
import thirdparty.seatbooking.SeatReservationService;
import uk.gov.dwp.uc.pairtest.domain.TicketTypeRequest;
import uk.gov.dwp.uc.pairtest.exception.InvalidPurchaseException;

import java.util.Arrays;

/**
 * Implementation of the {@link TicketService} interface that handles ticket purchases.
 * Coordinates the processes of validating purchase requests, making payments,
 * and reserving seats. Utilizes {@link TicketPaymentService}, {@link SeatReservationService},
 * and {@link TicketValidator} to ensure the robustness of the ticket purchase process.
 * <p>
 * The class ensures the following:
 * - Validates the purchase request using {@link TicketValidator}.
 * - Calculates the total payment and invokes the payment service.
 * - Calculates the total number of seats to be reserved and invokes the reservation service.
 * - Logs the progress of each step in the ticket purchasing process.
 */
public class TicketServiceImpl implements TicketService {

    private static final Logger log = LoggerFactory.getLogger(TicketServiceImpl.class);

    private final TicketPaymentService paymentService;
    private final SeatReservationService reservationService;
    private final TicketValidator validator;

    public TicketServiceImpl(TicketPaymentService paymentService, SeatReservationService reservationService, TicketValidator validator) {
        this.paymentService = paymentService;
        this.reservationService = reservationService;
        this.validator = validator;
    }

    /**
     * Processes the purchase of tickets for a given account. This method validates the purchase request,
     * calculates the payment amount, reserves the required number of seats, and handles the interaction
     * with payment and reservation services.
     *
     * @param accountId          the ID of the account making the purchase. Must not be null and must be a positive number.
     * @param ticketTypeRequests an array of {@link TicketTypeRequest} containing the details of the ticket requests.
     *                           Each request specifies the type of ticket and the number of tickets requested.
     *                           Must not be null, empty, or contain null elements. Validation ensures the following:
     *                           - At least one ticket must be purchased.
     *                           - A maximum of 25 tickets can be purchased in one transaction.
     *                           - Child and infant tickets require at least one adult ticket in the same request.
     *                           - Duplicate ticket types in the request are not permitted.
     * @throws InvalidPurchaseException if the purchase request violates any business rules or validation criteria.
     */

    @Override
    public void purchaseTickets(Long accountId, TicketTypeRequest... ticketTypeRequests) {

        log.info("Processing ticket purchase: accountId={}, requests={}", accountId, ticketTypeRequests);
        try {
            // Validate request
            validator.validate(accountId, ticketTypeRequests);

            log.debug("Validation passed for accountId={}", accountId);

            int totalAmount = calculateTotalTicketPrice(ticketTypeRequests);
            log.info("Total payment to charge: {}", totalAmount);

            // Call payment service
            log.debug("Invoking payment service: accountId={}, amount={}", accountId, totalAmount);
            paymentService.makePayment(accountId, totalAmount);
            log.debug("Payment service call completed: accountId={}, amount={}", accountId, totalAmount);

            int totalSeats = calculateTotalSeats(ticketTypeRequests);
            log.info("Total seats to reserve: {}", totalSeats);

            // Call reservation service
            log.debug("Invoking reservation service: accountId={}, seats={}", accountId, totalSeats);
            reservationService.reserveSeat(accountId, totalSeats);
            log.debug("Reservation service call completed: accountId={}, seats={}", accountId, totalSeats);

            log.info("Ticket purchase completed successfully: accountId={}.", accountId);
            log.info("✅ Purchase completed: Account={}, Amount=£{}, Seats={}",
                    accountId, totalAmount, totalSeats);

        } catch (InvalidPurchaseException ex) {
            log.warn("❌ Purchase failed: Account={}, Reason={}", accountId, ex.getMessage());
            throw ex;
        }

    }

    private static int calculateTotalSeats(TicketTypeRequest[] ticketTypeRequests) {
        return Arrays.stream(ticketTypeRequests)
                .filter(r -> r.getTicketType().allocatesSeat())
                .mapToInt(TicketTypeRequest::getNoOfTickets)
                .sum();
    }

    private static int calculateTotalTicketPrice(TicketTypeRequest[] ticketTypeRequests) {
        return Arrays.stream(ticketTypeRequests)
                .mapToInt(r -> r.getTicketType().getPrice() * r.getNoOfTickets())
                .sum();
    }

}
