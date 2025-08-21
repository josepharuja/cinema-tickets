package uk.gov.dwp.uc.pairtest.domain;

import lombok.Getter;
import uk.gov.dwp.uc.pairtest.exception.ValidationErrorMessage;

/**
 * Immutable Object
 */
public final class TicketTypeRequest {

    @Getter
    private final int noOfTickets;
    private final Type type;

    public TicketTypeRequest(Type type, int noOfTickets) {
        if (type == null)
            throw new IllegalArgumentException(ValidationErrorMessage.INVALID_TICKET_TYPE.getMessage());
        if (noOfTickets < 0)
            throw new IllegalArgumentException(ValidationErrorMessage.NEGATIVE_TICKET_QUANTITY.getMessage());
        this.type = type;
        this.noOfTickets = noOfTickets;
    }


    public Type getTicketType() { return type; }

    @Override
    public String toString() {
        return "TicketTypeRequest{" +
                "noOfTickets=" + noOfTickets +
                ", type=" + type +
                '}';
    }

    public enum Type {
        ADULT(25, true), CHILD(15, true), INFANT(0, false);

        @Getter
        private final int price;
        private final boolean allocatesSeat;

        Type(int price, boolean allocatesSeat) {
            this.price = price;
            this.allocatesSeat = allocatesSeat;
        }

        public boolean allocatesSeat() { return allocatesSeat; }
    }



}
