package library.state;

import library.model.LibraryItem;
import library.model.Loan;
import library.model.Member;
import library.model.Reservation;

/**
 * STATE PATTERN - Concrete State (Available).
 *
 * An available item can be borrowed directly, transitioning to BorrowedState.
 * Returning, reserving, or cancelling a reservation on an available item is rejected.
 */
public class AvailableState implements ItemState {

    @Override
    public String getStateName() {
        return "AVAILABLE";
    }

    @Override
    public boolean isAvailable() {
        return true;
    }

    @Override
    public void borrow(LibraryItem item, Member member, Loan loan) {
        item.setCurrentLoan(loan);
        item.setState(new BorrowedState());
    }

    @Override
    public void returnItem(LibraryItem item) {
        throw new IllegalStateException(
                "Cannot return item " + item.getId() + " (" + item.getTitle() + "): item is not currently on loan.");
    }

    @Override
    public void reserve(LibraryItem item, Member member, Reservation reservation) {
        throw new IllegalStateException(
                "Cannot reserve item " + item.getId() + " (" + item.getTitle()
                        + "): item is currently available. Borrow it directly instead.");
    }

    @Override
    public void cancelReservation(LibraryItem item, Member member) {
        throw new IllegalStateException(
                "Cannot cancel reservation for item " + item.getId() + ": no active reservation exists.");
    }
}
