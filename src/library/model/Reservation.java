package library.model;

import java.time.LocalDate;

/**
 * Represents a reservation placed by a Member on an unavailable LibraryItem.
 */
public class Reservation {

    public enum Status {
        ACTIVE,
        FULFILLED,
        CANCELLED
    }

    private final String reservationId;
    private final Member member;
    private final LibraryItem item;
    private final LocalDate requestDate;
    private Status status;

    public Reservation(String reservationId, Member member, LibraryItem item, LocalDate requestDate) {
        this.reservationId = reservationId;
        this.member = member;
        this.item = item;
        this.requestDate = requestDate;
        this.status = Status.ACTIVE;
    }

    public String getReservationId() {
        return reservationId;
    }

    public Member getMember() {
        return member;
    }

    public LibraryItem getItem() {
        return item;
    }

    public LocalDate getRequestDate() {
        return requestDate;
    }

    public Status getStatus() {
        return status;
    }

    public boolean isActive() {
        return status == Status.ACTIVE;
    }

    public void cancel() {
        this.status = Status.CANCELLED;
    }

    public void fulfill() {
        this.status = Status.FULFILLED;
    }

    public void reactivate() {
        this.status = Status.ACTIVE;
    }

    @Override
    public String toString() {
        return String.format("%s | Member: %s (%s) | Item: %s (%s) | Requested: %s | Status: %s",
                reservationId, member.getId(), member.getName(),
                item.getId(), item.getTitle(), requestDate, status);
    }
}
