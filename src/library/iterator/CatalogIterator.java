package library.iterator;

import library.model.LibraryItem;

/**
 * ITERATOR PATTERN - Iterator Interface.
 *
 * Provides uniform sequential traversal over the LibraryCatalog without
 * exposing the catalog's underlying storage structure.
 */
public interface CatalogIterator {

    boolean hasNext();

    LibraryItem next();

    void reset();
}
