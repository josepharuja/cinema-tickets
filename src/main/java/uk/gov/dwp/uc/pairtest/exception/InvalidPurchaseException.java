package uk.gov.dwp.uc.pairtest.exception;

/**
 * Exception representing validation failures or constraints violations
 * during a ticket purchase request.
 * <p>
 * This runtime exception is thrown when a ticket purchase request fails
 * to comply with business rules or validation criteria. Typical scenarios
 * where this exception might occur include:
 * - Invalid account details (e.g., null or non-positive account ID).
 * - Exceeding maximum allowed ticket quantity per transaction.
 * - Missing a required adult ticket when purchasing child or infant tickets.
 * - Presence of duplicate ticket types in the request.
 * - Other constraints defined in the ticket purchase process.
 * <p>
 * Instances of this exception provide a detailed error message
 * explaining the reason(s) for the validation failure.
 * <p>
 * It is primarily used within the ticket purchase workflow to signal
 * issues that prevent the successful completion of a purchase.
 */
public class InvalidPurchaseException extends RuntimeException {
    public InvalidPurchaseException(String message) {
        super(message);
    }
}
