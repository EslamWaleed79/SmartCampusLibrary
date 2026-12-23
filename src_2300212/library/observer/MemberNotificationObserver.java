package library.observer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * OBSERVER PATTERN - Concrete Observer 1.
 *
 * Generates member-facing notices whenever a loan, reservation, pickup alert,
 * or policy update affects a library member.
 */
public class MemberNotificationObserver implements LibraryObserver {

    private final List<String> notifications = new ArrayList<String>();

    @Override
    public void onLibraryEvent(LibraryEvent event) {
        String notice = null;
        switch (event.getType()) {
            case ITEM_BORROWED:
                notice = "[MEMBER NOTICE -> " + event.getMemberId() + "] Borrow confirmed: " + event.getDetails();
                break;
            case ITEM_RETURNED:
                notice = "[MEMBER NOTICE -> " + event.getMemberId() + "] Return confirmed: " + event.getDetails();
                break;
            case RESERVATION_CREATED:
                notice = "[MEMBER NOTICE -> " + event.getMemberId() + "] Reservation placed: " + event.getDetails();
                break;
            case RESERVATION_CANCELLED:
                notice = "[MEMBER NOTICE -> " + event.getMemberId() + "] Reservation cancelled: " + event.getDetails();
                break;
            case RESERVED_ITEM_READY:
                notice = "[PICKUP ALERT -> " + event.getMemberId() + "] Your reserved item is ready for pickup: " + event.getDetails();
                break;
            case POLICY_CHANGED:
                notice = "[MEMBER NOTICE -> " + event.getMemberId() + "] Borrowing policy updated: " + event.getDetails();
                break;
            case COMMAND_UNDONE:
                notice = "[MEMBER NOTICE -> " + event.getMemberId() + "] Action undone: " + event.getDetails();
                break;
            case OPERATION_REJECTED:
                // Rejected operations are logged in AuditLogObserver; no member email/notice needed.
                break;
            default:
                break;
        }
        if (notice != null) {
            notifications.add(notice);
        }
    }

    public List<String> getNotifications() {
        return Collections.unmodifiableList(notifications);
    }

    public List<String> getNotificationsForMember(String memberId) {
        List<String> result = new ArrayList<String>();
        for (String notice : notifications) {
            if (notice.contains("-> " + memberId + "]")) {
                result.add(notice);
            }
        }
        return result;
    }

    public void clear() {
        notifications.clear();
    }
}
