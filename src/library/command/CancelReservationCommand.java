package library.command;

import library.model.LibraryItem;
import library.model.LibraryService;
import library.model.Reservation;
import library.state.ItemState;

/**
 * COMMAND PATTERN - Concrete Command (Cancel Reservation).
 */
public class CancelReservationCommand implements LibraryCommand {

    private final LibraryService service;
    private final String memberId;
    private final String itemId;
    private Reservation cancelledReservation;
    private ItemState previousState;

    public CancelReservationCommand(LibraryService service, String memberId, String itemId) {
        this.service = service;
        this.memberId = memberId;
        this.itemId = itemId;
    }

    @Override
    public CommandResult execute() {
        LibraryItem item = service.findItem(itemId);
        if (item != null) {
            this.previousState = item.getState();
        }
        try {
            this.cancelledReservation = service.cancelReservation(memberId, itemId);
            return CommandResult.ok("Cancelled reservation " + cancelledReservation.getReservationId()
                    + " for item " + itemId + ".");
        } catch (RuntimeException ex) {
            return CommandResult.fail(ex.getMessage());
        }
    }

    @Override
    public CommandResult undo() {
        if (cancelledReservation == null) {
            return CommandResult.fail("Cannot undo cancel reservation: command was not executed successfully.");
        }
        service.undoCancelReservation(cancelledReservation, previousState);
        return CommandResult.ok("Restored reservation " + cancelledReservation.getReservationId()
                + " for item " + itemId + ".");
    }

    @Override
    public String getDescription() {
        return "CancelReservation(member=" + memberId + ", item=" + itemId + ")";
    }
}
