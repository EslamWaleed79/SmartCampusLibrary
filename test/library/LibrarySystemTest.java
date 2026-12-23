package library;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import library.command.BorrowItemCommand;
import library.command.CancelReservationCommand;
import library.command.CommandManager;
import library.command.CommandResult;
import library.command.ReserveItemCommand;
import library.command.ReturnItemCommand;
import library.iterator.CatalogIterator;
import library.model.ItemType;
import library.model.LibraryItem;
import library.model.LibraryService;
import library.model.Loan;
import library.model.Member;
import library.model.MemberCategory;
import library.observer.AuditLogObserver;
import library.observer.MemberNotificationObserver;
import library.strategy.FacultyBorrowingPolicy;
import library.strategy.ShortTermExamPolicy;
import library.strategy.StudentBorrowingPolicy;

/**
 * Self-contained verification test suite for all 6 design patterns and
 * Scenario A functional requirements (no external test framework required).
 */
public class LibrarySystemTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        testStrategyPoliciesAndRuntimeSwap();
        testStateTransitionsAndInvalidOperations();
        testObserverNotificationsAndAuditLog();
        testCommandExecutionAndUndo();
        testCatalogIterators();

        System.out.println();
        System.out.println("===================================================");
        System.out.printf("  TEST SUMMARY: %d passed, %d failed%n", passed, failed);
        System.out.println("===================================================");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static LibraryService createFixture(MemberNotificationObserver notices, AuditLogObserver audit) {
        LibraryService service = new LibraryService();
        service.addObserver(notices);
        service.addObserver(audit);
        service.registerMember(new Member("M1", "Student A", MemberCategory.STUDENT, new StudentBorrowingPolicy()));
        service.registerMember(new Member("M2", "Student B", MemberCategory.STUDENT, new StudentBorrowingPolicy()));
        service.registerMember(new Member("F1", "Prof. X", MemberCategory.FACULTY, new FacultyBorrowingPolicy()));
        service.addItem(new LibraryItem("B1", "Design Patterns", "GoF", ItemType.BOOK));
        service.addItem(new LibraryItem("B2", "Clean Code", "Martin", ItemType.BOOK));
        service.addItem(new LibraryItem("B3", "Refactoring", "Fowler", ItemType.BOOK));
        service.addItem(new LibraryItem("R1", "Reference Manual", "IEEE", ItemType.REFERENCE));
        return service;
    }

    private static void testStrategyPoliciesAndRuntimeSwap() {
        MemberNotificationObserver notices = new MemberNotificationObserver();
        AuditLogObserver audit = new AuditLogObserver();
        LibraryService service = createFixture(notices, audit);

        Loan studentLoan = service.borrowItem("M1", "B1");
        assertEqual("Student due date is +14 days", LocalDate.now().plusDays(14), studentLoan.getDueDate());

        // Student cannot borrow reference material
        assertThrows("Student rejected from borrowing REFERENCE", new Runnable() {
            @Override
            public void run() {
                service.borrowItem("M1", "R1");
            }
        });

        // Faculty can borrow reference material for 30 days
        Loan facultyLoan = service.borrowItem("F1", "R1");
        assertEqual("Faculty due date is +30 days", LocalDate.now().plusDays(30), facultyLoan.getDueDate());

        // Return B1, swap M1 policy to ShortTermExamPolicy (3 days, max 1)
        service.returnItem("B1");
        service.updateMemberPolicy("M1", new ShortTermExamPolicy());
        Loan shortLoan = service.borrowItem("M1", "B1");
        assertEqual("Short-term policy due date is +3 days", LocalDate.now().plusDays(3), shortLoan.getDueDate());

        // Max loan limit of 1 enforced
        assertThrows("Short-term max 1 loan limit enforced", new Runnable() {
            @Override
            public void run() {
                service.borrowItem("M1", "B2");
            }
        });
    }

    private static void testStateTransitionsAndInvalidOperations() {
        MemberNotificationObserver notices = new MemberNotificationObserver();
        AuditLogObserver audit = new AuditLogObserver();
        LibraryService service = createFixture(notices, audit);

        // Cannot return available item
        assertThrows("Return available item rejected", new Runnable() {
            @Override
            public void run() {
                service.returnItem("B1");
            }
        });

        // Cannot reserve available item
        assertThrows("Reserve available item rejected", new Runnable() {
            @Override
            public void run() {
                service.reserveItem("M2", "B1");
            }
        });

        // Borrow B1 -> BORROWED
        service.borrowItem("M1", "B1");
        assertEqual("State is BORROWED", "BORROWED", service.findItem("B1").getStatusName());

        // Cannot borrow already borrowed item
        assertThrows("Borrow unavailable item rejected", new Runnable() {
            @Override
            public void run() {
                service.borrowItem("M2", "B1");
            }
        });

        // M2 reserves B1, then M1 returns B1 -> RESERVED (HOLD)
        service.reserveItem("M2", "B1");
        service.returnItem("B1");
        assertEqual("State transitions to RESERVED (HOLD)", "RESERVED (HOLD)", service.findItem("B1").getStatusName());

        // Unauthorized member F1 cannot borrow reserved item
        assertThrows("Non-reserver rejected on RESERVED item", new Runnable() {
            @Override
            public void run() {
                service.borrowItem("F1", "B1");
            }
        });

        // Reserver M2 can pick up and borrow B1 -> BORROWED
        service.borrowItem("M2", "B1");
        assertEqual("Reserver pickup transitions to BORROWED", "BORROWED", service.findItem("B1").getStatusName());
    }

    private static void testObserverNotificationsAndAuditLog() {
        MemberNotificationObserver notices = new MemberNotificationObserver();
        AuditLogObserver audit = new AuditLogObserver();
        LibraryService service = createFixture(notices, audit);

        service.borrowItem("M1", "B1");
        service.reserveItem("M2", "B1");
        service.returnItem("B1");

        List<String> m2Notices = notices.getNotificationsForMember("M2");
        boolean foundPickupAlert = false;
        for (String n : m2Notices) {
            if (n.contains("PICKUP ALERT")) {
                foundPickupAlert = true;
            }
        }
        assertTrue("Observer 1 sent PICKUP ALERT to reserving member M2", foundPickupAlert);
        assertTrue("Observer 2 recorded audit entries for all events", audit.getEntries().size() >= 4);
    }

    private static void testCommandExecutionAndUndo() {
        MemberNotificationObserver notices = new MemberNotificationObserver();
        AuditLogObserver audit = new AuditLogObserver();
        LibraryService service = createFixture(notices, audit);
        CommandManager manager = new CommandManager();

        CommandResult r1 = manager.executeCommand(new BorrowItemCommand(service, "M1", "B1"));
        assertTrue("Borrow command succeeded", r1.isSuccess());
        assertEqual("B1 is BORROWED", "BORROWED", service.findItem("B1").getStatusName());

        // Undo borrow -> AVAILABLE
        CommandResult undoBorrow = manager.undoLastCommand();
        assertTrue("Undo borrow succeeded", undoBorrow.isSuccess());
        assertEqual("B1 restored to AVAILABLE", "AVAILABLE", service.findItem("B1").getStatusName());

        // Borrow, reserve, cancel reservation, undo cancel -> reservation restored
        manager.executeCommand(new BorrowItemCommand(service, "M1", "B1"));
        manager.executeCommand(new ReserveItemCommand(service, "M2", "B1"));
        manager.executeCommand(new CancelReservationCommand(service, "M2", "B1"));
        assertTrue("Reservation is cleared after cancel", !service.findItem("B1").hasActiveReservation());

        manager.undoLastCommand();
        assertTrue("Reservation is restored after undo", service.findItem("B1").hasActiveReservation());

        // Return and undo return
        manager.executeCommand(new ReturnItemCommand(service, "B1"));
        assertEqual("B1 is RESERVED (HOLD) after return", "RESERVED (HOLD)", service.findItem("B1").getStatusName());
        manager.undoLastCommand();
        assertEqual("B1 restored to BORROWED after undo return", "BORROWED", service.findItem("B1").getStatusName());
    }

    private static void testCatalogIterators() {
        MemberNotificationObserver notices = new MemberNotificationObserver();
        AuditLogObserver audit = new AuditLogObserver();
        LibraryService service = createFixture(notices, audit);
        service.borrowItem("M1", "B1");

        assertEqual("AllItemsIterator visits all 4 items", 4, count(service.iterateAllItems()));
        assertEqual("AvailableItemsIterator visits 3 available items", 3, count(service.iterateAvailableItems()));
        assertEqual("ItemTypeIterator(REFERENCE) visits 1 item", 1, count(service.iterateItemsByType(ItemType.REFERENCE)));
        assertEqual("KeywordSearchIterator('Clean') visits 1 item", 1, count(service.searchCatalog("Clean")));
    }

    private static int count(CatalogIterator it) {
        int n = 0;
        while (it.hasNext()) {
            it.next();
            n++;
        }
        return n;
    }

    private static void assertTrue(String label, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("  [PASS] " + label);
        } else {
            failed++;
            System.out.println("  [FAIL] " + label);
        }
    }

    private static void assertEqual(String label, Object expected, Object actual) {
        if (expected == null ? actual == null : expected.equals(actual)) {
            passed++;
            System.out.println("  [PASS] " + label);
        } else {
            failed++;
            System.out.println("  [FAIL] " + label + " (expected=" + expected + ", actual=" + actual + ")");
        }
    }

    private static void assertThrows(String label, Runnable action) {
        try {
            action.run();
            failed++;
            System.out.println("  [FAIL] " + label + " (expected exception, none thrown)");
        } catch (RuntimeException ex) {
            passed++;
            System.out.println("  [PASS] " + label);
        }
    }
}
