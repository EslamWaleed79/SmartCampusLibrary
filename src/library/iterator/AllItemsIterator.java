package library.iterator;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.NoSuchElementException;
import library.model.LibraryItem;

/**
 * ITERATOR PATTERN - Concrete Iterator (All Items).
 */
public class AllItemsIterator implements CatalogIterator {

    private final List<LibraryItem> items;
    private int index = 0;

    public AllItemsIterator(Collection<LibraryItem> items) {
        this.items = new ArrayList<LibraryItem>(items);
    }

    @Override
    public boolean hasNext() {
        return index < items.size();
    }

    @Override
    public LibraryItem next() {
        if (!hasNext()) {
            throw new NoSuchElementException("No more items in catalog.");
        }
        return items.get(index++);
    }

    @Override
    public void reset() {
        index = 0;
    }
}
