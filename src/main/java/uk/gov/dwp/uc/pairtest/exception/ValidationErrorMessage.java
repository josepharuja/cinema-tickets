package uk.gov.dwp.uc.pairtest.exception;

import lombok.Getter;

/**
 * Enumeration of validation error messages with actionable guidance for users.
 * Each message explains both the problem and how to resolve it.
 */
@Getter
public enum ValidationErrorMessage {

    // Account validation errors
    INVALID_ACCOUNT_ID("Account ID must be a positive number. Please provide a valid account ID greater than 0."),

    // Request structure errors
    NO_TICKET_REQUESTS("No ticket requests provided. Please specify at least one ticket type and quantity."),
    NULL_TICKET_REQUEST("Invalid ticket request found. Please ensure all ticket requests are properly specified."),
    NO_TICKETS_REQUESTED("No tickets requested in this purchase. Please specify a quantity greater than 0 for at least one ticket type."),

    // Business rule violations with guidance
    MAXIMUM_TICKETS_EXCEEDED("Maximum 25 tickets per purchase exceeded. Please reduce your total ticket count to 25 or fewer."),
    ADULT_REQUIRED("At least one adult ticket required when purchasing child or infant tickets. Please add an adult ticket to your request."),
    DUPLICATE_TICKET_TYPE("Duplicate ticket types found. Please specify each ticket type (Adult, Child, Infant) only once per purchase."),

    // Constructor validation errors
    INVALID_TICKET_TYPE("Ticket type cannot be null. Please specify ADULT, CHILD, or INFANT."),
    NEGATIVE_TICKET_QUANTITY("Ticket quantity must be non-negative. Please specify 0 or more tickets.");

    private final String message;

    ValidationErrorMessage(String message) {
        this.message = message;
    }

    @Override
    public String toString() {
        return message;
    }


}
