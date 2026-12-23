package library.observer;

/**
 * OBSERVER PATTERN - Observer Interface.
 *
 * Implemented by independent components that react to library circulation events.
 */
public interface LibraryObserver {

    void onLibraryEvent(LibraryEvent event);
}
