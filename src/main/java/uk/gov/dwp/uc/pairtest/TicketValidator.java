package uk.gov.dwp.uc.pairtest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import uk.gov.dwp.uc.pairtest.domain.TicketTypeRequest;
import uk.gov.dwp.uc.pairtest.exception.InvalidPurchaseException;
import uk.gov.dwp.uc.pairtest.exception.ValidationErrorMessage;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

/**
 * The TicketValidator class validates ticket purchase requests for various constraints
 * before processing. Uses functional programming approaches for reusable validation predicates
 * and centralized error messaging via ValidationErrorMessage enum.
 */
public class TicketValidator {

    private static final Logger log = LoggerFactory.getLogger(TicketValidator.class);

    private static final int MAX_TICKETS = 25;

    // Functional predicates for reusability and clarity
    private final Predicate<Long> validAccountId = accountId -> accountId != null && accountId > 0;
    private final Predicate<TicketTypeRequest[]> validRequestArray = requests -> requests != null && requests.length > 0;
    private final Predicate<TicketTypeRequest[]> noNullRequests = requests ->
            Arrays.stream(requests).allMatch(Objects::nonNull);

    // These predicates require non-null requests - only use after null check
    private final Predicate<TicketTypeRequest[]> hasTickets = requests ->
            Arrays.stream(requests).mapToInt(TicketTypeRequest::getNoOfTickets).sum() > 0;
    private final Predicate<TicketTypeRequest[]> withinTicketLimit = requests ->
            Arrays.stream(requests).mapToInt(TicketTypeRequest::getNoOfTickets).sum() <= MAX_TICKETS;
    private final Predicate<TicketTypeRequest[]> noDuplicateTypes = requests -> {
        long distinctTypes = Arrays.stream(requests)
                .map(TicketTypeRequest::getTicketType)
                .distinct().count();
        return distinctTypes == requests.length;
    };

    // Business rule predicate
    private final Predicate<TicketTypeRequest[]> hasAdultWhenNeeded = requests -> {
        int adults = getTicketCount(requests, TicketTypeRequest.Type.ADULT);
        int children = getTicketCount(requests, TicketTypeRequest.Type.CHILD);
        int infants = getTicketCount(requests, TicketTypeRequest.Type.INFANT);
        return adults > 0 || (children == 0 && infants == 0);
    };

    /**
     * Validates ticket purchase requests to ensure compliance with business rules.
     * Uses centralized error messaging and functional validation predicates.
     *
     * @param accountId the ID of the account making the purchase
     * @param requests array of ticket requests to validate
     * @throws InvalidPurchaseException if validation fails
     */
    public void validate(Long accountId, TicketTypeRequest... requests) {
        List<String> errors = new ArrayList<>();

        // Structural validations (fail-fast on these)
        if (!validAccountId.test(accountId))
            errors.add(ValidationErrorMessage.INVALID_ACCOUNT_ID.getMessage());
        if (!validRequestArray.test(requests))
            errors.add(ValidationErrorMessage.NO_TICKET_REQUESTS.getMessage());

        // Early exit on structural errors to prevent cascading failures
        if (!errors.isEmpty()) {
            String errorMessage = String.join("; ", errors);
            log.warn("Structural validation failed for accountId={}: {}", accountId, errorMessage);
            throw new InvalidPurchaseException(errorMessage);
        }

        // Check for null elements in requests array
        if (!noNullRequests.test(requests)) {
            String errorMessage = ValidationErrorMessage.NULL_TICKET_REQUEST.getMessage();
            log.warn("Null element validation failed for accountId={}: {}", accountId, errorMessage);
            throw new InvalidPurchaseException(errorMessage);
        }

        // Business rule validations (aggregate these errors)
        if (!hasTickets.test(requests))
            errors.add(ValidationErrorMessage.NO_TICKETS_REQUESTED.getMessage());
        if (!withinTicketLimit.test(requests))
            errors.add(ValidationErrorMessage.MAXIMUM_TICKETS_EXCEEDED.getMessage());
        if (!hasAdultWhenNeeded.test(requests))
            errors.add(ValidationErrorMessage.ADULT_REQUIRED.getMessage());
        if (!noDuplicateTypes.test(requests))
            errors.add(ValidationErrorMessage.DUPLICATE_TICKET_TYPE.getMessage());

        if (!errors.isEmpty()) {
            String errorMessage = String.join("; ", errors);
            log.warn("Business rule validation failed for accountId={}: {}", accountId, errorMessage);
            throw new InvalidPurchaseException(errorMessage);
        }

        log.debug("All validation passed for accountId={}", accountId);
    }

    /**
     * Helper method to safely count tickets of a specific type.
     */
    private static int getTicketCount(TicketTypeRequest[] requests, TicketTypeRequest.Type type) {
        return Arrays.stream(requests)
                .filter(r -> r.getTicketType() == type)
                .mapToInt(TicketTypeRequest::getNoOfTickets)
                .sum();
    }
}
