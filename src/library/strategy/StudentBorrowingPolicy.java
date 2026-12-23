package library.strategy;

import library.model.ItemType;

/**
 * STRATEGY PATTERN - Concrete Strategy.
 *
 * Standard policy for students: 14-day loan period, maximum 2 concurrent loans,
 * and reference materials are restricted to in-library use.
 */
public class StudentBorrowingPolicy implements BorrowingPolicy {

    @Override
    public String getPolicyName() {
        return "Student Policy (14 days, max 2 loans, no Reference items)";
    }

    @Override
    public int getLoanPeriodDays() {
        return 14;
    }

    @Override
    public int getMaxConcurrentLoans() {
        return 2;
    }

    @Override
    public boolean canBorrowItemType(ItemType itemType) {
        return itemType != ItemType.REFERENCE;
    }
}
