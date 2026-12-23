package library.demo;

import library.command.CommandManager;
import library.controller.LibraryController;
import library.model.ItemType;
import library.model.LibraryService;
import library.model.MemberCategory;
import library.observer.AuditLogObserver;
import library.observer.MemberNotificationObserver;
import library.strategy.FacultyBorrowingPolicy;
import library.strategy.ShortTermExamPolicy;
import library.strategy.StudentBorrowingPolicy;
import library.view.ConsoleLibraryView;
import library.view.LibraryView;

/**
 * Reproducible end-to-end demonstration of Scenario A (Library Services)
 * that explicitly exercises all 6 required design patterns:
 *   1. MVC       (LibraryService, ConsoleLibraryView, LibraryController)
 *   2. Strategy  (StudentBorrowingPolicy, FacultyBorrowingPolicy, ShortTermExamPolicy)
 *   3. Observer  (MemberNotificationObserver, AuditLogObserver)
 *   4. State     (AvailableState, BorrowedState, ReservedState)
 *   5. Command   (Borrow/Return/Reserve/CancelReservation Commands + CommandManager undo)
 *   6. Iterator  (AllItems, AvailableItems, ItemType, KeywordSearch Iterators)
 */
public class ScenarioDemoRunner {

    public static void runFullDemo() {
        LibraryService model = new LibraryService();
        LibraryView view = new ConsoleLibraryView();
        CommandManager commandManager = new CommandManager();
        MemberNotificationObserver memberNotices = new MemberNotificationObserver();
        AuditLogObserver auditLog = new AuditLogObserver();

        model.addObserver(memberNotices);
        model.addObserver(auditLog);

        LibraryController controller = new LibraryController(
                model, view, commandManager, memberNotices, auditLog);

        view.showHeader("SMART CAMPUS LIBRARY SERVICES - REPRODUCIBLE 6-PATTERN DEMO");

        // STEP 1: Setup (MVC + Sample Data)
        view.showHeader("STEP 1 [MVC]: Register Members and Populate Catalog");
        controller.registerMember("M101", "Sara Ahmed", MemberCategory.STUDENT, new StudentBorrowingPolicy());
        controller.registerMember("M102", "Omar Hassan", MemberCategory.STUDENT, new StudentBorrowingPolicy());
        controller.registerMember("M201", "Dr. Mona Youssef", MemberCategory.FACULTY, new FacultyBorrowingPolicy());

        controller.addCatalogItem("BK-01", "Design Patterns (GoF)", "Gamma et al.", ItemType.BOOK);
        controller.addCatalogItem("BK-02", "Clean Architecture", "Robert C. Martin", ItemType.BOOK);
        controller.addCatalogItem("RF-01", "IEEE Software Eng. Handbook", "IEEE Computer Society", ItemType.REFERENCE);
        controller.addCatalogItem("JR-01", "ACM Computing Surveys Vol. 58", "ACM Press", ItemType.JOURNAL);

        controller.displayMembers();
        controller.displayAllCatalogItems();

        // STEP 2: Iterator Pattern (Multiple traversal strategies without exposing internal Map)
        view.showHeader("STEP 2 [ITERATOR]: Search & Filter Catalog via Custom Iterators");
        controller.searchCatalog("Design");
        controller.displayItemsByType(ItemType.REFERENCE);

        // STEP 3: Strategy Pattern (Borrow under multiple interchangeable policies)
        view.showHeader("STEP 3 [STRATEGY + COMMAND]: Borrow Under Multiple Policies");
        view.showMessage("3a) Student M101 borrows BK-01 under StudentBorrowingPolicy (14-day due date):");
        controller.borrowItem("M101", "BK-01");

        view.showMessage("3b) Student M101 attempts to borrow Reference item RF-01 (rejected by StudentPolicy):");
        controller.borrowItem("M101", "RF-01");

        view.showMessage("3c) Faculty M201 borrows Reference item RF-01 under FacultyBorrowingPolicy (30-day due date):");
        controller.borrowItem("M201", "RF-01");

        view.showMessage("3d) Return BK-01, switch M101's strategy at runtime to ShortTermExamPolicy (3 days), and re-borrow BK-01:");
        controller.returnItem("BK-01");
        controller.changeMemberPolicy("M101", new ShortTermExamPolicy());
        controller.borrowItem("M101", "BK-01");

        // STEP 4: State Pattern (Valid transitions & rejection of invalid operations)
        view.showHeader("STEP 4 [STATE]: Invalid Operations & Full Lifecycle Transitions");
        view.showMessage("4a) Invalid borrow: M102 tries to borrow BK-01 while BORROWED:");
        controller.borrowItem("M102", "BK-01");

        view.showMessage("4b) Invalid return: attempt to return BK-02 which is AVAILABLE (not on loan):");
        controller.returnItem("BK-02");

        view.showMessage("4c) Invalid reservation: M102 tries to reserve BK-02 which is AVAILABLE:");
        controller.reserveItem("M102", "BK-02");

        view.showMessage("4d) Valid reservation: M102 reserves unavailable (BORROWED) item BK-01:");
        controller.reserveItem("M102", "BK-01");

        view.showMessage("4e) M101 returns BK-01 -> State transitions BORROWED -> RESERVED (HOLD) + pickup alert fires:");
        controller.returnItem("BK-01");

        view.showMessage("4f) Invalid borrow while on hold: M201 tries to borrow BK-01 held for M102:");
        controller.borrowItem("M201", "BK-01");

        view.showMessage("4g) Reserving member M102 picks up BK-01 -> State transitions RESERVED (HOLD) -> BORROWED:");
        controller.borrowItem("M102", "BK-01");

        // STEP 5: Command Pattern (Encapsulation, History & Undo)
        view.showHeader("STEP 5 [COMMAND]: Reservation Cancellation & Command Undo");
        view.showMessage("5a) M201 reserves BK-01 (currently borrowed by M102):");
        controller.reserveItem("M201", "BK-01");

        view.showMessage("5b) M201 cancels the reservation:");
        controller.cancelReservation("M201", "BK-01");

        view.showMessage("5c) Undo last command -> restores M201's reservation automatically:");
        controller.undoLastAction();

        // STEP 6: Final State & Observer Pattern Outputs
        view.showHeader("STEP 6 [ITERATOR + OBSERVER]: Updated Catalog, Loans, Notifications & Audit Log");
        controller.displayAllCatalogItems();
        controller.displayAvailableItems();
        controller.displayActiveLoansAndReservations();
        controller.displayObserverOutputs();
        controller.displayCommandHistory();
    }
}
