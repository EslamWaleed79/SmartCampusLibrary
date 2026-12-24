# Smart Campus Library Services

CSE336s Software Design Patterns (Fall 2026) - Scenario A: Library Services  
Faculty of Engineering, Ain Shams University

## Team

- Ahmed Hossam Ahmed (2300043) - Domain model, State pattern
- Eslam Waleed Ebrahim (2300022) - Strategy pattern, Member, LibraryService
- Omar Sherif Hussien (2300212) - Observer pattern
- Ibrahim Hussein Mohamed (2300028) - Command pattern, Iterator pattern, LibraryCatalog
- Fady Raouf Samir (2300408) - MVC (View & Controller)

## Overview

A console Java application for managing campus library circulation (books, reference materials, and academic journals). It supports member registration, catalog browsing/searching, borrowing and returning under different policies, reserving unavailable items, cancelling reservations, undoing the last circulation action, and event notifications/auditing.

## Design Patterns Used

- **MVC:** `LibraryService` (Model), `LibraryView` / `ConsoleLibraryView` (View), `LibraryController` (Controller)
- **Strategy:** `BorrowingPolicy` with `StudentBorrowingPolicy` (14 days, max 2, no reference), `FacultyBorrowingPolicy` (30 days, max 5, all types), and `ShortTermExamPolicy` (3 days, max 1)
- **Observer:** `LibraryEventPublisher` notifying `MemberNotificationObserver` and `AuditLogObserver`
- **State:** `ItemState` (`AvailableState`, `BorrowedState`, `ReservedState`) handling valid transitions and rejecting illegal actions
- **Command:** `LibraryCommand` (`BorrowItemCommand`, `ReturnItemCommand`, `ReserveItemCommand`, `CancelReservationCommand`) with `CommandManager` history and undo
- **Iterator:** `CatalogIterator` (`AllItemsIterator`, `AvailableItemsIterator`, `ItemTypeIterator`, `KeywordSearchIterator`) over `LibraryCatalog`

## How to Run

Requires Java 8 or newer (tested on JDK 24).

**NetBeans:** Open the project folder in Apache NetBeans and press `F6`. Choose option `1` to run the full demo.

**Command line:**
```bash
javac -encoding UTF-8 -d build/classes src/library/*.java src/library/*/*.java
java -cp build/classes library.Main --demo
```

Run `java -cp build/classes library.Main` without `--demo` for the interactive menu.

**Tests:**
```bash
javac -encoding UTF-8 -cp build/classes -d build/test/classes test/library/LibrarySystemTest.java
java -cp "build/classes;build/test/classes" library.LibrarySystemTest
```

## Demo Flow (`--demo`)

1. Registers 3 members (`M101`, `M102`, `M201`) and adds 4 items (`BK-01`, `BK-02`, `RF-01`, `JR-01`).
2. Searches and filters the catalog using `KeywordSearchIterator` and `ItemTypeIterator`.
3. Borrows under `StudentBorrowingPolicy`, rejects a student borrowing `RF-01`, borrows `RF-01` as faculty, then switches `M101` to `ShortTermExamPolicy` at runtime and re-borrows `BK-01`.
4. Tests invalid state operations (borrowing unavailable, returning available, reserving available), places a reservation, returns the item to trigger `RESERVED (HOLD)` + pickup alert, rejects another member, and lets the reserver pick it up.
5. Places and cancels a reservation, then undoes the cancellation via `CommandManager`.
6. Prints the final catalog, active loans/reservations, member notifications, audit log, and command history.

## Docs & UML Diagrams

- Design Report: [docs/Design_Report.pdf](docs/Design_Report.pdf)
- Full System UML: [docs/uml_class_diagram.png](docs/uml_class_diagram.png)
- Pattern UML Diagrams:
  - [1. MVC Pattern](docs/uml/01_mvc_pattern.png)
  - [2. Strategy Pattern](docs/uml/02_strategy_pattern.png)
  - [3. Observer Pattern](docs/uml/03_observer_pattern.png)
  - [4. State Pattern](docs/uml/04_state_pattern.png)
  - [5. Command Pattern](docs/uml/05_command_pattern.png)
  - [6. Iterator Pattern](docs/uml/06_iterator_pattern.png)
