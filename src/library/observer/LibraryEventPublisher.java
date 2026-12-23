package library.observer;

/**
 * OBSERVER PATTERN - Subject Interface.
 */
public interface LibraryEventPublisher {

    void addObserver(LibraryObserver observer);

    void removeObserver(LibraryObserver observer);

    void notifyObservers(LibraryEvent event);
}
