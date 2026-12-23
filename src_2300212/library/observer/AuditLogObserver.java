package library.observer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * OBSERVER PATTERN - Concrete Observer 2.
 *
 * Independent activity and audit log that records every circulation event,
 * policy change, undo operation, and rejected attempt with timestamps.
 */
public class AuditLogObserver implements LibraryObserver {

    private final List<String> entries = new ArrayList<String>();

    @Override
    public void onLibraryEvent(LibraryEvent event) {
        String entry = String.format("[%s] %-22s | member=%-5s | item=%-5s | %s",
                event.getFormattedTimestamp(),
                event.getType().name(),
                event.getMemberId() != null ? event.getMemberId() : "-",
                event.getItemId() != null ? event.getItemId() : "-",
                event.getDetails());
        entries.add(entry);
    }

    public List<String> getEntries() {
        return Collections.unmodifiableList(entries);
    }

    public void clear() {
        entries.clear();
    }
}
