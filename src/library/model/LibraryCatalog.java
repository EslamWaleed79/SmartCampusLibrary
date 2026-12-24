package library.model;

import java.util.LinkedHashMap;
import java.util.Map;
import library.iterator.AllItemsIterator;
import library.iterator.AvailableItemsIterator;
import library.iterator.CatalogIterator;
import library.iterator.ItemTypeIterator;
import library.iterator.KeywordSearchIterator;

/**
 * ITERATOR PATTERN - Concrete Aggregate.
 *
 * Stores library items internally in an encapsulated Map and provides factory
 * methods returning specialized CatalogIterator implementations.
 */
public class LibraryCatalog {

    private final Map<String, LibraryItem> items = new LinkedHashMap<String, LibraryItem>();

    public void addItem(LibraryItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Item cannot be null.");
        }
        if (items.containsKey(item.getId())) {
            throw new IllegalArgumentException("Duplicate item ID: " + item.getId());
        }
        items.put(item.getId(), item);
    }

    public LibraryItem findById(String itemId) {
        if (itemId == null) {
            return null;
        }
        return items.get(itemId.trim());
    }

    public boolean contains(String itemId) {
        return itemId != null && items.containsKey(itemId.trim());
    }

    public int size() {
        return items.size();
    }

    // --- Iterator Factory Methods ---

    public CatalogIterator createAllItemsIterator() {
        return new AllItemsIterator(items.values());
    }

    public CatalogIterator createAvailableIterator() {
        return new AvailableItemsIterator(items.values());
    }

    public CatalogIterator createTypeIterator(ItemType type) {
        return new ItemTypeIterator(items.values(), type);
    }

    public CatalogIterator createKeywordIterator(String keyword) {
        return new KeywordSearchIterator(items.values(), keyword);
    }
}
