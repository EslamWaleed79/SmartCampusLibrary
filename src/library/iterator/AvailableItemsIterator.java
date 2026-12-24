package library.iterator;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.NoSuchElementException;
import library.model.LibraryItem;

/**
 * ITERATOR PATTERN - Concrete Iterator (Available Items Only).
 */
public class AvailableItemsIterator implements CatalogIterator {

    private final List<LibraryItem> items;
    private int index = 0;

    public AvailableItemsIterator(Collection<LibraryItem> items) {
        this.items = new ArrayList<LibraryItem>(items);
        advanceToNextMatch();
    }

    private void advanceToNextMatch() {
        while (index < items.size() && !items.get(index).isAvailable()) {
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
            throw new NoSuchElementException("No more available items in catalog.");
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
