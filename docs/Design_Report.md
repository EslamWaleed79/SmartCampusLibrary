# Design Report — Smart Campus Library Services (Scenario A)

**Course:** CSE336s — Software Design Patterns (Fall 2026)  
**Department:** Computer and Systems Engineering, Faculty of Engineering, Ain Shams University  
**Scenario:** Scenario A — Library Services  
**Team Members:** Ahmed Hossam Ahmed (`2300043`), Eslam Waleed Ebrahim (`2300022`), Omar Sherif Hussien (`2300212`), Ibrahim Hussein Mohamed (`2300028`), Fady Raouf Samir (`2300408`)

---

## 1. Problem Overview

Campus libraries manage the circulation of diverse items—books, reference materials, and academic journals—across different categories of members (students and faculty). Even in a compact in-memory application, circulation logic quickly becomes tangled if presentation, policy rules, item status checks, request handling, catalog traversal, and notifications are coded inside a single procedural class.

The **Smart Campus Library Services** application solves this by cleanly modeling:
- A catalog of items (`BK-01`, `BK-02`, `RF-01`, `JR-01`, etc.) with ID, title, author, item type, and lifecycle state.
- Registered library members (`Student`, `Faculty`) with interchangeable borrowing policies.
- Core circulation workflows: borrowing, returning, reserving unavailable items, cancelling reservations, and undoing accidental circulation actions.
- Independent event reactions (member notifications + timestamped activity/audit log) and strict rejection of invalid operations (borrowing unavailable items, returning items not on loan, reserving available items, violating loan limits or reference restrictions, or picking up another member's hold).

---

## 2. Six Design Problems and Chosen Patterns

Each of the six implemented patterns addresses a concrete, recurring object-oriented design problem in this domain.

### Problem 1: Coupling Presentation I/O with Business Logic -> **MVC (Compulsory)**
- **Design Problem:** Embedding `System.out.println` and `Scanner` input parsing directly inside domain classes (`LibraryService`, `LibraryItem`) prevents automated testing, violates Single Responsibility Principle (SRP), and makes switching from a console UI to a GUI impossible without rewriting core logic.
- **Why MVC:** Separating the system into **Model** (`LibraryService`, `LibraryCatalog`, `LibraryItem`, `Member`, `Loan`, `Reservation`), **View** (`LibraryView` interface + `ConsoleLibraryView`), and **Controller** (`LibraryController`) ensures the Model has zero console I/O dependencies, the View contains zero business rules, and the Controller coordinates user intent cleanly.

### Problem 2: Varying Borrowing Rules Across Member Types & Academic Periods -> **Strategy (Compulsory)**
- **Design Problem:** Loan duration, maximum concurrent loans, and eligibility to borrow `REFERENCE` materials differ between students, faculty, and special periods (e.g., exam weeks). Using `if (member.getCategory() == STUDENT) ... else if ...` inside `LibraryService.borrowItem()` violates the Open/Closed Principle (OCP) and prevents changing a member's policy at runtime.
- **Why Strategy:** Defining `BorrowingPolicy` as an interface with concrete implementations (`StudentBorrowingPolicy`, `FacultyBorrowingPolicy`, `ShortTermExamPolicy`) lets `Member` hold a swappable policy reference. Adding a new policy (e.g., Graduate Researcher) requires zero changes to `LibraryService` or `Member`.

### Problem 3: Tight Coupling Between Circulation Events and Downstream Reactions -> **Observer (Compulsory)**
- **Design Problem:** When an item is borrowed, returned, reserved, or rejected, multiple independent subsystems must react—sending member notices (including a pickup alert when a reserved item is returned) and recording a timestamped audit trail. Hardcoding calls to notification and logging classes inside `LibraryService` creates tight coupling.
- **Why Observer:** `LibraryService` implements `LibraryEventPublisher` (Subject) and broadcasts immutable `LibraryEvent` objects to any registered `LibraryObserver`. `MemberNotificationObserver` and `AuditLogObserver` react independently and can be added or removed at runtime without modifying `LibraryService`.

### Problem 4: Complex Lifecycle Rules and Invalid State Transitions -> **State (Additional — Breadth)**
- **Design Problem:** A `LibraryItem` behaves differently depending on whether it is `AVAILABLE`, `BORROWED`, or `RESERVED (HOLD)`. For example, returning a `BORROWED` item transitions to `RESERVED (HOLD)` if a reservation exists, or `AVAILABLE` otherwise; borrowing a `RESERVED (HOLD)` item succeeds *only* for the reserving member; returning an `AVAILABLE` item must be rejected. Encoding these rules with nested `switch(status)` statements scatters transition logic and invites bugs.
- **Why State:** Delegating `borrow()`, `returnItem()`, `reserve()`, and `cancelReservation()` from `LibraryItem` to an `ItemState` object (`AvailableState`, `BorrowedState`, `ReservedState`) localizes each state's valid transitions and error rejections into one cohesive class.

### Problem 5: Request Encapsulation, Auditability, and Undoable Circulation Actions -> **Command (Additional — Breadth)**
- **Design Problem:** Circulation desk actions (borrowing, returning, reserving, cancelling a reservation) often need to be logged uniformly and reversed when performed by mistake (e.g., accidentally cancelling a member's reservation or checking out the wrong book). Direct method calls from the controller provide no uniform history or undo mechanism.
- **Why Command:** Encapsulating each circulation operation as a `LibraryCommand` (`BorrowItemCommand`, `ReturnItemCommand`, `ReserveItemCommand`, `CancelReservationCommand`) executed through `CommandManager` (Invoker) gives every action a uniform `execute()` / `undo()` contract, a complete execution history, and reliable single-step undo.

### Problem 6: Multiple Catalog Search/Filter Views Without Exposing Internal Storage -> **Iterator (Additional — Breadth)**
- **Design Problem:** Users and views need to traverse the library catalog in multiple ways—all items, available items only, items of a specific `ItemType`, or items matching a keyword—without coupling `ConsoleLibraryView` or `LibraryController` to `LibraryCatalog`'s internal `LinkedHashMap<String, LibraryItem>`.
- **Why Iterator:** `LibraryCatalog` (Aggregate) exposes factory methods returning `CatalogIterator` implementations (`AllItemsIterator`, `AvailableItemsIterator`, `ItemTypeIterator`, `KeywordSearchIterator`). `LibraryView.showCatalog(title, CatalogIterator)` renders any filtered view through a single uniform loop (`hasNext()` / `next()`).

---

## 3. Mapping of Pattern Roles to Concrete Classes

| Pattern | GoF / Architectural Role | Concrete Class / Interface | Package |
|---------|--------------------------|----------------------------|---------|
| **1. MVC** | Model | `LibraryService`, `LibraryCatalog`, `LibraryItem`, `Member`, `Loan`, `Reservation` | `library.model` |
| | View (Abstraction & Concrete) | `LibraryView`, `ConsoleLibraryView` | `library.view` |
| | Controller | `LibraryController` | `library.controller` |
| **2. Strategy** | Context | `Member` (validated in `LibraryService.borrowItem`) | `library.model` |
| | Strategy Interface | `BorrowingPolicy` | `library.strategy` |
| | Concrete Strategies | `StudentBorrowingPolicy`, `FacultyBorrowingPolicy`, `ShortTermExamPolicy` | `library.strategy` |
| **3. Observer** | Subject Interface & Concrete | `LibraryEventPublisher`, `LibraryService` | `library.observer`, `library.model` |
| | Observer Interface | `LibraryObserver` | `library.observer` |
| | Concrete Observers | `MemberNotificationObserver`, `AuditLogObserver` | `library.observer` |
| | Event DTO | `LibraryEvent`, `LibraryEventType` | `library.observer` |
| **4. State** | Context | `LibraryItem` | `library.model` |
| | State Interface | `ItemState` | `library.state` |
| | Concrete States | `AvailableState`, `BorrowedState`, `ReservedState` | `library.state` |
| **5. Command** | Command Interface | `LibraryCommand` | `library.command` |
| | Concrete Commands | `BorrowItemCommand`, `ReturnItemCommand`, `ReserveItemCommand`, `CancelReservationCommand` | `library.command` |
| | Invoker | `CommandManager` | `library.command` |
| | Receiver | `LibraryService` | `library.model` |
| **6. Iterator** | Aggregate | `LibraryCatalog` | `library.model` |
| | Iterator Interface | `CatalogIterator` | `library.iterator` |
| | Concrete Iterators | `AllItemsIterator`, `AvailableItemsIterator`, `ItemTypeIterator`, `KeywordSearchIterator` | `library.iterator` |

---

## 4. Coherent Pattern Interaction Walkthrough

All six patterns collaborate seamlessly during a single end-to-end circulation flow (e.g., borrowing, reserving, returning, and undoing):
1. `LibraryController` (**MVC**) receives a request (e.g., `returnItem("BK-01")`), instantiates `ReturnItemCommand` (**Command**), and passes it to `CommandManager.executeCommand()`.
2. `ReturnItemCommand.execute()` invokes `LibraryService.returnItem("BK-01")` (Receiver), which delegates to `LibraryItem.returnItem()` (**State**).
3. `BorrowedState.returnItem()` marks the loan returned, detects an active reservation by `M102`, and transitions `BK-01` to `ReservedState`.
4. `LibraryService` (Subject) fires `ITEM_RETURNED` and `RESERVED_ITEM_READY` events (**Observer**). `MemberNotificationObserver` delivers a `[PICKUP ALERT -> M102]`, while `AuditLogObserver` appends timestamped audit lines.
5. When `M102` picks up `BK-01`, `LibraryService` checks `M102`'s `BorrowingPolicy` (**Strategy**) for loan limit, allowed item type, and due date before `ReservedState.borrow()` transitions `BK-01` back to `BorrowedState`.
6. Finally, `LibraryController` refreshes catalog displays by passing a `CatalogIterator` (**Iterator**) to `LibraryView.showCatalog()`.

---

## 5. How to Run the Demonstration and Tests

- **NetBeans:** Open `SmartCampusLibrary` in Apache NetBeans -> Press **F6** -> Choose **Option 1** (`Run Full Reproducible Pattern Demonstration`).
- **CLI Demo:**
  ```powershell
  javac -encoding UTF-8 -d build/classes (Get-ChildItem src -Filter *.java -Recurse | ForEach-Object FullName)
  java -cp build/classes library.Main --demo
  ```
- **Automated Verification Suite (26 assertions):**
  ```powershell
  javac -encoding UTF-8 -cp build/classes -d build/test/classes test/library/LibrarySystemTest.java
  java -cp "build/classes;build/test/classes" library.LibrarySystemTest
  ```
  All 26 assertions verify Strategy rules & runtime policy swapping, State transitions & invalid operation rejections, Observer dual notifications, Command execution & undo, and all 4 Catalog Iterators.

---

## 6. Team Member Contributions

| Team Member | Student ID | Primary Responsibilities |
|-------------|------------|--------------------------|
| **Ahmed Hossam Ahmed** | `2300043` | Domain model (`LibraryItem`, `Loan`, `Reservation`, `ItemType`, `MemberCategory`) & **State** pattern (`ItemState`, `AvailableState`, `BorrowedState`, `ReservedState`) |
| **Eslam Waleed Ebrahim** | `2300022` | **Strategy** pattern (`BorrowingPolicy`, `StudentBorrowingPolicy`, `FacultyBorrowingPolicy`, `ShortTermExamPolicy`), `Member` context & policy validation in `LibraryService` |
| **Omar Sherif Hussien** | `2300212` | **Observer** pattern (`LibraryEventPublisher`, `LibraryObserver`, `LibraryEvent`, `MemberNotificationObserver`, `AuditLogObserver`) & event hooks in `LibraryService` |
| **Ibrahim Hussein Mohamed** | `2300028` | **Command** pattern (`LibraryCommand`, 4 concrete commands, `CommandManager` undo) & **Iterator** pattern (`CatalogIterator`, 4 iterators, `LibraryCatalog`) |
| **Fady Raouf Samir** | `2300408` | **MVC** (`LibraryView`, `ConsoleLibraryView`, `LibraryController`), `Main`, `ScenarioDemoRunner`, `LibrarySystemTest`, UML diagram & Design Report |
