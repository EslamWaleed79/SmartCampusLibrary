package library;

import java.util.Scanner;
import library.command.CommandManager;
import library.controller.LibraryController;
import library.demo.ScenarioDemoRunner;
import library.model.ItemType;
import library.model.LibraryService;
import library.model.MemberCategory;
import library.observer.AuditLogObserver;
import library.observer.MemberNotificationObserver;
import library.strategy.BorrowingPolicy;
import library.strategy.FacultyBorrowingPolicy;
import library.strategy.ShortTermExamPolicy;
import library.strategy.StudentBorrowingPolicy;
import library.view.ConsoleLibraryView;
import library.view.LibraryView;

/**
 * Application entry point for Smart Campus Library Services (Scenario A).
 *
 * Run with `--demo` to execute the reproducible 6-pattern demonstration directly,
 * or run without arguments for the interactive console menu (which also offers
 * the full demonstration as Option 1).
 */
public class Main {

    public static void main(String[] args) {
        if (args != null && args.length > 0 && "--demo".equalsIgnoreCase(args[0])) {
            ScenarioDemoRunner.runFullDemo();
            return;
        }
        runInteractiveSession();
    }

    private static void runInteractiveSession() {
        LibraryService model = new LibraryService();
        LibraryView view = new ConsoleLibraryView();
        CommandManager commandManager = new CommandManager();
        MemberNotificationObserver memberNotices = new MemberNotificationObserver();
        AuditLogObserver auditLog = new AuditLogObserver();

        model.addObserver(memberNotices);
        model.addObserver(auditLog);

        LibraryController controller = new LibraryController(
                model, view, commandManager, memberNotices, auditLog);

        seedSampleData(controller);

        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            view.showMenu();
            if (!scanner.hasNextLine()) {
                break;
            }
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    ScenarioDemoRunner.runFullDemo();
                    break;
                case "2":
                    controller.displayAllCatalogItems();
                    break;
                case "3":
                    controller.displayAvailableItems();
                    break;
                case "4":
                    handleFilterByType(scanner, controller, view);
                    break;
                case "5":
                    System.out.print("  Enter search keyword (ID/title/author/type): ");
                    controller.searchCatalog(scanner.nextLine());
                    break;
                case "6":
                    controller.displayMembers();
                    break;
                case "7":
                    handleRegisterMember(scanner, controller, view);
                    break;
                case "8":
                    handleAddItem(scanner, controller, view);
                    break;
                case "9":
                    System.out.print("  Member ID: ");
                    String borrowMember = scanner.nextLine().trim();
                    System.out.print("  Item ID: ");
                    String borrowItem = scanner.nextLine().trim();
                    controller.borrowItem(borrowMember, borrowItem);
                    break;
                case "10":
                    System.out.print("  Item ID to return: ");
                    controller.returnItem(scanner.nextLine().trim());
                    break;
                case "11":
                    System.out.print("  Member ID: ");
                    String resMember = scanner.nextLine().trim();
                    System.out.print("  Item ID to reserve: ");
                    String resItem = scanner.nextLine().trim();
                    controller.reserveItem(resMember, resItem);
                    break;
                case "12":
                    System.out.print("  Member ID: ");
                    String cancelMember = scanner.nextLine().trim();
                    System.out.print("  Item ID: ");
                    String cancelItem = scanner.nextLine().trim();
                    controller.cancelReservation(cancelMember, cancelItem);
                    break;
                case "13":
                    controller.undoLastAction();
                    break;
                case "14":
                    handleChangePolicy(scanner, controller, view);
                    break;
                case "15":
                    controller.displayActiveLoansAndReservations();
                    break;
                case "16":
                    controller.displayObserverOutputs();
                    break;
                case "17":
                    controller.displayCommandHistory();
                    break;
                case "0":
                    view.showMessage("Goodbye!");
                    running = false;
                    break;
                default:
                    view.showError("Invalid option. Please choose 0-17.");
                    break;
            }
        }
        scanner.close();
    }

    private static void seedSampleData(LibraryController controller) {
        controller.registerMember("M101", "Sara Ahmed", MemberCategory.STUDENT, new StudentBorrowingPolicy());
        controller.registerMember("M102", "Omar Hassan", MemberCategory.STUDENT, new StudentBorrowingPolicy());
        controller.registerMember("M201", "Dr. Mona Youssef", MemberCategory.FACULTY, new FacultyBorrowingPolicy());

        controller.addCatalogItem("BK-01", "Design Patterns (GoF)", "Gamma et al.", ItemType.BOOK);
        controller.addCatalogItem("BK-02", "Clean Architecture", "Robert C. Martin", ItemType.BOOK);
        controller.addCatalogItem("BK-03", "Effective Java", "Joshua Bloch", ItemType.BOOK);
        controller.addCatalogItem("RF-01", "IEEE Software Eng. Handbook", "IEEE Computer Society", ItemType.REFERENCE);
        controller.addCatalogItem("JR-01", "ACM Computing Surveys Vol. 58", "ACM Press", ItemType.JOURNAL);
    }

    private static void handleFilterByType(Scanner scanner, LibraryController controller, LibraryView view) {
        System.out.print("  Item Type (1=BOOK, 2=REFERENCE, 3=JOURNAL): ");
        String input = scanner.nextLine().trim();
        if ("1".equals(input)) {
            controller.displayItemsByType(ItemType.BOOK);
        } else if ("2".equals(input)) {
            controller.displayItemsByType(ItemType.REFERENCE);
        } else if ("3".equals(input)) {
            controller.displayItemsByType(ItemType.JOURNAL);
        } else {
            view.showError("Invalid item type selection.");
        }
    }

    private static void handleRegisterMember(Scanner scanner, LibraryController controller, LibraryView view) {
        System.out.print("  Member ID (e.g., M103): ");
        String id = scanner.nextLine().trim();
        System.out.print("  Member Name: ");
        String name = scanner.nextLine().trim();
        System.out.print("  Category (1=STUDENT, 2=FACULTY): ");
        String cat = scanner.nextLine().trim();
        if ("1".equals(cat)) {
            controller.registerMember(id, name, MemberCategory.STUDENT);
        } else if ("2".equals(cat)) {
            controller.registerMember(id, name, MemberCategory.FACULTY);
        } else {
            view.showError("Invalid category selection.");
        }
    }

    private static void handleAddItem(Scanner scanner, LibraryController controller, LibraryView view) {
        System.out.print("  Item ID (e.g., BK-04): ");
        String id = scanner.nextLine().trim();
        System.out.print("  Title: ");
        String title = scanner.nextLine().trim();
        System.out.print("  Author: ");
        String author = scanner.nextLine().trim();
        System.out.print("  Type (1=BOOK, 2=REFERENCE, 3=JOURNAL): ");
        String typeStr = scanner.nextLine().trim();
        ItemType type = null;
        if ("1".equals(typeStr)) {
            type = ItemType.BOOK;
        } else if ("2".equals(typeStr)) {
            type = ItemType.REFERENCE;
        } else if ("3".equals(typeStr)) {
            type = ItemType.JOURNAL;
        }
        if (type == null) {
            view.showError("Invalid item type selection.");
            return;
        }
        controller.addCatalogItem(id, title, author, type);
    }

    private static void handleChangePolicy(Scanner scanner, LibraryController controller, LibraryView view) {
        System.out.print("  Member ID: ");
        String memberId = scanner.nextLine().trim();
        System.out.print("  New Policy (1=Student 14d, 2=Faculty 30d, 3=Short-Term Exam 3d): ");
        String p = scanner.nextLine().trim();
        BorrowingPolicy policy = null;
        if ("1".equals(p)) {
            policy = new StudentBorrowingPolicy();
        } else if ("2".equals(p)) {
            policy = new FacultyBorrowingPolicy();
        } else if ("3".equals(p)) {
            policy = new ShortTermExamPolicy();
        }
        if (policy == null) {
            view.showError("Invalid policy selection.");
            return;
        }
        controller.changeMemberPolicy(memberId, policy);
    }
}
