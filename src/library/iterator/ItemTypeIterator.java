package library.iterator;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.NoSuchElementException;
import library.model.ItemType;
import library.model.LibraryItem;

/**
 * ITERATOR PATTERN - Concrete Iterator (Filter by ItemType).
 */
public class ItemTypeIterator implements CatalogIterator {

    private final List<LibraryItem> items;
    private final ItemType targetType;
    private int index = 0;

    public ItemTypeIterator(Collection<LibraryItem> items, ItemType targetType) {
        this.items = new ArrayList<LibraryItem>(items);
        this.targetType = targetType;
        advanceToNextMatch();
    }

    private void advanceToNextMatch() {
        while (index < items.size() && items.get(index).getType() != targetType) {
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
            throw new NoSuchElementException("No more items of type " + targetType + ".");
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
