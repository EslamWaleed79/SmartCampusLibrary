package library.model;

/**
 * Membership categories supported by the campus library.
 */
public enum MemberCategory {
    STUDENT("Student"),
    FACULTY("Faculty");

    private final String displayName;

    MemberCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
