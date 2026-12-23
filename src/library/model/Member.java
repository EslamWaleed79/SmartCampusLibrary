package library.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import library.strategy.BorrowingPolicy;

/**
 * STRATEGY PATTERN - Context.
 *
 * Represents a registered library member whose borrowing privileges are
 * delegated to an interchangeable BorrowingPolicy strategy.
 */
public class Member {

    private final String id;
    private final String name;
    private final MemberCategory category;
    private BorrowingPolicy borrowingPolicy;
    private final List<Loan> activeLoans = new ArrayList<Loan>();

    public Member(String id, String name, MemberCategory category, BorrowingPolicy borrowingPolicy) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Member ID cannot be empty.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Member name cannot be empty.");
        }
        if (category == null) {
            throw new IllegalArgumentException("Member category cannot be null.");
        }
        if (borrowingPolicy == null) {
            throw new IllegalArgumentException("Borrowing policy cannot be null.");
        }
        this.id = id.trim();
        this.name = name.trim();
        this.category = category;
        this.borrowingPolicy = borrowingPolicy;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public MemberCategory getCategory() {
        return category;
    }

    public BorrowingPolicy getBorrowingPolicy() {
        return borrowingPolicy;
    }

    public void setBorrowingPolicy(BorrowingPolicy borrowingPolicy) {
        if (borrowingPolicy == null) {
            throw new IllegalArgumentException("Borrowing policy cannot be null.");
        }
        this.borrowingPolicy = borrowingPolicy;
    }

    public List<Loan> getActiveLoans() {
        return Collections.unmodifiableList(activeLoans);
    }

    public int getActiveLoanCount() {
        return activeLoans.size();
    }

    public void addActiveLoan(Loan loan) {
        if (!activeLoans.contains(loan)) {
            activeLoans.add(loan);
        }
    }

    public void removeActiveLoan(Loan loan) {
        activeLoans.remove(loan);
    }

    @Override
    public String toString() {
        return String.format("%-5s | %-20s | %-8s | Active Loans: %d/%d | Policy: %s",
                id, name, category.getDisplayName(),
                activeLoans.size(), borrowingPolicy.getMaxConcurrentLoans(),
                borrowingPolicy.getPolicyName());
    }
}
