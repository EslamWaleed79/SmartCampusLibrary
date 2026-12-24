package library.command;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

/**
 * COMMAND PATTERN - Invoker.
 *
 * Executes LibraryCommand instances, tracks the full command history, and
 * maintains an undo stack for reversing the most recent successful operation.
 */
public class CommandManager {

    private final Deque<LibraryCommand> undoStack = new ArrayDeque<LibraryCommand>();
    private final List<String> executionLog = new ArrayList<String>();

    public CommandResult executeCommand(LibraryCommand command) {
        CommandResult result = command.execute();
        if (result.isSuccess()) {
            undoStack.push(command);
            executionLog.add("[OK]   " + command.getDescription());
        } else {
            executionLog.add("[FAIL] " + command.getDescription() + " -> " + result.getMessage());
        }
        return result;
    }

    public CommandResult undoLastCommand() {
        if (undoStack.isEmpty()) {
            return CommandResult.fail("Nothing to undo: command history is empty.");
        }
        LibraryCommand last = undoStack.pop();
        CommandResult result = last.undo();
        executionLog.add("[UNDO] " + last.getDescription());
        return result;
    }

    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    public List<String> getExecutionLog() {
        return Collections.unmodifiableList(executionLog);
    }
}
