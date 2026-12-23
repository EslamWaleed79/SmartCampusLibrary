package library.view;

import java.util.Collection;
import java.util.List;
import library.iterator.CatalogIterator;
import library.model.LibraryItem;
import library.model.Loan;
import library.model.Member;
import library.model.Reservation;

/**
 * MVC PATTERN - Concrete Console View.
 *
 * Renders catalog items, members, loans, reservations, notifications, audit
 * logs, and interactive menus to standard output. Contains no business logic.
 */
public class ConsoleLibraryView implements LibraryView {

    private static final String LINE =
            "--------------------------------------------------------------------------------------------";
    private static final String DOUBLE_LINE =
            "============================================================================================";

    @Override
    public void showHeader(String title) {
        System.out.println();
        System.out.println(DOUBLE_LINE);
        System.out.println("  " + title);
        System.out.println(DOUBLE_LINE);
    }

    @Override
    public void showMessage(String message) {
        System.out.println("  " + message);
    }

    @Override
    public void showSuccess(String message) {
        System.out.println("  [OK]    " + message);
    }

    @Override
    public void showError(String message) {
        System.out.println("  [ERROR] " + message);
    }

    @Override
    public void showCatalog(String title, CatalogIterator iterator) {
        System.out.println();
        System.out.println("  " + title);
        System.out.println("  " + LINE);
        System.out.printf("  %-5s | %-34s | %-18s | %-15s%n", "ID", "Title", "Type", "State / Details");
        System.out.println("  " + LINE);
        int count = 0;
        while (iterator.hasNext()) {
            LibraryItem item = iterator.next();
            System.out.println("  " + item.toString());
            count++;
        }
        if (count == 0) {
            System.out.println("  (No matching items found)");
        }
        System.out.println("  " + LINE);
    }

    @Override
    public void showMembers(Collection<Member> members) {
        System.out.println();
        System.out.println("  Registered Library Members");
        System.out.println("  " + LINE);
        if (members.isEmpty()) {
            System.out.println("  (No members registered)");
        } else {
            for (Member member : members) {
                System.out.println("  " + member.toString());
            }
        }
        System.out.println("  " + LINE);
    }

    @Override
    public void showLoans(String title, List<Loan> loans) {
        System.out.println();
        System.out.println("  " + title);
        System.out.println("  " + LINE);
        if (loans.isEmpty()) {
            System.out.println("  (No loans)");
        } else {
            for (Loan loan : loans) {
                System.out.println("  " + loan.toString());
            }
        }
        System.out.println("  " + LINE);
    }

    @Override
    public void showReservations(List<Reservation> reservations) {
        System.out.println();
        System.out.println("  Active Reservations");
        System.out.println("  " + LINE);
        if (reservations.isEmpty()) {
            System.out.println("  (No active reservations)");
        } else {
            for (Reservation reservation : reservations) {
                System.out.println("  " + reservation.toString());
            }
        }
        System.out.println("  " + LINE);
    }

    @Override
    public void showNotifications(List<String> notifications) {
        System.out.println();
        System.out.println("  Member Notifications (Observer 1: MemberNotificationObserver)");
        System.out.println("  " + LINE);
        if (notifications.isEmpty()) {
            System.out.println("  (No notifications)");
        } else {
            for (String notice : notifications) {
                System.out.println("  " + notice);
            }
        }
        System.out.println("  " + LINE);
    }

    @Override
    public void showAuditLog(List<String> entries) {
        System.out.println();
        System.out.println("  System Activity / Audit Log (Observer 2: AuditLogObserver)");
        System.out.println("  " + LINE);
        if (entries.isEmpty()) {
            System.out.println("  (No audit entries)");
        } else {
            for (String entry : entries) {
                System.out.println("  " + entry);
            }
        }
        System.out.println("  " + LINE);
    }

    @Override
    public void showCommandHistory(List<String> history) {
        System.out.println();
        System.out.println("  Command Execution History (CommandManager Invoker)");
        System.out.println("  " + LINE);
        if (history.isEmpty()) {
            System.out.println("  (No commands executed yet)");
        } else {
            for (int i = 0; i < history.size(); i++) {
                System.out.printf("  %2d. %s%n", i + 1, history.get(i));
            }
        }
        System.out.println("  " + LINE);
    }

    @Override
    public void showMenu() {
        System.out.println();
        System.out.println(DOUBLE_LINE);
        System.out.println("  SMART CAMPUS LIBRARY SERVICES - MAIN MENU");
        System.out.println(DOUBLE_LINE);
        System.out.println("   1. Run Full Reproducible Pattern Demonstration (All 6 Patterns)");
        System.out.println("   2. List All Catalog Items (AllItemsIterator)");
        System.out.println("   3. List Available Catalog Items (AvailableItemsIterator)");
        System.out.println("   4. Filter Catalog by Type (ItemTypeIterator)");
        System.out.println("   5. Search Catalog by Keyword (KeywordSearchIterator)");
        System.out.println("   6. View Registered Members & Policies");
        System.out.println("   7. Register New Member");
        System.out.println("   8. Add New Catalog Item");
        System.out.println("   9. Borrow Item (BorrowItemCommand)");
        System.out.println("  10. Return Item (ReturnItemCommand)");
        System.out.println("  11. Reserve Unavailable Item (ReserveItemCommand)");
        System.out.println("  12. Cancel Reservation (CancelReservationCommand)");
        System.out.println("  13. Undo Last Circulation Command (CommandManager)");
        System.out.println("  14. Change Member Borrowing Policy (Strategy Swap)");
        System.out.println("  15. View Active Loans & Active Reservations");
        System.out.println("  16. View Member Notifications & Audit Log (Observers)");
        System.out.println("  17. View Command History");
        System.out.println("   0. Exit");
        System.out.println(DOUBLE_LINE);
        System.out.print("  Select an option: ");
    }
}
