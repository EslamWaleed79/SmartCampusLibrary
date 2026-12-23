package library.strategy;

import library.model.ItemType;

/**
 * STRATEGY PATTERN - Concrete Strategy.
 *
 * Short-term exam-week policy: 3-day loan period, maximum 1 concurrent loan,
 * books and journals only. Demonstrates runtime policy switching on any member.
 */
public class ShortTermExamPolicy implements BorrowingPolicy {

    @Override
    public String getPolicyName() {
        return "Short-Term Exam Policy (3 days, max 1 loan, no Reference items)";
    }

    @Override
    public int getLoanPeriodDays() {
        return 3;
    }

    @Override
    public int getMaxConcurrentLoans() {
        return 1;
    }

    @Override
    public boolean canBorrowItemType(ItemType itemType) {
        return itemType != ItemType.REFERENCE;
    }
}
