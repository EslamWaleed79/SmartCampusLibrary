package library.iterator;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import library.model.LibraryItem;

/**
 * ITERATOR PATTERN - Concrete Iterator (Case-Insensitive Keyword Search).
 *
 * Matches items whose ID, title, author, or type contains the query keyword.
 */
public class KeywordSearchIterator implements CatalogIterator {

    private final List<LibraryItem> items;
    private final String keyword;
    private int index = 0;

    public KeywordSearchIterator(Collection<LibraryItem> items, String keyword) {
        this.items = new ArrayList<LibraryItem>(items);
        this.keyword = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        advanceToNextMatch();
    }

    private boolean matches(LibraryItem item) {
        if (keyword.isEmpty()) {
            return true;
        }
        return item.getId().toLowerCase(Locale.ROOT).contains(keyword)
                || item.getTitle().toLowerCase(Locale.ROOT).contains(keyword)
                || item.getAuthor().toLowerCase(Locale.ROOT).contains(keyword)
                || item.getType().getDisplayName().toLowerCase(Locale.ROOT).contains(keyword);
    }

    private void advanceToNextMatch() {
        while (index < items.size() && !matches(items.get(index))) {
            index++;
        }
    }

    @Override
    public boolean hasNext() {
        return index < items.size();
    }

    @Override
    public LibraryItem next() {
        if (!hasNext()) {
            throw new NoSuchElementException("No more matching items for keyword: " + keyword);
        }
        LibraryItem current = items.get(index++);
        advanceToNextMatch();
        return current;
    }

    @Override
    public void reset() {
        index = 0;
        advanceToNextMatch();
    }
}
