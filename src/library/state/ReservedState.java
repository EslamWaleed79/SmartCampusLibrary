package library.state;

import library.model.LibraryItem;
import library.model.Loan;
import library.model.Member;
import library.model.Reservation;

/**
 * STATE PATTERN - Concrete State (Reserved / On Hold for Pickup).
 *
 * Reached when a borrowed item with an active reservation is returned.
 * Only the reserving member may borrow it (transitioning to BorrowedState)
 * or cancel the reservation (transitioning back to AvailableState).
 */
public class ReservedState implements ItemState {

    @Override
    public String getStateName() {
        return "RESERVED (HOLD)";
    }

    @Override
    public boolean isAvailable() {
        return false;
    }

    @Override
    public void borrow(LibraryItem item, Member member, Loan loan) {
        Reservation reservation = item.getActiveReservation();
        if (reservation == null || !reservation.getMember().getId().equals(member.getId())) {
            String holder = reservation != null ? reservation.getMember().getId() : "another member";
            throw new IllegalStateException(
                    "Cannot borrow item " + item.getId() + " (" + item.getTitle()
                            + "): item is reserved on hold for member " + holder + ".");
        }
        reservation.fulfill();
        item.setActiveReservation(null);
        item.setCurrentLoan(loan);
        item.setState(new BorrowedState());
    }

    @Override
    public void returnItem(LibraryItem item) {
        throw new IllegalStateException(
                "Cannot return item " + item.getId() + ": item is on hold for pickup, not on loan.");
    }

    @Override
    public void reserve(LibraryItem item, Member member, Reservation reservation) {
        String holder = item.getActiveReservation() != null
                ? item.getActiveReservation().getMember().getId()
                : "another member";
        throw new IllegalStateException(
                "Cannot reserve item " + item.getId() + ": already reserved on hold for " + holder + ".");
    }

    @Override
    public void cancelReservation(LibraryItem item, Member member) {
        Reservation reservation = item.getActiveReservation();
        if (reservation == null || !reservation.getMember().getId().equals(member.getId())) {
            throw new IllegalStateException(
                    "Member " + member.getId() + " does not hold the reservation for item " + item.getId() + ".");
        }
        reservation.cancel();
        item.setActiveReservation(null);
        item.setState(new AvailableState());
    }
}
