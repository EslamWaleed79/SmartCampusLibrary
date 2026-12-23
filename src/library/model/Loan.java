package library.model;

import java.time.LocalDate;

/**
 * Represents a borrowing transaction linking a Member and a LibraryItem.
 */
public class Loan {

    private final String loanId;
    private final Member member;
    private final LibraryItem item;
    private final LocalDate borrowDate;
    private final LocalDate dueDate;
    private final String policyApplied;
    private LocalDate returnDate;
    private boolean active;

    public Loan(String loanId, Member member, LibraryItem item,
                LocalDate borrowDate, LocalDate dueDate, String policyApplied) {
        this.loanId = loanId;
        this.member = member;
        this.item = item;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
        this.policyApplied = policyApplied;
        this.active = true;
    }

    public String getLoanId() {
        return loanId;
    }

    public Member getMember() {
        return member;
    }

    public LibraryItem getItem() {
        return item;
    }

    public LocalDate getBorrowDate() {
        return borrowDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public String getPolicyApplied() {
        return policyApplied;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public boolean isActive() {
        return active;
    }

    public void markReturned() {
        this.active = false;
        this.returnDate = LocalDate.now();
    }

    public void reactivate() {
        this.active = true;
        this.returnDate = null;
    }

    @Override
    public String toString() {
        return String.format("%s | Member: %s (%s) | Item: %s (%s) | Due: %s | Policy: %s | Status: %s",
                loanId, member.getId(), member.getName(),
                item.getId(), item.getTitle(), dueDate, policyApplied,
                active ? "ACTIVE" : "RETURNED (" + returnDate + ")");
    }
}
