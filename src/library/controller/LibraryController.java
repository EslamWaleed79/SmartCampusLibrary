package library.controller;

import library.command.BorrowItemCommand;
import library.command.CancelReservationCommand;
import library.command.CommandManager;
import library.command.CommandResult;
import library.command.LibraryCommand;
import library.command.ReserveItemCommand;
import library.command.ReturnItemCommand;
import library.model.ItemType;
import library.model.LibraryItem;
import library.model.LibraryService;
import library.model.Member;
import library.model.MemberCategory;
import library.observer.AuditLogObserver;
import library.observer.MemberNotificationObserver;
import library.strategy.BorrowingPolicy;
import library.strategy.FacultyBorrowingPolicy;
import library.strategy.StudentBorrowingPolicy;
import library.view.LibraryView;

/**
 * MVC PATTERN - Controller.
 *
 * Translates user or demo actions into Model operations (via LibraryCommand
 * objects executed by CommandManager) and updates the LibraryView.
 */
public class LibraryController {

    private final LibraryService model;
    private final LibraryView view;
    private final CommandManager commandManager;
    private final MemberNotificationObserver notificationObserver;
    private final AuditLogObserver auditLogObserver;

    public LibraryController(LibraryService model,
                             LibraryView view,
                             CommandManager commandManager,
                             MemberNotificationObserver notificationObserver,
                             AuditLogObserver auditLogObserver) {
        this.model = model;
        this.view = view;
        this.commandManager = commandManager;
        this.notificationObserver = notificationObserver;
        this.auditLogObserver = auditLogObserver;
    }

    public void addCatalogItem(String id, String title, String author, ItemType type) {
        try {
            LibraryItem item = new LibraryItem(id, title, author, type);
            model.addItem(item);
            view.showSuccess("Added catalog item: " + id + " - " + title + " (" + type + ")");
        } catch (RuntimeException ex) {
            view.showError(ex.getMessage());
        }
    }

    public void registerMember(String id, String name, MemberCategory category) {
        BorrowingPolicy defaultPolicy = (category == MemberCategory.FACULTY)
                ? new FacultyBorrowingPolicy()
                : new StudentBorrowingPolicy();
        registerMember(id, name, category, defaultPolicy);
    }

    public void registerMember(String id, String name, MemberCategory category, BorrowingPolicy policy) {
        try {
            Member member = new Member(id, name, category, policy);
            model.registerMember(member);
            view.showSuccess("Registered member: " + id + " - " + name + " (" + category
                    + ") with " + policy.getPolicyName());
        } catch (RuntimeException ex) {
            view.showError(ex.getMessage());
        }
    }

    public void changeMemberPolicy(String memberId, BorrowingPolicy newPolicy) {
        try {
            model.updateMemberPolicy(memberId, newPolicy);
            view.showSuccess("Updated policy for " + memberId + " -> " + newPolicy.getPolicyName());
        } catch (RuntimeException ex) {
            view.showError(ex.getMessage());
        }
    }

    public CommandResult borrowItem(String memberId, String itemId) {
        return runCommand(new BorrowItemCommand(model, memberId, itemId));
    }

    public CommandResult returnItem(String itemId) {
        return runCommand(new ReturnItemCommand(model, itemId));
    }

    public CommandResult reserveItem(String memberId, String itemId) {
        return runCommand(new ReserveItemCommand(model, memberId, itemId));
    }

    public CommandResult cancelReservation(String memberId, String itemId) {
        return runCommand(new CancelReservationCommand(model, memberId, itemId));
    }

    public CommandResult undoLastAction() {
        CommandResult result = commandManager.undoLastCommand();
        if (result.isSuccess()) {
            view.showSuccess("[UNDO] " + result.getMessage());
        } else {
            view.showError(result.getMessage());
        }
        return result;
    }

    private CommandResult runCommand(LibraryCommand command) {
        CommandResult result = commandManager.executeCommand(command);
        if (result.isSuccess()) {
            view.showSuccess(result.getMessage());
        } else {
            view.showError(result.getMessage());
        }
        return result;
    }

    // --- Query & Display Actions ---

    public void displayAllCatalogItems() {
        view.showCatalog("Full Library Catalog (AllItemsIterator)", model.iterateAllItems());
    }

    public void displayAvailableItems() {
        view.showCatalog("Available Catalog Items (AvailableItemsIterator)", model.iterateAvailableItems());
    }

    public void displayItemsByType(ItemType type) {
        view.showCatalog("Catalog Items Filtered by Type: " + type + " (ItemTypeIterator)",
                model.iterateItemsByType(type));
    }

    public void searchCatalog(String keyword) {
        view.showCatalog("Catalog Search Results for '" + keyword + "' (KeywordSearchIterator)",
                model.searchCatalog(keyword));
    }

    public void displayMembers() {
        view.showMembers(model.getAllMembers());
    }

    public void displayActiveLoansAndReservations() {
        view.showLoans("Active Loans", model.getActiveLoans());
        view.showReservations(model.getActiveReservations());
    }

    public void displayObserverOutputs() {
        view.showNotifications(notificationObserver.getNotifications());
        view.showAuditLog(auditLogObserver.getEntries());
    }

    public void displayCommandHistory() {
        view.showCommandHistory(commandManager.getExecutionLog());
    }
}
