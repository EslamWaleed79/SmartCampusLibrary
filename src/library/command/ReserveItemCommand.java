package library.command;

import library.model.LibraryService;
import library.model.Reservation;

/**
 * COMMAND PATTERN - Concrete Command (Reserve Item).
 */
public class ReserveItemCommand implements LibraryCommand {

    private final LibraryService service;
    private final String memberId;
    private final String itemId;
    private Reservation createdReservation;

    public ReserveItemCommand(LibraryService service, String memberId, String itemId) {
        this.service = service;
        this.memberId = memberId;
        this.itemId = itemId;
    }

    @Override
    public CommandResult execute() {
        try {
            this.createdReservation = service.reserveItem(memberId, itemId);
            return CommandResult.ok("Reserved successfully -> " + createdReservation.toString());
        } catch (RuntimeException ex) {
            return CommandResult.fail(ex.getMessage());
        }
    }

    @Override
    public CommandResult undo() {
        if (createdReservation == null) {
            return CommandResult.fail("Cannot undo reservation: command was not executed successfully.");
        }
        service.undoReserve(createdReservation);
        return CommandResult.ok("Undid reservation " + createdReservation.getReservationId() + " for item " + itemId + ".");
    }

    @Override
    public String getDescription() {
        return "ReserveItem(member=" + memberId + ", item=" + itemId + ")";
    }
}
