# Smart Campus Library Services (Scenario A)

**Course:** CSE336s — Software Design Patterns (Fall 2026)  
**Department:** Computer and Systems Engineering, Faculty of Engineering, Ain Shams University  
**Assigned Scenario:** Scenario A — Library Services  
**Team Members:**
1. **Ahmed Hossam Ahmed** — `2300043`
2. **Eslam Waleed Ebrahim** — `2300022`
3. **Omar Sherif Hussien** — `2300212`
4. **Ibrahim Hussein Mohamed** — `2300028`
5. **Fady Raouf Samir** — `2300408`

**Java Version:** Compatible with Java 8+ (`javac.source=1.8`, `javac.target=1.8`). Verified and compiled with **JDK 24.0.2** (bundled with Apache NetBeans).

---

## 1. Project Overview

Smart Campus Library Services is a console-based Java application for managing the circulation of campus library items (Books, Reference Materials, and Academic Journals). It supports member registration, catalog browsing and searching, policy-governed borrowing, returns, reservations on unavailable items, reservation cancellations, undo of circulation operations, and event-driven notifications and auditing.

### Six Implemented Design Patterns

| # | Pattern | Category | Primary Role in System |
|---|---------|----------|------------------------|
| 1 | **MVC** | Compulsory | Separates domain logic (`LibraryService`), presentation (`LibraryView` / `ConsoleLibraryView`), and user flow (`LibraryController`). |
| 2 | **Strategy** | Compulsory | Encapsulates interchangeable borrowing rules (`StudentBorrowingPolicy`, `FacultyBorrowingPolicy`, `ShortTermExamPolicy`) swappable at runtime. |
| 3 | **Observer** | Compulsory | Decouples `LibraryService` (Subject) from independent listeners (`MemberNotificationObserver` and `AuditLogObserver`). |
| 4 | **State** | Additional (Breadth) | Governs item lifecycle transitions (`AvailableState`, `BorrowedState`, `ReservedState`) and rejects invalid operations cleanly. |
| 5 | **Command** | Additional (Breadth) | Encapsulates circulation actions (`BorrowItemCommand`, `ReturnItemCommand`, `ReserveItemCommand`, `CancelReservationCommand`) with history and `undo()` via `CommandManager`. |
| 6 | **Iterator** | Additional (Breadth) | Traverses `LibraryCatalog` in multiple ways (`AllItemsIterator`, `AvailableItemsIterator`, `ItemTypeIterator`, `KeywordSearchIterator`) without exposing internal storage. |

*(Breadth condition satisfied: 3 of 3 additional patterns — State, Command, Iterator — are from the breadth list; minimum required is 2.)*

---

## 2. How to Build and Run

### Option A: Open and Run in Apache NetBeans
1. Open **Apache NetBeans**.
2. Click **File -> Open Project...** and select the `SmartCampusLibrary` folder.
3. Click **Run Project (F6)** to launch `library.Main` in interactive mode.
4. Enter **`1`** at the menu prompt to run the full reproducible 6-pattern demonstration, or use options `2`–`17` to explore interactively.

### Option B: Run from Command Line (PowerShell / Terminal)

From inside the `SmartCampusLibrary` directory (or using the bundled NetBeans JDK):

**1. Compile & Run Reproducible 6-Pattern Demo directly (`--demo` flag):**
```powershell
javac -encoding UTF-8 -d build/classes (Get-ChildItem src -Filter *.java -Recurse | ForEach-Object FullName)
java -cp build/classes library.Main --demo
```

**2. Run Interactive Console Menu:**
```powershell
java -cp build/classes library.Main
```

**3. Run Pre-Built Executable JAR:**
```powershell
java -jar dist/SmartCampusLibrary.jar --demo
```

**4. Compile and Run Automated Verification Test Suite (26 assertions):**
```powershell
javac -encoding UTF-8 -cp build/classes -d build/test/classes test/library/LibrarySystemTest.java
java -cp "build/classes;build/test/classes" library.LibrarySystemTest
```

