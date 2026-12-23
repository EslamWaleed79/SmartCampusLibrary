package library.strategy;

import library.model.ItemType;

/**
 * STRATEGY PATTERN - Concrete Strategy.
 *
 * Extended policy for faculty: 30-day loan period, maximum 5 concurrent loans,
 * and permission to borrow reference materials.
 */
public class FacultyBorrowingPolicy implements BorrowingPolicy {

    @Override
    public String getPolicyName() {
        return "Faculty Policy (30 days, max 5 loans, all item types)";
    }

    @Override
    public int getLoanPeriodDays() {
        return 30;
    }

    @Override
    public int getMaxConcurrentLoans() {
        return 5;
    }

    @Override
    public boolean canBorrowItemType(ItemType itemType) {
        return true;
    }
}
