package library.observer;

/**
 * Types of domain events published by the library system.
 */
public enum LibraryEventType {
    ITEM_BORROWED,
    ITEM_RETURNED,
    RESERVATION_CREATED,
    RESERVATION_CANCELLED,
    RESERVED_ITEM_READY,
    OPERATION_REJECTED,
    POLICY_CHANGED,
    COMMAND_UNDONE
}
