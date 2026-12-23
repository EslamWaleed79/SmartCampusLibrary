package library.model;

import library.state.AvailableState;
import library.state.ItemState;

/**
 * STATE PATTERN - Context.
 *
 * Represents a catalog item whose circulation operations (borrow, return,
 * reserve, cancel reservation) delegate to its current ItemState object.
 */
public class LibraryItem {

    private final String id;
    private final String title;
    private final String author;
    private final ItemType type;
    private ItemState state;
    private Loan currentLoan;
    private Reservation activeReservation;

    public LibraryItem(String id, String title, String author, ItemType type) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Item ID cannot be empty.");
        }
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Item title cannot be empty.");
        }
        if (type == null) {
            throw new IllegalArgumentException("Item type cannot be null.");
        }
        this.id = id.trim();
        this.title = title.trim();
        this.author = (author == null || author.trim().isEmpty()) ? "Unknown" : author.trim();
        this.type = type;
        this.state = new AvailableState();
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public ItemType getType() {
        return type;
    }

    public ItemState getState() {
        return state;
    }

    public void setState(ItemState state) {
        this.state = state;
    }

    public String getStatusName() {
        return state.getStateName();
    }

    public boolean isAvailable() {
        return state.isAvailable();
    }

    public Loan getCurrentLoan() {
        return currentLoan;
    }

    public void setCurrentLoan(Loan currentLoan) {
        this.currentLoan = currentLoan;
    }

    public Reservation getActiveReservation() {
        return activeReservation;
    }

    public void setActiveReservation(Reservation activeReservation) {
        this.activeReservation = activeReservation;
    }

    public boolean hasActiveReservation() {
        return activeReservation != null && activeReservation.isActive();
    }

    // --- State-delegated lifecycle operations ---

    public void borrow(Member member, Loan loan) {
        state.borrow(this, member, loan);
    }

    public void returnItem() {
        state.returnItem(this);
    }

    public void reserve(Member member, Reservation reservation) {
        state.reserve(this, member, reservation);
    }

    public void cancelReservation(Member member) {
        state.cancelReservation(this, member);
    }

    @Override
    public String toString() {
        String extra = "";
        if (currentLoan != null) {
            extra += " [Loaned to " + currentLoan.getMember().getId()
                    + ", due " + currentLoan.getDueDate() + "]";
        }
        if (hasActiveReservation()) {
            extra += " [Reserved by " + activeReservation.getMember().getId() + "]";
        }
        return String.format("%-5s | %-34s | %-18s | %-15s%s",
                id, title, type.getDisplayName(), state.getStateName(), extra);
    }
}
