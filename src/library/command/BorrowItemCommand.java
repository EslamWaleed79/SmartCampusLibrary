package library.command;

import library.model.LibraryItem;
import library.model.LibraryService;
import library.model.Loan;
import library.model.Reservation;
import library.state.ItemState;

/**
 * COMMAND PATTERN - Concrete Command (Borrow Item).
 */
public class BorrowItemCommand implements LibraryCommand {

    private final LibraryService service;
    private final String memberId;
    private final String itemId;

    private Loan createdLoan;
    private ItemState previousState;
    private Reservation previousReservation;

    public BorrowItemCommand(LibraryService service, String memberId, String itemId) {
        this.service = service;
        this.memberId = memberId;
        this.itemId = itemId;
    }

    @Override
    public CommandResult execute() {
        LibraryItem item = service.findItem(itemId);
        if (item != null) {
            this.previousState = item.getState();
            this.previousReservation = item.getActiveReservation();
        }
        try {
            this.createdLoan = service.borrowItem(memberId, itemId);
            return CommandResult.ok("Borrowed successfully -> " + createdLoan.toString());
        } catch (RuntimeException ex) {
            return CommandResult.fail(ex.getMessage());
        }
    }

    @Override
    public CommandResult undo() {
        if (createdLoan == null) {
            return CommandResult.fail("Cannot undo borrow: command was not executed successfully.");
        }
        Reservation fulfilled = (previousReservation != null
                && previousReservation.getStatus() == Reservation.Status.FULFILLED)
                ? previousReservation
                : null;
        service.undoBorrow(createdLoan, previousState, fulfilled);
        return CommandResult.ok("Undid borrow " + createdLoan.getLoanId() + " for item " + itemId + ".");
    }

    @Override
    public String getDescription() {
        return "BorrowItem(member=" + memberId + ", item=" + itemId + ")";
    }
}
