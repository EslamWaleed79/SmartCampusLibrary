package library.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import library.iterator.CatalogIterator;
import library.observer.LibraryEvent;
import library.observer.LibraryEventPublisher;
import library.observer.LibraryEventType;
import library.observer.LibraryObserver;
import library.state.AvailableState;
import library.state.BorrowedState;
import library.state.ItemState;
import library.state.ReservedState;
import library.strategy.BorrowingPolicy;

/**
 * MVC PATTERN - Core Model.
 * OBSERVER PATTERN - Concrete Subject.
 * COMMAND PATTERN - Receiver.
 *
 * Coordinates library members, catalog items, loans, reservations, policy
 * enforcement, state-delegated transitions, and event notifications.
 */
public class LibraryService implements LibraryEventPublisher {

    private final LibraryCatalog catalog = new LibraryCatalog();
    private final Map<String, Member> members = new LinkedHashMap<String, Member>();
    private final List<Loan> loanHistory = new ArrayList<Loan>();
    private final List<Reservation> reservationHistory = new ArrayList<Reservation>();
    private final List<LibraryObserver> observers = new ArrayList<LibraryObserver>();

    private int loanSequence = 1;
    private int reservationSequence = 1;

    // --- Observer Subject Implementation ---

    @Override
    public void addObserver(LibraryObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    @Override
    public void removeObserver(LibraryObserver observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers(LibraryEvent event) {
        for (LibraryObserver observer : observers) {
            observer.onLibraryEvent(event);
        }
    }

    // --- Catalog & Member Management ---

    public void addItem(LibraryItem item) {
        catalog.addItem(item);
    }

    public LibraryItem findItem(String itemId) {
        return catalog.findById(itemId);
    }

    public LibraryCatalog getCatalog() {
        return catalog;
    }

    public CatalogIterator iterateAllItems() {
        return catalog.createAllItemsIterator();
    }

    public CatalogIterator iterateAvailableItems() {
        return catalog.createAvailableIterator();
    }

    public CatalogIterator iterateItemsByType(ItemType type) {
        return catalog.createTypeIterator(type);
    }

    public CatalogIterator searchCatalog(String keyword) {
        return catalog.createKeywordIterator(keyword);
    }

    public void registerMember(Member member) {
        if (member == null) {
            throw new IllegalArgumentException("Member cannot be null.");
        }
        if (members.containsKey(member.getId())) {
            String msg = "Duplicate member ID: " + member.getId();
            notifyObservers(new LibraryEvent(LibraryEventType.OPERATION_REJECTED, member.getId(), null, msg));
            throw new IllegalArgumentException(msg);
        }
        members.put(member.getId(), member);
    }

    public Member findMember(String memberId) {
        if (memberId == null) {
            return null;
        }
        return members.get(memberId.trim());
    }

    public Collection<Member> getAllMembers() {
        return Collections.unmodifiableCollection(members.values());
    }

    public void updateMemberPolicy(String memberId, BorrowingPolicy newPolicy) {
        Member member = requireMember(memberId, null);
        String oldName = member.getBorrowingPolicy().getPolicyName();
        member.setBorrowingPolicy(newPolicy);
        notifyObservers(new LibraryEvent(
                LibraryEventType.POLICY_CHANGED,
                member.getId(),
                null,
                "Policy changed from [" + oldName + "] to [" + newPolicy.getPolicyName() + "]"));
    }

    public List<Loan> getActiveLoans() {
        List<Loan> active = new ArrayList<Loan>();
        for (Loan loan : loanHistory) {
            if (loan.isActive()) {
                active.add(loan);
            }
        }
        return Collections.unmodifiableList(active);
    }

    public List<Loan> getAllLoans() {
        return Collections.unmodifiableList(loanHistory);
    }

    public List<Reservation> getActiveReservations() {
        List<Reservation> active = new ArrayList<Reservation>();
        for (Reservation r : reservationHistory) {
            if (r.isActive()) {
                active.add(r);
            }
        }
        return Collections.unmodifiableList(active);
    }

    // --- Circulation Operations (Command Receiver Methods) ---

    public Loan borrowItem(String memberId, String itemId) {
        Member member = requireMember(memberId, itemId);
        LibraryItem item = requireItem(memberId, itemId);
        BorrowingPolicy policy = member.getBorrowingPolicy();

        if (!policy.canBorrowItemType(item.getType())) {
            String msg = "Borrow rejected: " + member.getName() + "'s policy (" + policy.getPolicyName()
                    + ") does not permit borrowing " + item.getType().getDisplayName() + " items.";
            notifyObservers(new LibraryEvent(LibraryEventType.OPERATION_REJECTED, member.getId(), item.getId(), msg));
            throw new IllegalStateException(msg);
        }

        if (member.getActiveLoanCount() >= policy.getMaxConcurrentLoans()) {
            String msg = "Borrow rejected: " + member.getName() + " reached maximum loan limit ("
                    + policy.getMaxConcurrentLoans() + ").";
            notifyObservers(new LibraryEvent(LibraryEventType.OPERATION_REJECTED, member.getId(), item.getId(), msg));
            throw new IllegalStateException(msg);
        }

        LocalDate today = LocalDate.now();
        LocalDate dueDate = policy.calculateDueDate(today);
        String loanId = String.format("LN-%03d", loanSequence++);
        Loan loan = new Loan(loanId, member, item, today, dueDate, policy.getPolicyName());

        try {
            item.borrow(member, loan);
        } catch (IllegalStateException ex) {
            loanSequence--;
            notifyObservers(new LibraryEvent(
                    LibraryEventType.OPERATION_REJECTED, member.getId(), item.getId(), ex.getMessage()));
            throw ex;
        }

        member.addActiveLoan(loan);
        loanHistory.add(loan);

        notifyObservers(new LibraryEvent(
                LibraryEventType.ITEM_BORROWED,
                member.getId(),
                item.getId(),
                String.format("%s borrowed '%s' (%s). Due: %s [%s]",
                        member.getName(), item.getTitle(), loanId, dueDate, policy.getPolicyName())));
        return loan;
    }

    public Loan returnItem(String itemId) {
        LibraryItem item = requireItem(null, itemId);
        Loan activeLoan = item.getCurrentLoan();

        try {
            item.returnItem();
        } catch (IllegalStateException ex) {
            notifyObservers(new LibraryEvent(
                    LibraryEventType.OPERATION_REJECTED, null, item.getId(), ex.getMessage()));
            throw ex;
        }

        if (activeLoan != null) {
            activeLoan.getMember().removeActiveLoan(activeLoan);
            notifyObservers(new LibraryEvent(
                    LibraryEventType.ITEM_RETURNED,
                    activeLoan.getMember().getId(),
                    item.getId(),
                    String.format("%s returned '%s' (%s). New item state: %s",
                            activeLoan.getMember().getName(), item.getTitle(),
                            activeLoan.getLoanId(), item.getStatusName())));
        }

        if (item.hasActiveReservation()) {
            Reservation waiting = item.getActiveReservation();
            notifyObservers(new LibraryEvent(
                    LibraryEventType.RESERVED_ITEM_READY,
                    waiting.getMember().getId(),
                    item.getId(),
                    String.format("'%s' (%s) has been returned and is now held for %s (%s).",
                            item.getTitle(), item.getId(),
                            waiting.getMember().getName(), waiting.getReservationId())));
        }

        return activeLoan;
    }

    public Reservation reserveItem(String memberId, String itemId) {
        Member member = requireMember(memberId, itemId);
        LibraryItem item = requireItem(memberId, itemId);

        String reservationId = String.format("RS-%03d", reservationSequence++);
        Reservation reservation = new Reservation(reservationId, member, item, LocalDate.now());

        try {
            item.reserve(member, reservation);
        } catch (IllegalStateException ex) {
            reservationSequence--;
            notifyObservers(new LibraryEvent(
                    LibraryEventType.OPERATION_REJECTED, member.getId(), item.getId(), ex.getMessage()));
            throw ex;
        }

        reservationHistory.add(reservation);
        notifyObservers(new LibraryEvent(
                LibraryEventType.RESERVATION_CREATED,
                member.getId(),
                item.getId(),
                String.format("%s reserved '%s' (%s).", member.getName(), item.getTitle(), reservationId)));
        return reservation;
    }

    public Reservation cancelReservation(String memberId, String itemId) {
        Member member = requireMember(memberId, itemId);
        LibraryItem item = requireItem(memberId, itemId);
        Reservation existing = item.getActiveReservation();

        try {
            item.cancelReservation(member);
        } catch (IllegalStateException ex) {
            notifyObservers(new LibraryEvent(
                    LibraryEventType.OPERATION_REJECTED, member.getId(), item.getId(), ex.getMessage()));
            throw ex;
        }

        notifyObservers(new LibraryEvent(
                LibraryEventType.RESERVATION_CANCELLED,
                member.getId(),
                item.getId(),
                String.format("%s cancelled reservation %s for '%s'. New item state: %s",
                        member.getName(), existing != null ? existing.getReservationId() : "",
                        item.getTitle(), item.getStatusName())));
        return existing;
    }

    // --- Undo Support Methods (invoked by Concrete Commands) ---

    public void undoBorrow(Loan loan, ItemState previousState, Reservation fulfilledReservation) {
        LibraryItem item = loan.getItem();
        Member member = loan.getMember();
        member.removeActiveLoan(loan);
        loanHistory.remove(loan);
        item.setCurrentLoan(null);
        if (fulfilledReservation != null) {
            fulfilledReservation.reactivate();
            item.setActiveReservation(fulfilledReservation);
            item.setState(new ReservedState());
        } else {
            item.setState(previousState != null ? previousState : new AvailableState());
        }
        notifyObservers(new LibraryEvent(
                LibraryEventType.COMMAND_UNDONE,
                member.getId(),
                item.getId(),
                "Undid borrow " + loan.getLoanId() + " for '" + item.getTitle()
                        + "'. State restored to " + item.getStatusName() + "."));
    }

    public void undoReturn(Loan returnedLoan) {
        LibraryItem item = returnedLoan.getItem();
        Member member = returnedLoan.getMember();
        returnedLoan.reactivate();
        member.addActiveLoan(returnedLoan);
        item.setCurrentLoan(returnedLoan);
        item.setState(new BorrowedState());
        notifyObservers(new LibraryEvent(
                LibraryEventType.COMMAND_UNDONE,
                member.getId(),
                item.getId(),
                "Undid return of '" + item.getTitle() + "' (" + returnedLoan.getLoanId()
                        + "). State restored to BORROWED."));
    }

    public void undoReserve(Reservation reservation) {
        LibraryItem item = reservation.getItem();
        reservation.cancel();
        if (item.getActiveReservation() == reservation) {
            item.setActiveReservation(null);
        }
        reservationHistory.remove(reservation);
        notifyObservers(new LibraryEvent(
                LibraryEventType.COMMAND_UNDONE,
                reservation.getMember().getId(),
                item.getId(),
                "Undid reservation " + reservation.getReservationId() + " for '" + item.getTitle() + "'."));
    }

    public void undoCancelReservation(Reservation cancelledReservation, ItemState previousState) {
        LibraryItem item = cancelledReservation.getItem();
        cancelledReservation.reactivate();
        item.setActiveReservation(cancelledReservation);
        if (previousState != null) {
            item.setState(previousState);
        }
        notifyObservers(new LibraryEvent(
                LibraryEventType.COMMAND_UNDONE,
                cancelledReservation.getMember().getId(),
                item.getId(),
                "Restored cancelled reservation " + cancelledReservation.getReservationId()
                        + " for '" + item.getTitle() + "'. State: " + item.getStatusName() + "."));
    }

    // --- Validation Helpers ---

    private Member requireMember(String memberId, String itemId) {
        Member member = findMember(memberId);
        if (member == null) {
            String msg = "Member not found: " + memberId;
            notifyObservers(new LibraryEvent(LibraryEventType.OPERATION_REJECTED, memberId, itemId, msg));
            throw new IllegalArgumentException(msg);
        }
        return member;
    }

    private LibraryItem requireItem(String memberId, String itemId) {
        LibraryItem item = findItem(itemId);
        if (item == null) {
            String msg = "Catalog item not found: " + itemId;
            notifyObservers(new LibraryEvent(LibraryEventType.OPERATION_REJECTED, memberId, itemId, msg));
            throw new IllegalArgumentException(msg);
        }
        return item;
    }
}
