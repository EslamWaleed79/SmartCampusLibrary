package library.observer;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Immutable event object broadcast from the Subject to all registered Observers.
 */
public class LibraryEvent {

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final LibraryEventType type;
    private final LocalDateTime timestamp;
    private final String memberId;
    private final String itemId;
    private final String details;

    public LibraryEvent(LibraryEventType type, String memberId, String itemId, String details) {
        this.type = type;
        this.timestamp = LocalDateTime.now();
        this.memberId = memberId;
        this.itemId = itemId;
        this.details = details;
    }

    public LibraryEventType getType() {
        return type;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getFormattedTimestamp() {
        return timestamp.format(FORMATTER);
    }

    public String getMemberId() {
        return memberId;
    }

    public String getItemId() {
        return itemId;
    }

    public String getDetails() {
        return details;
    }
}
