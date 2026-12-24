package library.command;

import library.model.LibraryService;
import library.model.Loan;

/**
 * COMMAND PATTERN - Concrete Command (Return Item).
 */
public class ReturnItemCommand implements LibraryCommand {

    private final LibraryService service;
    private final String itemId;
    private Loan returnedLoan;

    public ReturnItemCommand(LibraryService service, String itemId) {
        this.service = service;
        this.itemId = itemId;
    }

    @Override
    public CommandResult execute() {
        try {
            this.returnedLoan = service.returnItem(itemId);
            return CommandResult.ok("Returned item " + itemId + " ("
                    + returnedLoan.getItem().getTitle() + ") -> State: "
                    + returnedLoan.getItem().getStatusName());
        } catch (RuntimeException ex) {
            return CommandResult.fail(ex.getMessage());
        }
    }

    @Override
    public CommandResult undo() {
        if (returnedLoan == null) {
            return CommandResult.fail("Cannot undo return: command was not executed successfully.");
        }
        service.undoReturn(returnedLoan);
        return CommandResult.ok("Undid return of item " + itemId + " (loan " + returnedLoan.getLoanId() + " reactivated).");
    }

    @Override
    public String getDescription() {
        return "ReturnItem(item=" + itemId + ")";
    }
}
