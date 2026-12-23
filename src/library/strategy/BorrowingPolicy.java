package library.strategy;

import java.time.LocalDate;
import library.model.ItemType;

/**
 * STRATEGY PATTERN - Strategy Interface.
 *
 * Encapsulates interchangeable borrowing rules (loan duration, concurrent loan
 * limits, and allowed item types) so policies can be swapped per member or
 * changed dynamically at runtime without modifying LibraryService or Member.
 */
public interface BorrowingPolicy {

    String getPolicyName();

    int getLoanPeriodDays();

    int getMaxConcurrentLoans();

    boolean canBorrowItemType(ItemType itemType);

    default LocalDate calculateDueDate(LocalDate borrowDate) {
        return borrowDate.plusDays(getLoanPeriodDays());
    }
}
