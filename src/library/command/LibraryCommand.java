package library.command;

/**
 * COMMAND PATTERN - Command Interface.
 *
 * Encapsulates a circulation request as a standalone object supporting
 * execution, undo, and human-readable history descriptions.
 */
public interface LibraryCommand {

    CommandResult execute();

    CommandResult undo();

    String getDescription();
}
