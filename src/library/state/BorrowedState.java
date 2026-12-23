package library.state;

import library.model.LibraryItem;
import library.model.Loan;
import library.model.Member;
import library.model.Reservation;

/**
 * STATE PATTERN - Concrete State (Borrowed).
 *
 * A borrowed item cannot be borrowed again, but can be returned or reserved by
 * another member. When returned, it transitions to ReservedState if a reservation
 * is waiting, or back to AvailableState otherwise.
 */
public class BorrowedState implements ItemState {

    @Override
    public String getStateName() {
        return "BORROWED";
    }

    @Override
    public boolean isAvailable() {
        return false;
    }

    @Override
    public void borrow(LibraryItem item, Member member, Loan loan) {
        String holder = item.getCurrentLoan() != null
                ? item.getCurrentLoan().getMember().getId()
                : "another member";
        throw new IllegalStateException(
                "Cannot borrow item " + item.getId() + " (" + item.getTitle()
                        + "): currently on loan to " + holder + ".");
    }

    @Override
    public void returnItem(LibraryItem item) {
        Loan loan = item.getCurrentLoan();
        if (loan != null) {
            loan.markReturned();
        }
        item.setCurrentLoan(null);
        if (item.hasActiveReservation()) {
            item.setState(new ReservedState());
        } else {
            item.setState(new AvailableState());
        }
    }

    @Override
    public void reserve(LibraryItem item, Member member, Reservation reservation) {
        if (item.getCurrentLoan() != null
                && item.getCurrentLoan().getMember().getId().equals(member.getId())) {
            throw new IllegalStateException(
                    "Member " + member.getId() + " already has item " + item.getId() + " on loan.");
        }
        if (item.hasActiveReservation()) {
            throw new IllegalStateException(
                    "Item " + item.getId() + " already has an active reservation by "
                            + item.getActiveReservation().getMember().getId() + ".");
        }
        item.setActiveReservation(reservation);
    }

    @Override
    public void cancelReservation(LibraryItem item, Member member) {
        if (!item.hasActiveReservation()) {
            throw new IllegalStateException(
                    "Cannot cancel reservation for item " + item.getId() + ": no active reservation exists.");
        }
        if (!item.getActiveReservation().getMember().getId().equals(member.getId())) {
            throw new IllegalStateException(
                    "Member " + member.getId() + " does not hold the active reservation for item " + item.getId() + ".");
        }
        item.getActiveReservation().cancel();
        item.setActiveReservation(null);
    }
}
