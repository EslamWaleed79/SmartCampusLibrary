package library.model;

/**
 * Categories of library items managed in the catalog.
 */
public enum ItemType {
    BOOK("Book"),
    REFERENCE("Reference Material"),
    JOURNAL("Academic Journal");

    private final String displayName;

    ItemType(String displayName) {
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
