package library.state;

import library.model.LibraryItem;
import library.model.Loan;
import library.model.Member;
import library.model.Reservation;

/**
 * STATE PATTERN - State Interface.
 *
 * Encapsulates item lifecycle behavior so that valid operations trigger
 * explicit state transitions and invalid operations are cleanly rejected
 * without scattered conditional branches.
 */
public interface ItemState {

    String getStateName();

    boolean isAvailable();

    void borrow(LibraryItem item, Member member, Loan loan);

    void returnItem(LibraryItem item);

    void reserve(LibraryItem item, Member member, Reservation reservation);

    void cancelReservation(LibraryItem item, Member member);
}