---

## 3. Exact Reproducible Demonstration Sequence

Running `java -cp build/classes library.Main --demo` (or choosing **Option 1** in the menu) executes `library.demo.ScenarioDemoRunner.runFullDemo()`, which visibly exercises every Scenario A requirement and all six patterns in order:

1. **Step 1 `[MVC]` — Setup Sample Data:**
   - Registers 3 members (`M101` Sara Ahmed — Student, `M102` Omar Hassan — Student, `M201` Dr. Mona Youssef — Faculty) and adds 4 catalog items (`BK-01`, `BK-02`, `RF-01`, `JR-01`) through `LibraryController`, rendered via `ConsoleLibraryView`.
2. **Step 2 `[Iterator]` — Search & Filter Catalog:**
   - Uses `KeywordSearchIterator("Design")` to locate `BK-01` and `ItemTypeIterator(REFERENCE)` to list `RF-01` without exposing `LibraryCatalog`'s internal `Map`.
3. **Step 3 `[Strategy + Command]` — Borrow Under Multiple Policies:**
   - `M101` borrows `BK-01` under `StudentBorrowingPolicy` (due in **14 days**).
   - `M101` attempts to borrow Reference item `RF-01` -> **rejected** by `StudentBorrowingPolicy`.
   - `M201` borrows `RF-01` under `FacultyBorrowingPolicy` (due in **30 days**).
   - `BK-01` is returned, `M101`'s strategy is swapped at runtime to `ShortTermExamPolicy`, and `M101` re-borrows `BK-01` (due in **3 days**) — demonstrating the same item borrowed under two interchangeable policies.
4. **Step 4 `[State]` — Invalid Operations & Full Lifecycle Transitions:**
   - `M102` attempts to borrow `BK-01` while `BORROWED` -> **rejected** by `BorrowedState`.
   - Attempt to return `BK-02` while `AVAILABLE` -> **rejected** by `AvailableState`.
   - `M102` attempts to reserve `BK-02` while `AVAILABLE` -> **rejected** by `AvailableState`.
   - `M102` reserves unavailable item `BK-01` -> accepted by `BorrowedState`.
   - `M101` returns `BK-01` -> `BorrowedState` transitions `BK-01` directly to `ReservedState` (`RESERVED (HOLD)`) and fires a pickup alert.
   - Unauthorized member `M201` attempts to borrow held item `BK-01` -> **rejected** by `ReservedState`.
   - Reserving member `M102` picks up `BK-01` -> `ReservedState` fulfills the reservation and transitions to `BorrowedState`.
5. **Step 5 `[Command]` — Reservation Cancellation & Undo:**
   - `M201` reserves `BK-01` (via `ReserveItemCommand`), cancels it (via `CancelReservationCommand`), and then `CommandManager.undoLastCommand()` reverses the cancellation and restores `M201`'s reservation.
6. **Step 6 `[Iterator + Observer]` — Final State, Notifications & Audit Log:**
   - Displays full catalog (`AllItemsIterator`), available-only items (`AvailableItemsIterator`), active loans & reservations, all `MemberNotificationObserver` notices (including `[PICKUP ALERT -> M102]`), the full timestamped `AuditLogObserver` log (including rejected operations), and the `CommandManager` execution history.

---

## 4. Deliverables Included

- `src/` — Complete Java source code organized by pattern/MVC packages.
- `test/library/LibrarySystemTest.java` — 26-assertion automated verification suite.
- `dist/SmartCampusLibrary.jar` — Pre-built runnable JAR.
- `docs/uml_class_diagram.svg` (+ `.puml` and `.mmd` sources) — Legible UML class diagram showing MVC boundaries and all 6 patterns.
- `docs/Design_Report.md` & `docs/Design_Report.html` — 3–5 page design report (open `.html` in browser and Print -> Save as PDF for submission).
