package library.view;

import java.util.Collection;
import java.util.List;
import library.iterator.CatalogIterator;
import library.model.Loan;
import library.model.Member;
import library.model.Reservation;

/**
 * MVC PATTERN - View Interface.
 *
 * Decouples LibraryController from any specific presentation technology
 * (console, Swing, JavaFX, or test double).
 */
public interface LibraryView {

    void showHeader(String title);

    void showMessage(String message);

    void showSuccess(String message);

    void showError(String message);

    void showCatalog(String title, CatalogIterator iterator);

    void showMembers(Collection<Member> members);

    void showLoans(String title, List<Loan> loans);

    void showReservations(List<Reservation> reservations);

    void showNotifications(List<String> notifications);

    void showAuditLog(List<String> entries);

    void showCommandHistory(List<String> history);

    void showMenu();
}
